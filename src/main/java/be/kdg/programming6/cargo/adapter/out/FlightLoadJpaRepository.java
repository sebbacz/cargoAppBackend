package be.kdg.programming6.cargo.adapter.out;

import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;

interface FlightLoadJpaRepository extends JpaRepository<FlightLoadJpaEntity, UUID> {

    Optional<FlightLoadJpaEntity> findByFlightNumberAndScheduledDepartureDateAndDepartureAirport(
            String flightNumber, LocalDate scheduledDepartureDate, String departureAirport);

    // the bookings go with it
    void deleteByFlightNumberAndScheduledDepartureDateAndDepartureAirport(
            String flightNumber, LocalDate scheduledDepartureDate, String departureAirport);
}
