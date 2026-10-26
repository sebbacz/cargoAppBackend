package be.kdg.programming6.cargo.core;

import be.kdg.programming6.cargo.domain.FlightLoad;
import be.kdg.programming6.cargo.domain.exception.FlightLoadNotFoundException;
import be.kdg.programming6.cargo.port.in.AssignPositionCommand;
import be.kdg.programming6.cargo.port.in.AssignPositionUseCase;
import be.kdg.programming6.cargo.port.out.CargoLoadPort;
import be.kdg.programming6.cargo.port.out.CargoUpdatePort;
import be.kdg.programming6.cargo.port.out.LoadingWindowPort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;


@Service
class DefaultAssignPositionUseCase implements AssignPositionUseCase {

    private final CargoLoadPort cargoLoadPort;
    private final LoadingWindowPort loadingWindowPort;
    private final List<CargoUpdatePort> cargoUpdatePorts;

    DefaultAssignPositionUseCase(CargoLoadPort cargoLoadPort,
                                  LoadingWindowPort loadingWindowPort,
                                  List<CargoUpdatePort> cargoUpdatePorts) {
        this.cargoLoadPort = cargoLoadPort;
        this.loadingWindowPort = loadingWindowPort;
        this.cargoUpdatePorts = List.copyOf(cargoUpdatePorts);
    }

    // place booked ULD onto a floor plan position on the aircraft, only permitted while the loading window before estimated departure is open
    @Override
    @Transactional
    public void assign(AssignPositionCommand command) {
        FlightLoad load = cargoLoadPort.findByFlightId(command.flightId())
                .orElseThrow(() -> new FlightLoadNotFoundException(command.flightId()));
        boolean windowOpen = loadingWindowPort.isLoadingWindowOpen(command.flightId());
        load.assignPosition(command.uldCode(), command.position(), windowOpen);
        cargoUpdatePorts.forEach(port -> port.update(load));
    }
}
