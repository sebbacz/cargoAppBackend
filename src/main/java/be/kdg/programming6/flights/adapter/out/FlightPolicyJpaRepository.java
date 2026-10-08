package be.kdg.programming6.flights.adapter.out;

import org.springframework.data.jpa.repository.JpaRepository;

interface FlightPolicyJpaRepository extends JpaRepository<FlightPolicyJpaEntity, Integer> {
}
