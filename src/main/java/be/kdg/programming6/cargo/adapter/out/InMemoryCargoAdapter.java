package be.kdg.programming6.cargo.adapter.out;

import be.kdg.programming6.cargo.domain.FlightLoad;
import be.kdg.programming6.cargo.port.out.CargoLoadPort;
import be.kdg.programming6.cargo.port.out.CargoUpdatePort;
import be.kdg.programming6.common.FlightId;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;


@Component
@Order(1)
class InMemoryCargoAdapter implements CargoLoadPort, CargoUpdatePort {

    // preserves insertion order for predictable iteration during tests
    private final Map<FlightId, FlightLoad> store = new LinkedHashMap<>();

    @Override
    public Optional<FlightLoad> findByFlightId(FlightId flightId) {
        return Optional.ofNullable(store.get(flightId));
    }

    @Override
    public void update(FlightLoad flightLoad) {
        store.put(flightLoad.flightId(), flightLoad);
    }
}
