package be.kdg.programming6.common.events;

import java.time.OffsetDateTime;
import java.util.UUID;

public interface DomainEvent {
    OffsetDateTime eventPit();
    UUID eventUUID();
}
