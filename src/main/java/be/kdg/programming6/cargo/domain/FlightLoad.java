package be.kdg.programming6.cargo.domain;

import be.kdg.programming6.cargo.domain.checks.AllCargoLoadedCheck;
import be.kdg.programming6.cargo.domain.checks.LateralBalanceCheck;
import be.kdg.programming6.cargo.domain.checks.LoadCheck;
import be.kdg.programming6.cargo.domain.checks.OffloadingCheck;
import be.kdg.programming6.cargo.domain.events.PositionAssignedEvent;
import be.kdg.programming6.cargo.domain.events.UldBookedEvent;
import be.kdg.programming6.cargo.domain.exception.HardCheckFailedException;
import be.kdg.programming6.cargo.domain.exception.SoftWarningsNotConfirmedException;
import be.kdg.programming6.cargo.domain.exception.LoadAlreadyFinalisedException;
import be.kdg.programming6.cargo.domain.exception.LoadingWindowClosedException;
import be.kdg.programming6.cargo.domain.exception.PositionOccupiedException;
import be.kdg.programming6.cargo.domain.exception.UldAlreadyBookedException;
import be.kdg.programming6.cargo.domain.exception.UldNotBookedException;
import be.kdg.programming6.common.AirportCode;
import be.kdg.programming6.common.FlightId;
import be.kdg.programming6.common.events.DomainEvent;
import be.kdg.programming6.common.events.LoadDeclaredFinalEvent;
import be.kdg.programming6.common.events.PlacedUldInfo;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;


public class FlightLoad {

    // every load is held to the same safety rules
    private static final List<LoadCheck> CHECKS =
            List.of(new LateralBalanceCheck(), new OffloadingCheck(), new AllCargoLoadedCheck());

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

    //restore a load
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
        // a resent ULD is a duplicate first, also after final, so the feed ignores it instead of failing
        if (isAlreadyBooked(code)) {
            throw new UldAlreadyBookedException(code);
        }
        requireNotFinalised();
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
            throw new PositionOccupiedException(position);
        }
        findBooking(code).assignPosition(position);
        domainEvents.add(new PositionAssignedEvent(flightId, code, position));
    }

    //  load checks

    // runs all load checks and returns the full report without changing state
    public CheckReport checkLoad(CargoPolicy policy) {
        List<CheckResult> results = CHECKS.stream()
                .map(c -> c.check(this, floorPlan, flightDestination, policy))
                .toList();
        return new CheckReport(results);
    }

    //  warnings require explicit confirmation before finalisation
    // locks the load for departure
    public CheckReport declareFinal(CargoPolicy policy, boolean softWarningsConfirmed) {
        requireNotFinalised();

        CheckReport report = checkLoad(policy);

        if (!report.allHardChecksPassed()) {
            throw new HardCheckFailedException(report);
        }
        if (report.hasSoftWarnings() && !softWarningsConfirmed) {
            throw new SoftWarningsNotConfirmedException();
        }

        this.finalised = true;

        List<PlacedUldInfo> placedInfos = getPlacedBookings().stream()
                .map(b -> new PlacedUldInfo(
                        b.getUldCode().code(),
                        b.getPosition().code(),
                        b.getWeight().inKilograms(),
                        b.getDestination()))
                .toList();
        domainEvents.add(new LoadDeclaredFinalEvent(flightId, placedInfos));
        return report;
    }

    // helpers

    // finalised load is immutable
    private void requireNotFinalised() {
        if (finalised) throw new LoadAlreadyFinalisedException();
    }

    // a ULD code uniquely identifies a container
    // duplicates on the same flight are not allowed
    private boolean isAlreadyBooked(UldCode code) {
        return bookings.stream().anyMatch(b -> b.getUldCode().equals(code));
    }

    // two ULDs cannot share the same fllor position
    private boolean isPositionOccupied(Position position) {
        return bookings.stream().filter(UldBooking::hasPosition).anyMatch(b -> b.getPosition().equals(position));
    }

    // throws if the ULD was never booked — callers must book before they can place
    private UldBooking findBooking(UldCode code) {
        return bookings.stream()
                .filter(b -> b.getUldCode().equals(code))
                .findFirst()
                .orElseThrow(() -> new UldNotBookedException(code));
    }

    //getters

    public FlightId getFlightId() {
        return flightId;
    }
    public AirportCode getFlightDestination() {
        return flightDestination;
    }
    public FloorPlan getFloorPlan() {
        return floorPlan;
    }
    public boolean isFinalised() {
        return finalised;
    }
    public List<UldBooking> getBookings() {
        return List.copyOf(bookings);
    }
    public List<UldBooking> getPlacedBookings() {
        return bookings.stream().filter(UldBooking::hasPosition).toList();
    }

    public List<DomainEvent> getDomainEvents() {
        return List.copyOf(domainEvents);
    }

    public void clearDomainEvents() {
        domainEvents.clear();
    }



}
