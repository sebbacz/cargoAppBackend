package be.kdg.programming6.flights.adapter.out;

import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

interface FlightEventJpaRepository extends JpaRepository<FlightEventJpaEntity, UUID> {

    // one flights history in time order, so replay rebuilds its current state
    List<FlightEventJpaEntity> findByFlightNumberAndScheduledDepartureDateAndDepartureAirportOrderByPointInTimeAsc(
            String flightNumber, LocalDate scheduledDepartureDate, String departureAirport);

    // the created event tells whether the flight exists
    boolean existsByFlightNumberAndScheduledDepartureDateAndDepartureAirportAndType(
            String flightNumber, LocalDate scheduledDepartureDate, String departureAirport, FlightEventType type);

    // the created event of every flight scheduled on or before the date, one per flight
    List<FlightEventJpaEntity> findByTypeAndScheduledDepartureDateLessThanEqual(FlightEventType type, LocalDate date);

    // retention removes a flights whole history
    void deleteByFlightNumberAndScheduledDepartureDateAndDepartureAirport(
            String flightNumber, LocalDate scheduledDepartureDate, String departureAirport);

    // every flights history in time order, split per flight before replay
    List<FlightEventJpaEntity> findAllByOrderByPointInTimeAsc();
}
