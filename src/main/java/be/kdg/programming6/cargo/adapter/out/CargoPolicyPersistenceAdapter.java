package be.kdg.programming6.cargo.adapter.out;

import be.kdg.programming6.cargo.domain.CargoPolicy;
import be.kdg.programming6.cargo.port.out.CargoPolicyLoadPort;
import be.kdg.programming6.cargo.port.out.CargoPolicyUpdatePort;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
class CargoPolicyPersistenceAdapter implements CargoPolicyLoadPort, CargoPolicyUpdatePort {

    private static final int POLICY_ID = 1;

    private final CargoPolicyJpaRepository repository;

    CargoPolicyPersistenceAdapter(CargoPolicyJpaRepository repository) {
        this.repository = repository;
    }

    @Override
    @Transactional(readOnly = true)
    public CargoPolicy getCargoPolicy() {
        return repository.findById(POLICY_ID)
                .map(e -> new CargoPolicy(
                        e.getMaxLateralWeightDifferencePercent(),
                        e.getOffloadingCheckKind()))
                .orElseGet(CargoPolicy::defaults);
    }

    @Override
    @Transactional
    public void save(CargoPolicy policy) {
        repository.save(new CargoPolicyJpaEntity(
                POLICY_ID,
                policy.maxLateralWeightDifferencePercent(),
                policy.offloadingCheckKind()));
    }
}
