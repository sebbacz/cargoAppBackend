package be.kdg.programming6.cargo.core;

import be.kdg.programming6.cargo.domain.FlightLoad;
import be.kdg.programming6.cargo.domain.exception.FlightLoadNotFoundException;
import be.kdg.programming6.cargo.port.in.BookUldCommand;
import be.kdg.programming6.cargo.port.out.CargoLoadPort;
import be.kdg.programming6.cargo.port.out.CargoUpdatePort;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Component
class UldBooker {

    private final CargoLoadPort cargoLoadPort;
    private final List<CargoUpdatePort> cargoUpdatePorts;

    UldBooker(CargoLoadPort cargoLoadPort, List<CargoUpdatePort> cargoUpdatePorts) {
        this.cargoLoadPort = cargoLoadPort;
        this.cargoUpdatePorts = List.copyOf(cargoUpdatePorts);
    }

    @Transactional
    void book(BookUldCommand command) {
        FlightLoad load = cargoLoadPort.findByFlightId(command.flightId())
                .orElseThrow(() -> new FlightLoadNotFoundException(command.flightId()));
        load.bookUld(command.uldCode(), command.weight(), command.destination());
        cargoUpdatePorts.forEach(port -> port.update(load));
    }
}
