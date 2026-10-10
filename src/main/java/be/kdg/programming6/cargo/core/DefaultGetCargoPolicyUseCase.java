package be.kdg.programming6.cargo.core;

import be.kdg.programming6.cargo.domain.CargoPolicy;
import be.kdg.programming6.cargo.port.in.GetCargoPolicyUseCase;
import be.kdg.programming6.cargo.port.out.CargoPolicyLoadPort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;


@Service
class DefaultGetCargoPolicyUseCase implements GetCargoPolicyUseCase {

    private final CargoPolicyLoadPort cargoPolicyLoadPort;

    DefaultGetCargoPolicyUseCase(CargoPolicyLoadPort cargoPolicyLoadPort) {
        this.cargoPolicyLoadPort = cargoPolicyLoadPort;
    }

    // Returns the thresholds currently governing cargo load checks and finalisation decisions
    @Override
    @Transactional(readOnly = true)
    public CargoPolicy getCargoPolicy() {
        return cargoPolicyLoadPort.getCargoPolicy();
    }
}
