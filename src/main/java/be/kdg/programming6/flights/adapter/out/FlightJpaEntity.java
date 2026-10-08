package be.kdg.programming6.flights.adapter.out;

import be.kdg.programming6.flights.domain.FlightState;
import jakarta.persistence.*;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "flight", schema = "kdg_flights")
class FlightJpaEntity {

    @Id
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

    //@OneToMany(mappedBy = "flight", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    private List<DelayJpaEntity> delays = new ArrayList<>();

    protected FlightJpaEntity() {}

    FlightJpaEntity(UUID id, String flightNumber, LocalDate scheduledDepartureDate, String departureAirport,
                    OffsetDateTime std, OffsetDateTime sta, String arrivalAirport,
                    String aircraftRegistration, FlightState state,
                    OffsetDateTime atd, OffsetDateTime ata, boolean loadFinalised) {
        this.id = id;
        this.flightNumber = flightNumber;
        this.scheduledDepartureDate = scheduledDepartureDate;
        this.departureAirport = departureAirport;
        this.std = std;
        this.sta = sta;
        this.arrivalAirport = arrivalAirport;
        this.aircraftRegistration = aircraftRegistration;
        this.state = state;
        this.atd = atd;
        this.ata = ata;
        this.loadFinalised = loadFinalised;
    }

    void setDelays(List<DelayJpaEntity> delays) {
        this.delays.clear();
        this.delays.addAll(delays);
    }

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
}
