package be.kdg.programming6.simulation.port.out;

import be.kdg.programming6.simulation.domain.SsmRecord;

public interface SsmPublisherPort {
    void publish(SsmRecord record);
}
