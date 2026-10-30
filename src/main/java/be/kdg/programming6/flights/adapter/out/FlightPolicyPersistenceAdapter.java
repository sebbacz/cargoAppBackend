package be.kdg.programming6.flights.adapter.out;

import be.kdg.programming6.flights.domain.FlightPolicy;
import be.kdg.programming6.flights.port.out.FlightPolicyLoadPort;
import be.kdg.programming6.flights.port.out.FlightPolicyUpdatePort;
import org.springframework.stereotype.Component;

import java.time.Duration;

@Component
class FlightPolicyPersistenceAdapter implements FlightPolicyLoadPort, FlightPolicyUpdatePort {

    private static final int POLICY_ID = 1;

    private final FlightPolicyJpaRepository repository;

    FlightPolicyPersistenceAdapter(FlightPolicyJpaRepository repository) {
        this.repository = repository;
    }

    @Override
    public FlightPolicy get() {
        return repository.findById(POLICY_ID)
                .map(e -> new FlightPolicy(
                        Duration.ofSeconds(e.getLoadingWindowOpeningSeconds()),
                        Duration.ofSeconds(e.getLoadingWindowClosingSeconds()),
                        Duration.ofSeconds(e.getActualTimeToleranceSeconds()),
                        Duration.ofSeconds(e.getRetentionSeconds())))
                .orElseGet(FlightPolicy::defaults);
    }

    @Override
    public void save(FlightPolicy policy) {
        repository.save(new FlightPolicyJpaEntity(
                POLICY_ID,
                policy.loadingWindowOpening().toSeconds(),
                policy.loadingWindowClosing().toSeconds(),
                policy.actualTimeTolerance().toSeconds(),
                policy.retention().toSeconds()));
    }
}
