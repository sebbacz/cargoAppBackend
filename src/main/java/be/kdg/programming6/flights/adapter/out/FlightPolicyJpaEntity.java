package be.kdg.programming6.flights.adapter.out;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "flight_policy", schema = "afo_flights")
class FlightPolicyJpaEntity {

    @Id
    private int id;

    @Column(nullable = false)
    private long loadingWindowOpeningSeconds;

    @Column(nullable = false)
    private long loadingWindowClosingSeconds;

    @Column(nullable = false)
    private long actualTimeToleranceSeconds;

    @Column(nullable = false)
    private int flightRetentionDays;

    protected FlightPolicyJpaEntity() {}

    FlightPolicyJpaEntity(int id, long loadingWindowOpeningSeconds, long loadingWindowClosingSeconds,
                          long actualTimeToleranceSeconds, int flightRetentionDays) {
        this.id = id;
        this.loadingWindowOpeningSeconds = loadingWindowOpeningSeconds;
        this.loadingWindowClosingSeconds = loadingWindowClosingSeconds;
        this.actualTimeToleranceSeconds = actualTimeToleranceSeconds;
        this.flightRetentionDays = flightRetentionDays;
    }




    int getId() { return id; }
    long getLoadingWindowOpeningSeconds() { return loadingWindowOpeningSeconds; }
    long getLoadingWindowClosingSeconds() { return loadingWindowClosingSeconds; }
    long getActualTimeToleranceSeconds() { return actualTimeToleranceSeconds; }
    int getFlightRetentionDays() { return flightRetentionDays; }
}
