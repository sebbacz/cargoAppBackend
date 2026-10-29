package be.kdg.programming6.cargo.core;

import be.kdg.programming6.cargo.port.in.RemoveFlightLoadCommand;
import be.kdg.programming6.cargo.port.in.RemoveFlightLoadUseCase;
import be.kdg.programming6.cargo.port.out.CargoDeletePort;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

// the load and its bookings go with the flight, whether it was declared final or not
@Service
class DefaultRemoveFlightLoadUseCase implements RemoveFlightLoadUseCase {

    private static final Logger logger = LoggerFactory.getLogger(DefaultRemoveFlightLoadUseCase.class);

    private final CargoDeletePort cargoDeletePort;

    DefaultRemoveFlightLoadUseCase(CargoDeletePort cargoDeletePort) {
        this.cargoDeletePort = cargoDeletePort;
    }

    @Override
    @Transactional
    public void remove(RemoveFlightLoadCommand command) {
        cargoDeletePort.deleteByFlightId(command.flightId());
        logger.info("Load of flight {} removed with the flight", command.flightId());
    }
}
