package be.kdg.programming6.flights.adapter.out;

import be.kdg.programming6.common.AirportCode;
import be.kdg.programming6.common.FlightId;
import be.kdg.programming6.common.events.DomainEvent;
import be.kdg.programming6.common.events.FlightRemovedEvent;
import be.kdg.programming6.flights.domain.Flight;
import be.kdg.programming6.flights.port.out.FlightLoadPort;
import be.kdg.programming6.flights.port.out.FlightUpdatePort;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import tools.jackson.databind.json.JsonMapper;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;



@Component
@Order(1)
class FlightPersistenceAdapter implements FlightLoadPort, FlightUpdatePort {

    private final FlightEventJpaRepository events;
    private final JsonMapper jsonMapper;

    FlightPersistenceAdapter(FlightEventJpaRepository events, JsonMapper jsonMapper) {
        this.events = events;
        this.jsonMapper = jsonMapper;
    }

    @Override
    public Optional<Flight> findById(FlightId id) {
        List<FlightEventJpaEntity> history = events
                .findByFlightNumberAndScheduledDepartureDateAndDepartureAirportOrderByPointInTimeAsc(
                        id.flightNumber(), id.scheduledDepartureDate(), id.departureAirport().code());
        return history.isEmpty() ? Optional.empty() : Optional.of(replay(history));
    }

    @Override
    public boolean existsById(FlightId id) {
        return events.existsByFlightNumberAndScheduledDepartureDateAndDepartureAirportAndType(
                id.flightNumber(), id.scheduledDepartureDate(), id.departureAirport().code(), FlightEventType.CREATED);
    }

    @Override
    public List<Flight> findAll() {
        return replayPerFlight(events.findAllByOrderByPointInTimeAsc());
    }

    @Override
    public List<FlightId> findIdsDepartingOnOrBefore(LocalDate date) {
        return events.findByTypeAndScheduledDepartureDateLessThanEqual(FlightEventType.CREATED, date).stream()
                .map(this::toFlightId)
                .toList();
    }

    // only the new events are inserted, the stored history never changes
    // except for retention: a removed flight takes its whole history with it
    @Override
    public void update(Flight flight) {
        if (flight.getDomainEvents().stream().anyMatch(FlightRemovedEvent.class::isInstance)) {
            FlightId id = flight.getId();
            events.deleteByFlightNumberAndScheduledDepartureDateAndDepartureAirport(
                    id.flightNumber(), id.scheduledDepartureDate(), id.departureAirport().code());
            return;
        }
        events.saveAll(flight.getDomainEvents().stream()
                .map(event -> toJpaEntity(flight, event))
                .toList());
    }

    private List<Flight> replayPerFlight(List<FlightEventJpaEntity> allEvents) {
        Map<FlightId, List<FlightEventJpaEntity>> historyPerFlight = new LinkedHashMap<>();
        allEvents.forEach(entity ->
                historyPerFlight.computeIfAbsent(toFlightId(entity), id -> new ArrayList<>()).add(entity));

        return historyPerFlight.values().stream()
                .map(this::replay)
                .toList();
    }

    private Flight replay(List<FlightEventJpaEntity> history) {
        return Flight.replay(history.stream().map(this::toDomainEvent).toList());
    }

    private FlightId toFlightId(FlightEventJpaEntity entity) {
        return new FlightId(entity.getFlightNumber(), entity.getScheduledDepartureDate(),
                new AirportCode(entity.getDepartureAirport()));
    }

    private DomainEvent toDomainEvent(FlightEventJpaEntity entity) {
        FlightEventType type = entity.getType();
        // every event still has its first shape; once one changes, an older version is upcast here instead
        if (entity.getVersion() != type.version()) {
            throw new IllegalStateException("No upcaster for " + type + " version " + entity.getVersion()
                    + " to version " + type.version());
        }
        return jsonMapper.readValue(entity.getPayload(), type.eventClass());
    }

    private FlightEventJpaEntity toJpaEntity(Flight flight, DomainEvent event) {
        FlightEventType type = FlightEventType.of(event);
        FlightId id = flight.getId();
        return new FlightEventJpaEntity(event.eventUUID(), id.flightNumber(), id.scheduledDepartureDate(),
                id.departureAirport().code(), type, type.version(), event.eventPit(),
                jsonMapper.writeValueAsString(event));
    }
}
