package be.kdg.programming6.cargo.core;

import be.kdg.programming6.cargo.domain.CargoPolicy;
import be.kdg.programming6.cargo.domain.CheckReport;
import be.kdg.programming6.cargo.domain.FlightLoad;
import be.kdg.programming6.cargo.domain.exception.FlightLoadNotFoundException;
import be.kdg.programming6.cargo.domain.checks.LoadCheck;
import be.kdg.programming6.cargo.port.in.DeclareLoadFinalCommand;
import be.kdg.programming6.cargo.port.in.DeclareLoadFinalUseCase;
import be.kdg.programming6.cargo.port.out.CargoPolicyLoadPort;
import be.kdg.programming6.cargo.port.out.CargoLoadPort;
import be.kdg.programming6.cargo.port.out.CargoUpdatePort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;


@Service
class DefaultDeclareLoadFinalUseCase implements DeclareLoadFinalUseCase {

    private final CargoLoadPort cargoLoadPort;
    private final CargoPolicyLoadPort cargoPolicyLoadPort;
    private final List<LoadCheck> loadChecks;
    private final List<CargoUpdatePort> cargoUpdatePorts;

    DefaultDeclareLoadFinalUseCase(CargoLoadPort cargoLoadPort,
                                    CargoPolicyLoadPort cargoPolicyLoadPort,
                                    List<LoadCheck> loadChecks,
                                    List<CargoUpdatePort> cargoUpdatePorts) {
        this.cargoLoadPort = cargoLoadPort;
        this.cargoPolicyLoadPort = cargoPolicyLoadPort;
        this.loadChecks = loadChecks;
        this.cargoUpdatePorts = List.copyOf(cargoUpdatePorts);
    }

    // locks the cargo for departure critical safety violations block finalisation
    @Override
    @Transactional
    public CheckReport declareFinal(DeclareLoadFinalCommand command) {
        FlightLoad load = cargoLoadPort.findByFlightId(command.flightId())
                .orElseThrow(() -> new FlightLoadNotFoundException(command.flightId()));
        CargoPolicy policy = cargoPolicyLoadPort.getCargoPolicy();
        CheckReport report = load.declareFinal(loadChecks, policy, command.softWarningsConfirmed());
        cargoUpdatePorts.forEach(port -> port.update(load));
        return report;
    }
}
