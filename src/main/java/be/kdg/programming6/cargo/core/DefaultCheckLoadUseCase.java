package be.kdg.programming6.cargo.core;

import be.kdg.programming6.cargo.domain.CargoPolicy;
import be.kdg.programming6.cargo.domain.CheckReport;
import be.kdg.programming6.cargo.domain.FlightLoad;
import be.kdg.programming6.cargo.domain.exception.FlightLoadNotFoundException;
import be.kdg.programming6.cargo.domain.checks.LoadCheck;
import be.kdg.programming6.cargo.port.in.CheckLoadUseCase;
import be.kdg.programming6.cargo.port.out.CargoPolicyLoadPort;
import be.kdg.programming6.cargo.port.out.CargoLoadPort;
import be.kdg.programming6.common.FlightId;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;


@Service
class DefaultCheckLoadUseCase implements CheckLoadUseCase {

    private final CargoLoadPort cargoLoadPort;
    private final CargoPolicyLoadPort cargoPolicyLoadPort;
    private final List<LoadCheck> loadChecks;

    DefaultCheckLoadUseCase(CargoLoadPort cargoLoadPort,
                             CargoPolicyLoadPort cargoPolicyLoadPort,
                             List<LoadCheck> loadChecks) {
        this.cargoLoadPort = cargoLoadPort;
        this.cargoPolicyLoadPort = cargoPolicyLoadPort;
        this.loadChecks = loadChecks;
    }

    // Inspects the current cargo arrangement against the active thresholds
    @Override
    @Transactional(readOnly = true)
    public CheckReport check(FlightId flightId) {
        FlightLoad load = cargoLoadPort.findByFlightId(flightId)
                .orElseThrow(() -> new FlightLoadNotFoundException(flightId));
        CargoPolicy policy = cargoPolicyLoadPort.getCargoPolicy();
        return load.checkLoad(loadChecks, policy);
    }
}
