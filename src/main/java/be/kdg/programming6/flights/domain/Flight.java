package be.kdg.programming6.flights.domain;

import be.kdg.programming6.common.AirportCode;
import be.kdg.programming6.common.FlightId;
import be.kdg.programming6.common.events.DomainEvent;
import be.kdg.programming6.common.events.FlightCreatedEvent;
import be.kdg.programming6.flights.domain.events.ActualArrivalRecordedEvent;
import be.kdg.programming6.flights.domain.events.ActualDepartureRecordedEvent;
import be.kdg.programming6.flights.domain.events.ETAChangedEvent;
import be.kdg.programming6.flights.domain.events.ETDChangedEvent;
import be.kdg.programming6.flights.domain.exception.ActualTimeToleranceExceededException;
import be.kdg.programming6.flights.domain.exception.ArrivalBeforeDepartureException;
import be.kdg.programming6.flights.domain.exception.DelayNotFoundException;
import be.kdg.programming6.flights.domain.exception.InvalidFlightStateException;
import be.kdg.programming6.flights.domain.exception.LoadNotFinalisedException;

import java.time.Duration;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

// single flight on a single day moves SCHEDULED then DEPARTED then  LANDED
// STD and STA are fixed at scheduling time and never change, even when delays push departure past midnight
public class Flight {

    private final List<DomainEvent> domainEvents = new ArrayList<>();
    private final FlightId id;
    private final OffsetDateTime std;
    private final OffsetDateTime sta;
    private final AirportCode arrivalAirport;
    private final String aircraftRegistration;

    private FlightState state;
    private final List<Delay> departureDelays;
    private final List<Delay> arrivalDelays;

    private OffsetDateTime atd;
    private OffsetDateTime ata;
    private boolean loadFinalised;

    private Flight(FlightId id, OffsetDateTime std, OffsetDateTime sta,
                   AirportCode arrivalAirport, String aircraftRegistration) {
        this.id = Objects.requireNonNull(id);
        this.std = Objects.requireNonNull(std);
        this.sta = Objects.requireNonNull(sta);
        this.arrivalAirport = Objects.requireNonNull(arrivalAirport);
        this.aircraftRegistration = Objects.requireNonNull(aircraftRegistration);
        this.state = FlightState.SCHEDULED;
        this.departureDelays = new ArrayList<>();
        this.arrivalDelays = new ArrayList<>();
    }

    // SSM received from airline FlightCreated notifies the cargo BC so it can prepare a FlightLoad
    public static Flight schedule(FlightId id, OffsetDateTime std, OffsetDateTime sta,
                                  AirportCode arrivalAirport, String aircraftRegistration) {
        Flight flight = new Flight(id, std, sta, arrivalAirport, aircraftRegistration);
        flight.domainEvents.add(new FlightCreatedEvent(id, std, sta, arrivalAirport, aircraftRegistration));
        return flight;
    }

    public static Flight restore(FlightId id, OffsetDateTime std, OffsetDateTime sta,
                                      AirportCode arrivalAirport, String aircraftRegistration,
                                      FlightState state, List<Delay> departureDelays, List<Delay> arrivalDelays,
                                      OffsetDateTime atd, OffsetDateTime ata, boolean loadFinalised) {
        Flight flight = new Flight(id, std, sta, arrivalAirport, aircraftRegistration);
        flight.state = state;
        flight.departureDelays.addAll(departureDelays);
        flight.arrivalDelays.addAll(arrivalDelays);
        flight.atd = atd;
        flight.ata = ata;
        flight.loadFinalised = loadFinalised;
        return flight;
    }

    // delays

    // departure delay shifts both ETD and ETA and re-announces to partners via MVT-ED + MVT-EA
    public Delay registerDepartureDelay(DelayCode code, int minutes, String description) {
        requireState(FlightState.SCHEDULED, "register a departure delay");
        Delay delay = new Delay(DelayId.generate(), code, minutes, description, DelayType.DEPARTURE);
        departureDelays.add(delay);
        fireETDAndETAChanged();
        return delay;
    }

    // arrival delay shifts only ETA and re-announces via MVT-EA and still allowed after departure
    public Delay registerArrivalDelay(DelayCode code, int minutes, String description) {
        if (state == FlightState.LANDED) {
            throw new InvalidFlightStateException("Cannot register an arrival delay after landing");
        }
        Delay delay = new Delay(DelayId.generate(), code, minutes, description, DelayType.ARRIVAL);
        arrivalDelays.add(delay);
        domainEvents.add(new ETAChangedEvent(id, aircraftRegistration, arrivalAirport, calculateETA()));
        return delay;
    }

    // flight planner corrects minutes or description of an existing delay; partners are re-notified via MVT
    public void changeDelay(DelayId delayId, DelayCode code, int minutes, String description) {
        Delay delay = findDelay(delayId);
        requireMutableState(delay);
        delay.change(code, minutes, description);
        if (delay.type() == DelayType.DEPARTURE) {
            fireETDAndETAChanged();
        } else {
            domainEvents.add(new ETAChangedEvent(id, aircraftRegistration, arrivalAirport, calculateETA()));
        }
    }

