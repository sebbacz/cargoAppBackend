package be.kdg.programming6.cargo.core;

import be.kdg.programming6.cargo.domain.CargoPolicy;
import be.kdg.programming6.cargo.port.in.CargoPolicyQuery;
import be.kdg.programming6.cargo.port.out.CargoPolicyLoadPort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;


@Service
class DefaultCargoPolicyQuery implements CargoPolicyQuery {

    private final CargoPolicyLoadPort cargoPolicyLoadPort;

    DefaultCargoPolicyQuery(CargoPolicyLoadPort cargoPolicyLoadPort) {
        this.cargoPolicyLoadPort = cargoPolicyLoadPort;
    }

    // Returns the thresholds currently governing cargo load checks and finalisation decisions
    @Override
    @Transactional(readOnly = true)
    public CargoPolicy cargoPolicy() {
        return cargoPolicyLoadPort.getCargoPolicy();
    }
}
