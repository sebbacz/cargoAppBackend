package be.kdg.programming6.cargo.port.out;

import be.kdg.programming6.cargo.domain.CargoPolicy;


public interface CargoPolicyUpdatePort {
    void save(CargoPolicy policy);
}
