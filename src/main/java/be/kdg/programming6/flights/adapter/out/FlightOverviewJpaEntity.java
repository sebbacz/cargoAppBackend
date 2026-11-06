package be.kdg.programming6.flights.adapter.out;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.UUID;

// one row per flight
@Entity
@Table(name = "flight_overview", schema = "afo_flights")
class FlightOverviewJpaEntity {

    @Id
    private UUID id;

    @Column(nullable = false)
    private String flightNumber;

    @Column(nullable = false)
    private LocalDate scheduledDepartureDate;

    @Column(nullable = false)
    private String departureAirport;

    @Column(nullable = false)
    private String arrivalAirport;

    @Column(nullable = false)
    private String aircraftRegistration;

    @Column(nullable = false)
    private String state;

    @Column(nullable = false)
    private OffsetDateTime std;

    @Column(nullable = false)
    private OffsetDateTime sta;

    @Column(nullable = false)
    private OffsetDateTime etd;

    @Column(nullable = false)
    private OffsetDateTime eta;

    private OffsetDateTime atd;

    private OffsetDateTime ata;

    @Column(nullable = false)
    private boolean loadFinalised;

    protected FlightOverviewJpaEntity() {}

    FlightOverviewJpaEntity(UUID id, String flightNumber, LocalDate scheduledDepartureDate, String departureAirport,
                            String arrivalAirport, String aircraftRegistration, String state,
                            OffsetDateTime std, OffsetDateTime sta, OffsetDateTime etd, OffsetDateTime eta,
                            OffsetDateTime atd, OffsetDateTime ata, boolean loadFinalised) {
        this.id = id;
        this.flightNumber = flightNumber;
        this.scheduledDepartureDate = scheduledDepartureDate;
        this.departureAirport = departureAirport;
        this.arrivalAirport = arrivalAirport;
        this.aircraftRegistration = aircraftRegistration;
        this.state = state;
        this.std = std;
        this.sta = sta;
        this.etd = etd;
        this.eta = eta;
        this.atd = atd;
        this.ata = ata;
        this.loadFinalised = loadFinalised;
    }

    UUID getId() {
        return id;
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
    String getArrivalAirport() {
        return arrivalAirport;
    }
    String getAircraftRegistration() {
        return aircraftRegistration;
    }
    String getState() {
        return state;
    }
    OffsetDateTime getStd() {
        return std;
    }
    OffsetDateTime getSta() {
        return sta;
    }
    OffsetDateTime getEtd() {
        return etd;
    }
    OffsetDateTime getEta() {
        return eta;
    }
    OffsetDateTime getAtd() {
        return atd;
    }
    OffsetDateTime getAta() {
        return ata;
    }
    boolean isLoadFinalised() {
        return loadFinalised;
    }
}
