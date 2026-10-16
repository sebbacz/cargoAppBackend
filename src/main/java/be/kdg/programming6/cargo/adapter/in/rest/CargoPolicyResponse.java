package be.kdg.programming6.cargo.adapter.in.rest;

import be.kdg.programming6.cargo.domain.CargoPolicy;

import java.math.BigDecimal;

public record CargoPolicyResponse(BigDecimal maxLateralWeightDifferencePercent, String offloadingCheckKind) {

    public static CargoPolicyResponse from(CargoPolicy policy) {
        return new CargoPolicyResponse(
                policy.maxLateralWeightDifferencePercent(),
                policy.offloadingCheckKind().name());
    }
}
