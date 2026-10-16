package be.kdg.programming6.flights.adapter.out;

import be.kdg.programming6.common.AirportCode;
import be.kdg.programming6.common.FlightId;
import be.kdg.programming6.flights.domain.*;
import be.kdg.programming6.flights.port.out.FlightLoadPort;
import be.kdg.programming6.flights.port.out.FlightUpdatePort;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Component
@Order(1)
class FlightPersistenceAdapter implements FlightLoadPort, FlightUpdatePort {

    private final FlightJpaRepository flights;

    FlightPersistenceAdapter(FlightJpaRepository flights) {
        this.flights = flights;
    }

    @Override
    public Optional<Flight> findById(FlightId id) {
        return flights.findByFlightNumberAndScheduledDepartureDateAndDepartureAirport(
                id.flightNumber(), id.scheduledDepartureDate(), id.departureAirport().code())
                .map(this::toDomain);
    }

    @Override
    public boolean existsById(FlightId id) {
        return flights.existsByFlightNumberAndScheduledDepartureDateAndDepartureAirport(
                id.flightNumber(), id.scheduledDepartureDate(), id.departureAirport().code());
    }

    @Override
    public List<Flight> findAll() {
        return flights.findAll().stream()
                .map(this::toDomain)
                .toList();
    }

    @Override
    public List<Flight> findAllScheduledBefore(LocalDate cutoff) {
        return flights.findByScheduledDepartureDateBefore(cutoff).stream()
                .map(this::toDomain)
                .toList();
    }

    @Override
    public void update(Flight flight) {
        FlightId fid = flight.id();
        UUID existingId = flights
                .findByFlightNumberAndScheduledDepartureDateAndDepartureAirport(
                        fid.flightNumber(), fid.scheduledDepartureDate(), fid.departureAirport().code())
                .map(FlightJpaEntity::getId)
                .orElseGet(UUID::randomUUID);
        flights.save(toJpaEntity(existingId, flight));
    }

    @Override
    public void delete(FlightId id) {
        flights.deleteByFlightNumberAndScheduledDepartureDateAndDepartureAirport(
                id.flightNumber(), id.scheduledDepartureDate(), id.departureAirport().code());
    }

    private FlightJpaEntity toJpaEntity(UUID id, Flight flight) {
        FlightId fid = flight.id();
        FlightJpaEntity entity = new FlightJpaEntity(
                id,
                fid.flightNumber(),
                fid.scheduledDepartureDate(),
                fid.departureAirport().code(),
                flight.std(),
                flight.sta(),
                flight.arrivalAirport().code(),
                flight.aircraftRegistration(),
                flight.state(),
                flight.atd(),
                flight.ata(),
                flight.isLoadFinalised());
        entity.setDelays(flight.allDelays().stream()
                .map(d -> toDelayEntity(d, entity))
                .toList());
        return entity;
    }

    private DelayJpaEntity toDelayEntity(Delay delay, FlightJpaEntity flight) {
        return new DelayJpaEntity(
                delay.id().value(),
                flight,
                delay.code().value(),
                delay.minutes(),
                delay.description(),
                delay.type());
    }

    private Flight toDomain(FlightJpaEntity entity) {
        FlightId flightId = new FlightId(
                entity.getFlightNumber(),
                entity.getScheduledDepartureDate(),
                new AirportCode(entity.getDepartureAirport()));

        List<Delay> departureDelays = entity.getDelays().stream()
                .filter(d -> d.getType() == DelayType.DEPARTURE)
                .map(this::toDelay)
                .toList();

        List<Delay> arrivalDelays = entity.getDelays().stream()
                .filter(d -> d.getType() == DelayType.ARRIVAL)
                .map(this::toDelay)
                .toList();

        return Flight.restore(
                flightId,
                entity.getStd(),
                entity.getSta(),
                new AirportCode(entity.getArrivalAirport()),
                entity.getAircraftRegistration(),
                entity.getState(),
                departureDelays,
                arrivalDelays,
                entity.getAtd(),
                entity.getAta(),
                entity.isLoadFinalised());
    }

    private Delay toDelay(DelayJpaEntity entity) {
        return new Delay(
                new DelayId(entity.getId()),
                new DelayCode(entity.getCode()),
                entity.getMinutes(),
                entity.getDescription(),
                entity.getType());
    }
}
