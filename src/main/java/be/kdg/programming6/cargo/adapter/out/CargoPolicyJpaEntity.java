package be.kdg.programming6.cargo.adapter.out;

import be.kdg.programming6.cargo.domain.CheckKind;
import jakarta.persistence.*;

import java.math.BigDecimal;

@Entity
@Table(name = "cargo_policy", schema = "afo_cargo")
class CargoPolicyJpaEntity {

    @Id
    private int id;

    @Column(nullable = false, precision = 5, scale = 2)
    private BigDecimal maxLateralWeightDifferencePercent;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private CheckKind offloadingCheckKind;

    protected CargoPolicyJpaEntity() {}

    CargoPolicyJpaEntity(int id, BigDecimal maxLateralWeightDifferencePercent, CheckKind offloadingCheckKind) {
        this.id = id;
        this.maxLateralWeightDifferencePercent = maxLateralWeightDifferencePercent;
        this.offloadingCheckKind = offloadingCheckKind;
    }



    public int getId() {
        return id;
    }

    public BigDecimal getMaxLateralWeightDifferencePercent() {
        return maxLateralWeightDifferencePercent;
    }

    public CheckKind getOffloadingCheckKind() {
        return offloadingCheckKind;
    }
}
