package be.kdg.programming6.cargo.adapter.out;

import be.kdg.programming6.cargo.domain.*;
import be.kdg.programming6.cargo.port.out.CargoLoadPort;
import be.kdg.programming6.cargo.port.out.CargoUpdatePort;
import be.kdg.programming6.common.AirportCode;
import be.kdg.programming6.common.FlightId;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Component
@Order(1)
class CargoPersistenceAdapter implements CargoLoadPort, CargoUpdatePort {

    private final FlightLoadJpaRepository flightLoads;

    CargoPersistenceAdapter(FlightLoadJpaRepository flightLoads) {
        this.flightLoads = flightLoads;
    }

    // FlightId is a composite key — all three fields must match
    @Override
    public Optional<FlightLoad> findByFlightId(FlightId flightId) {
        return flightLoads.findByFlightNumberAndScheduledDepartureDateAndDepartureAirport(
                        flightId.flightNumber(),
                        flightId.scheduledDepartureDate(),
                        flightId.departureAirport().code())
                .map(this::toDomain);
    }

    // reuse the existing db rows UUID so JPA issues an UPDATE, not a second INSERT
    @Override
    public void update(FlightLoad flightLoad) {
        FlightId fid = flightLoad.flightId();
        UUID id = flightLoads.findByFlightNumberAndScheduledDepartureDateAndDepartureAirport(
                        fid.flightNumber(), fid.scheduledDepartureDate(), fid.departureAirport().code())
                .map(FlightLoadJpaEntity::getId)
                .orElseGet(UUID::randomUUID);
        flightLoads.save(toJpaEntity(id, flightLoad));
    }

  // maps the FlightLoad aggregate to its JPA entity for persistence
    private FlightLoadJpaEntity toJpaEntity(UUID id, FlightLoad load) {
        FlightId fid = load.flightId();
        FlightLoadJpaEntity entity = new FlightLoadJpaEntity(
                id,
                fid.flightNumber(),
                fid.scheduledDepartureDate(),
                fid.departureAirport().code(),
                load.flightDestination().code(),
                load.floorPlan().aircraftType(),
                load.isFinalised());
        entity.setBookings(load.bookings().stream()
                .map(b -> toBookingEntity(b, entity))
                .toList());
        return entity;
    }

    //  maps a ULD booking to its JPA entity linked to the flight load
    private UldBookingJpaEntity toBookingEntity(UldBooking booking, FlightLoadJpaEntity parent) {
        return new UldBookingJpaEntity(
                parent,
                booking.uldCode().code(),
                booking.weight().value(),
                booking.weight().unit().name(),
                booking.destination().code(),
                booking.hasPosition() ? booking.position().code() : null);
    }

    // rebuilds the FlightLoad aggregate from storage
    private FlightLoad toDomain(FlightLoadJpaEntity entity) {
        FlightId flightId = new FlightId(
                entity.getFlightNumber(),
                entity.getScheduledDepartureDate(),
                new AirportCode(entity.getDepartureAirport()));

        List<UldBooking> bookings = entity.getBookings().stream()
                .map(this::toBookingDomain)
                .toList();

        return FlightLoad.restore(
                flightId,
                new AirportCode(entity.getFlightDestination()),
                FloorPlan.boeing747400MainDeck(),
                bookings,
                entity.isFinalised());
    }

    //

    // rebuilds a ULD booking and places it on the floor plan only if it was already positioned.
    private UldBooking toBookingDomain(UldBookingJpaEntity entity) {
        UldBooking booking = new UldBooking(
                new UldCode(entity.getUldCode()),
                new Weight(entity.getWeightValue(), WeightUnit.valueOf(entity.getWeightUnit())),
                new AirportCode(entity.getDestination()));
        if (entity.getPosition() != null) {
            booking.assignPosition(new Position(entity.getPosition()));
        }
        return booking;
    }
}
