package be.kdg.programming6.flights.adapter.out;

import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

interface FlightJpaRepository extends JpaRepository<FlightJpaEntity, UUID> {

    Optional<FlightJpaEntity> findByFlightNumberAndScheduledDepartureDateAndDepartureAirport(
            String flightNumber, LocalDate scheduledDepartureDate, String departureAirport);

    boolean existsByFlightNumberAndScheduledDepartureDateAndDepartureAirport(
            String flightNumber, LocalDate scheduledDepartureDate, String departureAirport);

    List<FlightJpaEntity> findByScheduledDepartureDateBefore(LocalDate cutoff);

    void deleteByFlightNumberAndScheduledDepartureDateAndDepartureAirport(
            String flightNumber, LocalDate scheduledDepartureDate, String departureAirport);
}
