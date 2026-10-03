package be.kdg.programming6.cargo.core;

import be.kdg.programming6.cargo.domain.FlightLoad;
import be.kdg.programming6.cargo.port.in.BookUldCommand;
import be.kdg.programming6.cargo.port.in.BookUldUseCase;
import be.kdg.programming6.cargo.port.out.CargoLoadPort;
import be.kdg.programming6.cargo.port.out.CargoUpdatePort;
import org.springframework.stereotype.Service;

import java.util.List;


@Service
class DefaultBookUldUseCase implements BookUldUseCase {

    private final CargoLoadPort cargoLoadPort;
    private final List<CargoUpdatePort> cargoUpdatePorts;

    DefaultBookUldUseCase(CargoLoadPort cargoLoadPort, List<CargoUpdatePort> cargoUpdatePorts) {
        this.cargoLoadPort = cargoLoadPort;
        this.cargoUpdatePorts = cargoUpdatePorts;
    }

    // Records a ULD onto the flights cargo, rejected if the same ULD is already booked or the load has been declared final
    @Override
    public void book(BookUldCommand command) {
        FlightLoad load = cargoLoadPort.findByFlightId(command.flightId())
                .orElseThrow(() -> new IllegalArgumentException("FlightLoad not found: " + command.flightId()));
        load.bookUld(command.uldCode(), command.weight(), command.destination());
        cargoUpdatePorts.forEach(port -> port.update(load));
    }
}
