package be.kdg.programming6.cargo.core;

import be.kdg.programming6.cargo.domain.FlightLoad;
import be.kdg.programming6.cargo.domain.exception.FlightLoadNotFoundException;
import be.kdg.programming6.cargo.port.in.FlightLoadQuery;
import be.kdg.programming6.cargo.port.out.CargoLoadPort;
import be.kdg.programming6.common.FlightId;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
class DefaultFlightLoadQuery implements FlightLoadQuery {

    private final CargoLoadPort cargoLoadPort;

    DefaultFlightLoadQuery(CargoLoadPort cargoLoadPort) {
        this.cargoLoadPort = cargoLoadPort;
    }

    @Override
    @Transactional(readOnly = true)
    public FlightLoad getLoad(FlightId flightId) {
        return cargoLoadPort.findByFlightId(flightId)
                .orElseThrow(() -> new FlightLoadNotFoundException(flightId));
    }
}
