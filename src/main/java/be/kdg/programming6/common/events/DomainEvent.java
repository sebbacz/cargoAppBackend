package be.kdg.programming6.common.events;

import java.time.LocalDateTime;
import java.util.UUID;

public interface DomainEvent {
    LocalDateTime eventPit();
    UUID eventUUID();
}
