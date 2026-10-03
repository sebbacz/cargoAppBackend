package be.kdg.programming6.cargo.adapter.out;

import be.kdg.programming6.cargo.domain.CargoPolicy;
import be.kdg.programming6.cargo.port.out.CargoPolicyLoadPort;
import be.kdg.programming6.cargo.port.out.CargoPolicyUpdatePort;
import org.springframework.stereotype.Component;


@Component
class InMemoryCargoPolicyAdapter implements CargoPolicyLoadPort, CargoPolicyUpdatePort {

    private CargoPolicy policy = CargoPolicy.defaults();

    @Override
    public CargoPolicy getCargoPolicy() {
        return policy;
    }

    @Override
    public void save(CargoPolicy policy) {
        this.policy = policy;
    }
}
