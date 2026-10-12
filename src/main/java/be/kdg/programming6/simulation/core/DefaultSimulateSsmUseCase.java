package be.kdg.programming6.simulation.core;

import be.kdg.programming6.simulation.domain.SsmRecord;
import be.kdg.programming6.simulation.port.in.SimulateSsmUseCase;
import be.kdg.programming6.simulation.port.out.SsmPublisherPort;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
class DefaultSimulateSsmUseCase implements SimulateSsmUseCase {

    private final SsmPublisherPort publisher;

    DefaultSimulateSsmUseCase(SsmPublisherPort publisher) {
        this.publisher = publisher;
    }

    @Override
    public void simulate(List<SsmRecord> records) {
        records.forEach(publisher::publish);
    }
}
