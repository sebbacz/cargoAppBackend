package be.kdg.programming6.cargo.adapter.out;

import jakarta.persistence.*;
import org.hibernate.annotations.UuidGenerator;

import java.math.BigDecimal;
import java.util.UUID;

@Entity
@Table(name = "uld_booking", schema = "afo_cargo")
class UldBookingJpaEntity {

    @Id
    @UuidGenerator
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "flight_load_id", nullable = false)
    private FlightLoadJpaEntity flightLoad;

    @Column(nullable = false)
    private String uldCode;

    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal weightValue;

    @Column(nullable = false)
    private String weightUnit;

    @Column(nullable = false)
    private String destination;

    private String position;

    protected UldBookingJpaEntity() {}

    UldBookingJpaEntity(FlightLoadJpaEntity flightLoad, String uldCode,
                        BigDecimal weightValue, String weightUnit,
                        String destination, String position) {
        this.flightLoad = flightLoad;
        this.uldCode = uldCode;
        this.weightValue = weightValue;
        this.weightUnit = weightUnit;
        this.destination = destination;
        this.position = position;
    }





    FlightLoadJpaEntity getFlightLoad() {
        return flightLoad;
    }
    String getUldCode() {
        return uldCode;
    }
    BigDecimal getWeightValue() {
        return weightValue;
    }
    String getWeightUnit() {
        return weightUnit;
    }
    String getDestination() {
        return destination;
    }
    String getPosition() {
        return position;
    }
}
