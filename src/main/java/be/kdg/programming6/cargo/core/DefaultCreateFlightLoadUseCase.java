package be.kdg.programming6.cargo.core;

import be.kdg.programming6.cargo.domain.FlightLoad;
import be.kdg.programming6.cargo.domain.FloorPlan;
import be.kdg.programming6.cargo.port.in.CreateFlightLoadCommand;
import be.kdg.programming6.cargo.port.in.CreateFlightLoadUseCase;
import be.kdg.programming6.cargo.port.out.CargoLoadPort;
import be.kdg.programming6.cargo.port.out.CargoUpdatePort;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

// creates the matching FlightLoad so cargo is ready to receive ulds
// a redelivered FlightCreated event finds the load already there and does nothing
@Service
class DefaultCreateFlightLoadUseCase implements CreateFlightLoadUseCase {

    private static final Logger logger = LoggerFactory.getLogger(DefaultCreateFlightLoadUseCase.class);

    private final CargoLoadPort cargoLoadPort;
    private final List<CargoUpdatePort> cargoUpdatePorts;

    DefaultCreateFlightLoadUseCase(CargoLoadPort cargoLoadPort, List<CargoUpdatePort> cargoUpdatePorts) {
        this.cargoLoadPort = cargoLoadPort;
        this.cargoUpdatePorts = cargoUpdatePorts;
    }

    @Override
    @Transactional
    public void create(CreateFlightLoadCommand command) {
        if (cargoLoadPort.findByFlightId(command.flightId()).isPresent()) {
            logger.warn("flight load already exists for {}, skipping creation", command.flightId());
            return;
        }

        FlightLoad load = FlightLoad.create(command.flightId(), command.flightDestination(),
                FloorPlan.boeing747400MainDeck());
        cargoUpdatePorts.forEach(port -> port.update(load));
    }
}
