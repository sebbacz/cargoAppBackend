package be.kdg.programming6.flights.adapter.out;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.util.UUID;

@Entity
@Table(name = "projected_event", schema = "afo_flights")
class ProjectedEventJpaEntity {

    @Id
    private UUID eventId;

    protected ProjectedEventJpaEntity() {}

    ProjectedEventJpaEntity(UUID eventId) {
        this.eventId = eventId;
    }
}
