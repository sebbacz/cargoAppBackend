package be.kdg.programming6.cargo.adapter.out;

import jakarta.persistence.*;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "flight_load", schema = "afo_cargo")
class FlightLoadJpaEntity {

    @Id
    private UUID id;

    @Column(nullable = false)
    private String flightNumber;

    @Column(nullable = false)
    private LocalDate scheduledDepartureDate;

    @Column(nullable = false)
    private String departureAirport;

    @Column(nullable = false)
    private String flightDestination;

    @Column(nullable = false)
    private String aircraftType;

    @Column(nullable = false)
    private boolean finalised;

    @OneToMany(mappedBy = "flightLoad", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    private List<UldBookingJpaEntity> bookings = new ArrayList<>();

    protected FlightLoadJpaEntity() {}

    FlightLoadJpaEntity(UUID id, String flightNumber, LocalDate scheduledDepartureDate,
                        String departureAirport, String flightDestination,
                        String aircraftType, boolean finalised) {
        this.id = id;
        this.flightNumber = flightNumber;
        this.scheduledDepartureDate = scheduledDepartureDate;
        this.departureAirport = departureAirport;
        this.flightDestination = flightDestination;
        this.aircraftType = aircraftType;
        this.finalised = finalised;
    }

    void setBookings(List<UldBookingJpaEntity> bookings) {
        this.bookings.clear();
        this.bookings.addAll(bookings);
    }


    public UUID getId() {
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
    String getFlightDestination() {
        return flightDestination;
    }
    String getAircraftType() {
        return aircraftType;
    }
    boolean isFinalised() {
        return finalised;
    }
    List<UldBookingJpaEntity> getBookings() {
        return bookings;
    }
}
