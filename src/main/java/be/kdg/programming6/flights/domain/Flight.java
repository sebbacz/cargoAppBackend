package be.kdg.programming6.flights.domain;

import be.kdg.programming6.common.AirportCode;
import be.kdg.programming6.common.FlightId;
import be.kdg.programming6.common.events.DomainEvent;
import be.kdg.programming6.common.events.FlightCreatedEvent;
import be.kdg.programming6.common.events.FlightRemovedEvent;
import be.kdg.programming6.flights.domain.events.ActualArrivalRecordedEvent;
import be.kdg.programming6.flights.domain.events.ActualDepartureRecordedEvent;
import be.kdg.programming6.flights.domain.events.DelayChangedEvent;
import be.kdg.programming6.flights.domain.events.DelayRegisteredEvent;
import be.kdg.programming6.flights.domain.events.DelayRemovedEvent;
import be.kdg.programming6.flights.domain.events.ETAChangedEvent;
import be.kdg.programming6.flights.domain.events.ETDChangedEvent;
import be.kdg.programming6.flights.domain.events.LoadFinalisedEvent;
import be.kdg.programming6.flights.domain.exception.ActualTimeToleranceExceededException;
import be.kdg.programming6.flights.domain.exception.ArrivalBeforeDepartureException;
import be.kdg.programming6.flights.domain.exception.DelayNotFoundException;
import be.kdg.programming6.flights.domain.exception.InvalidFlightStateException;
import be.kdg.programming6.flights.domain.exception.LoadNotFinalisedException;

import java.time.Duration;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

// single flight on a single day moves SCHEDULED then DEPARTED then  LANDED
// STD and STA are fixed at scheduling time and never change, even when delays push departure past midnight
// very change is an event and replaying them rebuilds the flight
public class Flight {

