package be.kdg.programming6.flights.adapter.out;

import be.kdg.programming6.flights.domain.DelayType;
import jakarta.persistence.*;

import java.util.UUID;

@Entity
@Table(name = "delay", schema = "afo_flights")
class DelayJpaEntity {

    @Id
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "flight_id", nullable = false)
    private FlightJpaEntity flight;

    @Column(nullable = false)
    private String code;

    @Column(nullable = false)
    private int minutes;

    @Column(nullable = false)
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private DelayType type;

    protected DelayJpaEntity() {}

    DelayJpaEntity(UUID id, FlightJpaEntity flight, String code, int minutes, String description, DelayType type) {
        this.id = id;
        this.flight = flight;
        this.code = code;
        this.minutes = minutes;
        this.description = description;
        this.type = type;
    }

    UUID getId() { return id; }
    FlightJpaEntity getFlight() { return flight; }
    String getCode() { return code; }
    int getMinutes() { return minutes; }
    String getDescription() { return description; }
    DelayType getType() { return type; }
}
