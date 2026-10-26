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

    // a flight is known by its number, departure date and departure airport
    @Override
    public Optional<FlightLoad> findByFlightId(FlightId flightId) {
        return flightLoads.findByFlightNumberAndScheduledDepartureDateAndDepartureAirport(
                        flightId.flightNumber(),
                        flightId.scheduledDepartureDate(),
                        flightId.departureAirport().code())
                .map(this::toDomain);
    }

    // a flight has only one load, so saving again overwrites it instead of adding a second one
    @Override
    public void update(FlightLoad flightLoad) {
        FlightId fid = flightLoad.flightId();
        UUID id = flightLoads.findByFlightNumberAndScheduledDepartureDateAndDepartureAirport(
                        fid.flightNumber(), fid.scheduledDepartureDate(), fid.departureAirport().code())
                .map(FlightLoadJpaEntity::getId)
                .orElseGet(UUID::randomUUID);
        flightLoads.save(toJpaEntity(id, flightLoad));
    }

    // stores the load with its bookings and whether it was declared final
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

    // a booking without a position is freight that is booked but not yet on the aircraft
    private UldBookingJpaEntity toBookingEntity(UldBooking booking, FlightLoadJpaEntity parent) {
        return new UldBookingJpaEntity(
                parent,
                booking.uldCode().code(),
                booking.weight().value(),
                booking.weight().unit().name(),
                booking.destination().code(),
                booking.hasPosition() ? booking.position().code() : null);
    }

    // reads the load back on the only aircraft type the airline flies today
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

    // a ULD gets its position back only if the load planner had already placed it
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
