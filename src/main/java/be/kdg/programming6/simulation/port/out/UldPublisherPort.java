package be.kdg.programming6.simulation.port.out;

import be.kdg.programming6.simulation.domain.UldRecord;

public interface UldPublisherPort {
    void publish(UldRecord record);
}
