package be.kdg.programming6.flights.adapter.in.rest;

import be.kdg.programming6.flights.domain.FlightPolicy;

public record FlightPolicyResponse(
        long loadingWindowOpeningMinutes,
        long loadingWindowClosingMinutes,
        long actualTimeToleranceMinutes,
        int flightRetentionDays) {

    public static FlightPolicyResponse from(FlightPolicy policy) {
        return new FlightPolicyResponse(
                policy.loadingWindowOpening().toMinutes(),
                policy.loadingWindowClosing().toMinutes(),
                policy.actualTimeTolerance().toMinutes(),
                policy.flightRetentionDays());
    }
}
