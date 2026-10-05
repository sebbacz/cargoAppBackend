package be.kdg.programming6.flights.adapter.out;

import be.kdg.programming6.flights.domain.DelayType;
import jakarta.persistence.*;
import org.hibernate.annotations.UuidGenerator;

import java.util.UUID;

@Entity
@Table(name = "delay", schema = "kdg_flights")
class DelayJpaEntity {

    @Id
    @UuidGenerator
    private UUID id;

    @Column(nullable = false)
    private UUID delayId;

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

    UUID getDelayId() { return delayId; }
    FlightJpaEntity getFlight() { return flight; }
    String getCode() { return code; }
    int getMinutes() { return minutes; }
    String getDescription() { return description; }
    DelayType getType() { return type; }

    void setDelayId(UUID delayId) { this.delayId = delayId; }
    void setFlight(FlightJpaEntity flight) { this.flight = flight; }
    void setCode(String code) { this.code = code; }
    void setMinutes(int minutes) { this.minutes = minutes; }
    void setDescription(String description) { this.description = description; }
    void setType(DelayType type) { this.type = type; }
}
