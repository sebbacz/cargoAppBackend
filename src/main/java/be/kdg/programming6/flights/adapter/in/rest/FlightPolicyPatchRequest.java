package be.kdg.programming6.flights.adapter.in.rest;

public record FlightPolicyPatchRequest(
        Long loadingWindowOpeningMinutes,
        Long loadingWindowClosingMinutes,
        Long actualTimeToleranceMinutes,
        Integer flightRetentionDays) {

}
