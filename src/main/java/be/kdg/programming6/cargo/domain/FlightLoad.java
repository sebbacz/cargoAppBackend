package be.kdg.programming6.cargo.domain;

import be.kdg.programming6.cargo.domain.checks.LoadCheck;
import be.kdg.programming6.cargo.domain.events.PositionAssignedEvent;
import be.kdg.programming6.cargo.domain.events.UldBookedEvent;
import be.kdg.programming6.cargo.domain.exception.HardCheckFailedException;
import be.kdg.programming6.cargo.domain.exception.LoadAlreadyFinalisedException;
import be.kdg.programming6.cargo.domain.exception.LoadingWindowClosedException;
import be.kdg.programming6.cargo.domain.exception.UldAlreadyBookedException;
import be.kdg.programming6.common.AirportCode;
import be.kdg.programming6.common.FlightId;
import be.kdg.programming6.common.events.DomainEvent;
import be.kdg.programming6.common.events.LoadDeclaredFinalEvent;
import be.kdg.programming6.common.events.PlacedUldInfo;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;


public class FlightLoad {

    private final List<DomainEvent> domainEvents = new ArrayList<>();
    private final FlightId flightId;
    private final AirportCode flightDestination;
    private final FloorPlan floorPlan;
    private final List<UldBooking> bookings;
    private boolean finalised;

    private FlightLoad(FlightId flightId, AirportCode flightDestination, FloorPlan floorPlan) {
        this.flightId = Objects.requireNonNull(flightId);
        this.flightDestination = Objects.requireNonNull(flightDestination);
        this.floorPlan = Objects.requireNonNull(floorPlan);
        this.bookings = new ArrayList<>();
        this.finalised = false;
    }

    // creates a new empty load for a flight that has just been scheduled
    public static FlightLoad create(FlightId flightId, AirportCode flightDestination, FloorPlan floorPlan) {
        return new FlightLoad(flightId, flightDestination, floorPlan);
    }

    // reconstitutes a load from persisted state without triggering business rules or events
    public static FlightLoad restore(FlightId flightId, AirportCode flightDestination,
                                          FloorPlan floorPlan, List<UldBooking> bookings, boolean finalised) {
        FlightLoad load = new FlightLoad(flightId, flightDestination, floorPlan);
        load.bookings.addAll(bookings);
        load.finalised = finalised;
        return load;
    }

    // booking

    // registers a ULD on this flight and rejected if already booked or load is finalised
    public void bookUld(UldCode code, Weight weight, AirportCode destination) {
        requireNotFinalised();
        if (isAlreadyBooked(code)) {
            throw new UldAlreadyBookedException(code);
        }
        bookings.add(new UldBooking(code, weight, destination));
        domainEvents.add(new UldBookedEvent(flightId, code, weight, destination));
    }

    // load planning



    // places a booked ULD on a floor plan position ->>>only allowed while the loading window is open
    public void assignPosition(UldCode code, Position position, boolean isLoadingWindowOpen) {
        requireNotFinalised();
        if (!isLoadingWindowOpen) {
            throw new LoadingWindowClosedException();
        }
        if (!floorPlan.hasPosition(position)) {
            throw new IllegalArgumentException("Position %s does not exist on this aircraft".formatted(position));
        }
        if (isPositionOccupied(position)) {
            throw new IllegalArgumentException("Position %s is already occupied".formatted(position));
        }
        findBooking(code).assignPosition(position);
        domainEvents.add(new PositionAssignedEvent(flightId, code, position));
    }

    //  load checks

    // runs all load checks and returns the full report without changing any state
    public CheckReport checkLoad(List<LoadCheck> checks, CargoPolicy policy) {
        List<CheckResult> results = checks.stream()
                .map(c -> c.check(this, floorPlan, flightDestination, policy))
                .toList();
        return new CheckReport(results);
    }

    //  warnings require explicit confirmation before finalisation
    // locks the load for departure; hard failures always block, soft warnings require explicit planner sign-off
    public CheckReport declareFinal(List<LoadCheck> checks, CargoPolicy policy, boolean softWarningsConfirmed) {
        requireNotFinalised();

        CheckReport report = checkLoad(checks, policy);

        if (!report.allHardChecksPassed()) {
            throw new HardCheckFailedException(report);
        }
        if (report.hasSoftWarnings() && !softWarningsConfirmed) {
            throw new IllegalStateException(
                "Soft check warnings must be confirmed by the load planner before finalisation");
        }

        this.finalised = true;

        List<PlacedUldInfo> placedInfos = placedBookings().stream()
                .map(b -> new PlacedUldInfo(
                        b.uldCode().code(),
                        b.position().code(),
                        b.weight().inKilograms(),
                        b.destination()))
                .toList();
        domainEvents.add(new LoadDeclaredFinalEvent(flightId, placedInfos));
        return report;
    }

    // helpers

    // guard used by every mutating operation — a finalised load is immutable
    private void requireNotFinalised() {
        if (finalised) throw new LoadAlreadyFinalisedException();
    }

    // a ULD code uniquely identifies a container; duplicates on the same flight are not allowed
    private boolean isAlreadyBooked(UldCode code) {
        return bookings.stream().anyMatch(b -> b.uldCode().equals(code));
    }

    // two ULDs cannot share the same floor-plan position
    private boolean isPositionOccupied(Position position) {
        return bookings.stream().filter(UldBooking::hasPosition).anyMatch(b -> b.position().equals(position));
    }

    // throws if the ULD was never booked — callers must book before they can place
    private UldBooking findBooking(UldCode code) {
        return bookings.stream()
                .filter(b -> b.uldCode().equals(code))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("ULD %s is not booked on this flight".formatted(code)));
    }

    //getters

    public FlightId flightId() { return flightId; }
    public AirportCode flightDestination() { return flightDestination; }
    public FloorPlan floorPlan() { return floorPlan; }
    public boolean isFinalised() { return finalised; }
    public List<UldBooking> bookings() { return Collections.unmodifiableList(bookings); }
    public List<UldBooking> placedBookings() {
        return bookings.stream().filter(UldBooking::hasPosition).toList();
    }

    public List<DomainEvent> getDomainEvents() {
        return List.copyOf(domainEvents);
    }

    public void clearDomainEvents() {
        domainEvents.clear();
    }



}
