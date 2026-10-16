package be.kdg.programming6.cargo.adapter.in.rest;

import java.math.BigDecimal;

public record CargoPolicyPatchRequest(BigDecimal maxLateralWeightDifferencePercent, String offloadingConstraint) {}
