package be.kdg.programming6.cargo.core;

import be.kdg.programming6.cargo.domain.CargoPolicy;
import be.kdg.programming6.cargo.port.in.GetCargoPolicyUseCase;
import be.kdg.programming6.cargo.port.out.CargoPolicyLoadPort;
import org.springframework.stereotype.Service;


@Service
class DefaultGetCargoPolicyUseCase implements GetCargoPolicyUseCase {

    private final CargoPolicyLoadPort cargoPolicyLoadPort;

    DefaultGetCargoPolicyUseCase(CargoPolicyLoadPort cargoPolicyLoadPort) {
        this.cargoPolicyLoadPort = cargoPolicyLoadPort;
    }

    // Returns the thresholds currently governing cargo load checks and finalisation decisions
    @Override
    public CargoPolicy getCargoPolicy() {
        return cargoPolicyLoadPort.getCargoPolicy();
    }
}
