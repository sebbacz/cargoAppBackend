package be.kdg.programming6.flights.adapter.out;

import be.kdg.programming6.flights.domain.FlightState;
import jakarta.persistence.*;
import org.hibernate.annotations.UuidGenerator;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "flight", schema = "kdg_flights")
class FlightJpaEntity {

    @Id
    @UuidGenerator
    private UUID id;

    @Column(nullable = false)
    private String flightNumber;

    @Column(nullable = false)
    private LocalDate scheduledDepartureDate;

    @Column(nullable = false)
    private String departureAirport;

    @Column(nullable = false)
    private OffsetDateTime std;

    @Column(nullable = false)
    private OffsetDateTime sta;

    @Column(nullable = false)
    private String arrivalAirport;

    @Column(nullable = false)
    private String aircraftRegistration;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private FlightState state;

    private OffsetDateTime atd;
    private OffsetDateTime ata;

    @Column(nullable = false)
    private boolean loadFinalised;

    @OneToMany(mappedBy = "flight", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    private List<DelayJpaEntity> delays = new ArrayList<>();

    protected FlightJpaEntity() {}

    UUID getId() { return id; }
    String getFlightNumber() { return flightNumber; }
    LocalDate getScheduledDepartureDate() { return scheduledDepartureDate; }
    String getDepartureAirport() { return departureAirport; }
    OffsetDateTime getStd() { return std; }
    OffsetDateTime getSta() { return sta; }
    String getArrivalAirport() { return arrivalAirport; }
    String getAircraftRegistration() { return aircraftRegistration; }
    FlightState getState() { return state; }
    OffsetDateTime getAtd() { return atd; }
    OffsetDateTime getAta() { return ata; }
    boolean isLoadFinalised() { return loadFinalised; }
    List<DelayJpaEntity> getDelays() { return delays; }

    void setFlightNumber(String flightNumber) { this.flightNumber = flightNumber; }
    void setScheduledDepartureDate(LocalDate scheduledDepartureDate) { this.scheduledDepartureDate = scheduledDepartureDate; }
    void setDepartureAirport(String departureAirport) { this.departureAirport = departureAirport; }
    void setStd(OffsetDateTime std) { this.std = std; }
    void setSta(OffsetDateTime sta) { this.sta = sta; }
    void setArrivalAirport(String arrivalAirport) { this.arrivalAirport = arrivalAirport; }
    void setAircraftRegistration(String aircraftRegistration) { this.aircraftRegistration = aircraftRegistration; }
    void setState(FlightState state) { this.state = state; }
    void setAtd(OffsetDateTime atd) { this.atd = atd; }
    void setAta(OffsetDateTime ata) { this.ata = ata; }
    void setLoadFinalised(boolean loadFinalised) { this.loadFinalised = loadFinalised; }
}