    // removing the last departure delay resets ETD to STD and re-announces via MVT-ED + MVT-EA
    public void removeDelay(DelayId delayId) {
        Delay delay = findDelay(delayId);
        requireMutableState(delay);
        if (delay.type() == DelayType.DEPARTURE) {
            departureDelays.remove(delay);
            fireETDAndETAChanged();
        } else {
            arrivalDelays.remove(delay);
            domainEvents.add(new ETAChangedEvent(id, aircraftRegistration, arrivalAirport, calculateETA()));
        }
    }

    // actual times

    // ATD is refused if the CPM from cargo has not arrived yet
    public void recordActualDeparture(OffsetDateTime atd, Duration tolerance) {
        requireState(FlightState.SCHEDULED, "record the actual departure");
        if (!loadFinalised) throw new LoadNotFinalisedException();
        validateActualTime(atd, calculateETD(), tolerance, "departure");
        this.atd = atd;
        this.state = FlightState.DEPARTED;
        domainEvents.add(new ActualDepartureRecordedEvent(id, aircraftRegistration, atd));
    }

    // ATA cannot exceed ETA by more than the configured toleranceso planner must register a delay first if it does
    public void recordActualArrival(OffsetDateTime ata, Duration tolerance) {
        requireState(FlightState.DEPARTED, "record the actual arrival");
        if (ata.isBefore(this.atd)) {
            throw new ArrivalBeforeDepartureException();
        }
        validateActualTime(ata, calculateETA(), tolerance, "arrival");
        this.ata = ata;
        this.state = FlightState.LANDED;
        domainEvents.add(new ActualArrivalRecordedEvent(id, aircraftRegistration, arrivalAirport, ata));
    }

    // triggered by LoadDeclaredFinal from the cargo BC; unlocks departure recording
    public void markLoadFinalised() {
        if (state != FlightState.SCHEDULED) {
            throw new InvalidFlightStateException("Load can only be finalised while the flight is scheduled");
        }
        this.loadFinalised = true;
    }

    // calculated vlauess

    // ETD = STD + cumulative departure delay minutes
    public OffsetDateTime calculateETD() {
        int totalMinutes = departureDelays.stream().mapToInt(Delay::minutes).sum();
        return std.plusMinutes(totalMinutes);
    }

    // ETA = STA + all departure and arrival delay minutes and departure delays propagate into ETA
    public OffsetDateTime calculateETA() {
        int totalMinutes = departureDelays.stream().mapToInt(Delay::minutes).sum()
                + arrivalDelays.stream().mapToInt(Delay::minutes).sum();
        return sta.plusMinutes(totalMinutes);
    }

    // window opens relative to STD and closes relative to ETD so departure delays push the deadline forward
    public LoadingWindow calculateLoadingWindow(Duration openingOffset, Duration closingOffset) {
        return new LoadingWindow(std.minus(openingOffset), calculateETD().minus(closingOffset));
    }

    // helpers

    private void requireState(FlightState required, String action) {
        if (state != required) {
            throw new InvalidFlightStateException(
                "Cannot %s: flight is %s, expected %s".formatted(action, state, required));
        }
    }

    private void requireMutableState(Delay delay) {
        if (delay.type() == DelayType.DEPARTURE && state != FlightState.SCHEDULED) {
            throw new InvalidFlightStateException("Departure delays cannot be changed after departure");
        }
        if (delay.type() == DelayType.ARRIVAL && state == FlightState.LANDED) {
            throw new InvalidFlightStateException("Arrival delays cannot be changed after landing");
        }
    }

    private void validateActualTime(OffsetDateTime actual, OffsetDateTime estimate,
                                    Duration tolerance, String label) {
        if (actual.isAfter(OffsetDateTime.now())) {
            throw new IllegalArgumentException("Actual %s time cannot be in the future".formatted(label));
        }
        if (actual.isAfter(estimate.plus(tolerance))) {
            throw new ActualTimeToleranceExceededException(
                "Actual %s exceeds estimate by more than tolerance; register a delay first".formatted(label));
        }
    }

    private Delay findDelay(DelayId id) {
        return allDelays().stream()
                .filter(d -> d.id().equals(id))
                .findFirst()
                .orElseThrow(() -> new DelayNotFoundException(id));
    }

    private void fireETDAndETAChanged() {
        domainEvents.add(new ETDChangedEvent(id, aircraftRegistration, calculateETD()));
        domainEvents.add(new ETAChangedEvent(id, aircraftRegistration, arrivalAirport, calculateETA()));
    }

    // getters

    public FlightId id() { return id; }
    public FlightState state() { return state; }
    public OffsetDateTime std() { return std; }
    public OffsetDateTime sta() { return sta; }
    public AirportCode arrivalAirport() { return arrivalAirport; }
    public String aircraftRegistration() { return aircraftRegistration; }
    public OffsetDateTime atd() { return atd; }
    public OffsetDateTime ata() { return ata; }
    public boolean isLoadFinalised() { return loadFinalised; }
    public List<Delay> departureDelays() { return Collections.unmodifiableList(departureDelays); }
    public List<Delay> arrivalDelays() { return Collections.unmodifiableList(arrivalDelays); }
    public List<Delay> allDelays() {
        List<Delay> all = new ArrayList<>(departureDelays);
        all.addAll(arrivalDelays);
        return Collections.unmodifiableList(all);
    }

    public List<DomainEvent> getDomainEvents() {
        return List.copyOf(domainEvents);
    }

    public void clearDomainEvents() {
        domainEvents.clear();
    }
}