    //  events that are stored
    private final List<DomainEvent> eventStore = new ArrayList<>();
    // not stored or published yet
    private final List<DomainEvent> uncommittedEvents = new ArrayList<>();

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
        flight.record(new FlightCreatedEvent(id, std, sta, arrivalAirport, aircraftRegistration));
        return flight;
    }

    // rebuilds a stored flight so the created event gives the fixed data, the others are applied in order
    public static Flight replay(List<DomainEvent> history) {
        if (history.isEmpty() || !(history.getFirst() instanceof FlightCreatedEvent created)) {
            throw new IllegalStateException("flight history must start with its created event");
        }
        Flight flight = new Flight(created.flightId(), created.std(), created.sta(),
                created.arrivalAirport(), created.aircraftRegistration());
        history.forEach(event -> {
            flight.apply(event);
            flight.eventStore.add(event);
        });
        return flight;
    }

    // delays

    // departure delay shifts both ETD and ETA and reannounces to partners via MVT-ED + MVT-EA
    public Delay registerDepartureDelay(DelayCode code, int minutes, String description) {
        requireState(FlightState.SCHEDULED, "register a departure delay");
        DelayId delayId = DelayId.generate();
        record(new DelayRegisteredEvent(id, delayId, DelayType.DEPARTURE, code, minutes, description));
        fireETDAndETAChanged();
        return findDelay(delayId);
    }

    // arrival delay shifts only ETA and reannounces via MVT-EA and still allowed after departure
    public Delay registerArrivalDelay(DelayCode code, int minutes, String description) {
        if (state == FlightState.LANDED) {
            throw new InvalidFlightStateException("Cannot register an arrival delay after landing");
        }
        DelayId delayId = DelayId.generate();
        record(new DelayRegisteredEvent(id, delayId, DelayType.ARRIVAL, code, minutes, description));
        record(new ETAChangedEvent(id, aircraftRegistration, arrivalAirport, calculateETA()));
        return findDelay(delayId);
    }

    // flight planner corrects minutes or description of an existing delay
    public void changeDelay(DelayId delayId, DelayCode code, int minutes, String description) {
        Delay delay = findDelay(delayId);
        requireMutableState(delay);
        int previousMinutes = delay.getMinutes();
        record(new DelayChangedEvent(id, delayId, code, minutes, description));
        // a new code or description leaves the estimates alone, so partners hear nothing
        if (minutes == previousMinutes) {
            return;
        }
        if (delay.getType() == DelayType.DEPARTURE) {
            fireETDAndETAChanged();
        } else {
            record(new ETAChangedEvent(id, aircraftRegistration, arrivalAirport, calculateETA()));
        }
    }

    // removing the last departure delay resets ETD to STD and re-announces via MVT-ED + MVT-EA
    public void removeDelay(DelayId delayId) {
        Delay delay = findDelay(delayId);
        requireMutableState(delay);
        record(new DelayRemovedEvent(id, delayId));
        if (delay.getType() == DelayType.DEPARTURE) {
            fireETDAndETAChanged();
        } else {
            record(new ETAChangedEvent(id, aircraftRegistration, arrivalAirport, calculateETA()));
        }
    }

    // actual times

    // ATD is refused if the CPM from cargo has not arrived yet
    public void recordActualDeparture(OffsetDateTime atd, Duration tolerance) {
        requireState(FlightState.SCHEDULED, "record the actual departure");
        if (!loadFinalised) throw new LoadNotFinalisedException();
        validateActualTime(atd, calculateETD(), tolerance, "departure");
        // planners enter brussels time, telegrams and the event store are utc
        record(new ActualDepartureRecordedEvent(id, aircraftRegistration, atd.withOffsetSameInstant(ZoneOffset.UTC)));
    }

    // ATA cannot exceed ETA by more than the configured toleranceso planner must register a delay first if it does
    public void recordActualArrival(OffsetDateTime ata, Duration tolerance) {
        requireState(FlightState.DEPARTED, "record the actual arrival");
        if (!ata.isAfter(this.atd)) {
            throw new ArrivalBeforeDepartureException();
        }
        validateActualTime(ata, calculateETA(), tolerance, "arrival");
        record(new ActualArrivalRecordedEvent(id, aircraftRegistration, arrivalAirport, ata.withOffsetSameInstant(ZoneOffset.UTC)));
    }

    // finalised
    public void markLoadFinalised() {
        // cargo's event can arrive twice, also after departure, so a repeat is ignored
        if (loadFinalised) {
            return;
        }
        if (state != FlightState.SCHEDULED) {
            throw new InvalidFlightStateException("Load can only be finalised while the flight is scheduled");
        }
        record(new LoadFinalisedEvent(id));
    }

    // retention: the flight and everything about it goes, whatever its state
    public void remove() {
        record(new FlightRemovedEvent(id));
    }

    // calculated vlauess

    // ETD = STD + cumulative departure delay minutes
    public OffsetDateTime calculateETD() {
        int totalMinutes = departureDelays.stream().mapToInt(Delay::getMinutes).sum();
        return std.plusMinutes(totalMinutes);
    }

    // ETA = STA + all departure and arrival delay minutes and departure delays propagate into ETA
    public OffsetDateTime calculateETA() {
        int totalMinutes = departureDelays.stream().mapToInt(Delay::getMinutes).sum()
                + arrivalDelays.stream().mapToInt(Delay::getMinutes).sum();
        return sta.plusMinutes(totalMinutes);
    }

    // window opens relative to STD and closes relative to ETD so departure delays push the deadline forward
    public LoadingWindow calculateLoadingWindow(Duration openingOffset, Duration closingOffset) {
        return new LoadingWindow(std.minus(openingOffset), calculateETD().minus(closingOffset));
    }

    // events

    // a new event changes the state right away and waits to be stored and published
    private void record(DomainEvent event) {
        apply(event);
        uncommittedEvents.add(event);
    }

    // the only place where the state changes, used both for new events and for replaying stored ones
    private void apply(DomainEvent event) {
        switch (event) {
            case FlightCreatedEvent created -> state = FlightState.SCHEDULED;
            case DelayRegisteredEvent registered -> {
                Delay delay = new Delay(registered.delayId(), registered.code(), registered.minutes(),
                        registered.description(), registered.type());
                delaysOf(delay.getType()).add(delay);
            }
            case DelayChangedEvent changed ->
                    findDelay(changed.delayId()).change(changed.code(), changed.minutes(), changed.description());
            case DelayRemovedEvent removed -> {
                Delay delay = findDelay(removed.delayId());
                delaysOf(delay.getType()).remove(delay);
            }
            case LoadFinalisedEvent finalised -> loadFinalised = true;
            case ActualDepartureRecordedEvent departed -> {
                atd = departed.atd();
                state = FlightState.DEPARTED;
            }
            case ActualArrivalRecordedEvent arrived -> {
                ata = arrived.ata();
                state = FlightState.LANDED;
            }
            // announcements to partners only: ETD and ETA are calculated from the delays
            case ETDChangedEvent etdChanged -> { }
            case ETAChangedEvent etaChanged -> { }


            // never stored: removing the flight deletes its history
            case FlightRemovedEvent removed -> { }
            default -> throw new IllegalStateException("Unknown flight event: " + event);
        }
    }

    // helpers

    private List<Delay> delaysOf(DelayType type) {
        return type == DelayType.DEPARTURE ? departureDelays : arrivalDelays;
    }

    private void requireState(FlightState required, String action) {
        if (state != required) {
            throw new InvalidFlightStateException(
                "Cannot %s: flight is %s, expected %s".formatted(action, state, required));
        }
    }

    private void requireMutableState(Delay delay) {
        if (delay.getType() == DelayType.DEPARTURE && state != FlightState.SCHEDULED) {
            throw new InvalidFlightStateException("Departure delays cannot be changed after departure");
        }
        if (delay.getType() == DelayType.ARRIVAL && state == FlightState.LANDED) {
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
        return getAllDelays().stream()
                .filter(d -> d.getId().equals(id))
                .findFirst()
                .orElseThrow(() -> new DelayNotFoundException(id));
    }

    private void fireETDAndETAChanged() {
        record(new ETDChangedEvent(id, aircraftRegistration, calculateETD()));
        record(new ETAChangedEvent(id, aircraftRegistration, arrivalAirport, calculateETA()));
    }

    // getters

    public FlightId getId() { return id; }
    public FlightState getState() { return state; }
    public OffsetDateTime getStd() { return std; }
    public OffsetDateTime getSta() { return sta; }
    public AirportCode getArrivalAirport() { return arrivalAirport; }
    public String getAircraftRegistration() { return aircraftRegistration; }
    public OffsetDateTime getAtd() { return atd; }
    public OffsetDateTime getAta() { return ata; }
    public boolean isLoadFinalised() { return loadFinalised; }
    public List<Delay> getDepartureDelays() { return List.copyOf(departureDelays); }
    public List<Delay> getArrivalDelays() { return List.copyOf(arrivalDelays); }
    public List<Delay> getAllDelays() {
        List<Delay> all = new ArrayList<>(departureDelays);
        all.addAll(arrivalDelays);
        return List.copyOf(all);
    }

    // the stored history that was replayed
    public List<DomainEvent> getEventStore() {
        return List.copyOf(eventStore);
    }

    public List<DomainEvent> getDomainEvents() {
        return List.copyOf(uncommittedEvents);
    }

    public void clearDomainEvents() {
        eventStore.addAll(uncommittedEvents);
        uncommittedEvents.clear();
    }
}
