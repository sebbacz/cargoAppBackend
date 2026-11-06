package be.kdg.programming6.flights.port.out;

import java.util.UUID;

// remembers which events the read model
public interface ProjectedEventPort {
    boolean isProjected(UUID eventId);
    void markProjected(UUID eventId);
    void forgetAllProjectedEvents();
}
