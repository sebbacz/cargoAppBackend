package be.kdg.programming6.simulation.port.in;

import be.kdg.programming6.simulation.domain.UldRecord;

import java.util.List;

public interface SimulateUldUseCase {
    void simulate(List<UldRecord> records);
}
