package be.kdg.programming6.simulation.core;

import be.kdg.programming6.simulation.domain.UldRecord;
import be.kdg.programming6.simulation.port.in.SimulateUldUseCase;
import be.kdg.programming6.simulation.port.out.UldPublisherPort;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
class DefaultSimulateUldUseCase implements SimulateUldUseCase {

    private final UldPublisherPort publisher;

    DefaultSimulateUldUseCase(UldPublisherPort publisher) {
        this.publisher = publisher;
    }

    @Override
    public void simulate(List<UldRecord> records) {
        records.forEach(publisher::publish);
    }
}
