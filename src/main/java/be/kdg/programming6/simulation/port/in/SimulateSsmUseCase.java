package be.kdg.programming6.simulation.port.in;

import be.kdg.programming6.simulation.domain.SsmRecord;

import java.util.List;

public interface SimulateSsmUseCase {
    void simulate(List<SsmRecord> records);
}
