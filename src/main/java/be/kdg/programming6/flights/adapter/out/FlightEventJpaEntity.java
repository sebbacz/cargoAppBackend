package be.kdg.programming6.flights.adapter.out;

import jakarta.persistence.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.UUID;


// the jsonb holds the entire event
@Entity
@Table(name = "flight_event", schema = "afo_flights")
class FlightEventJpaEntity {

    @Id
    private UUID eventId;

    @Column(nullable = false)
    private String flightNumber;

    @Column(nullable = false)
    private LocalDate scheduledDepartureDate;

    @Column(nullable = false)
    private String departureAirport;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private FlightEventType type;


    @Column(nullable = false)
    private int version;

    @Column(nullable = false)
    private OffsetDateTime pointInTime;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(nullable = false, columnDefinition = "jsonb")
    private String payload;

    protected FlightEventJpaEntity() {}

    FlightEventJpaEntity(UUID eventId, String flightNumber, LocalDate scheduledDepartureDate, String departureAirport,
                         FlightEventType type, int version, OffsetDateTime pointInTime, String payload) {
        this.eventId = eventId;
        this.flightNumber = flightNumber;
        this.scheduledDepartureDate = scheduledDepartureDate;
        this.departureAirport = departureAirport;
        this.type = type;
        this.version = version;
        this.pointInTime = pointInTime;
        this.payload = payload;
    }

    UUID getEventId() {
        return eventId;
    }
    String getFlightNumber() {
        return flightNumber;
    }
    LocalDate getScheduledDepartureDate() {
        return scheduledDepartureDate;
    }
    String getDepartureAirport() {
        return departureAirport;
    }
    FlightEventType getType() {
        return type;
    }
    int getVersion() {
        return version;
    }
    OffsetDateTime getPointInTime() {
        return pointInTime;
    }
    String getPayload() {
        return payload;
    }
}
