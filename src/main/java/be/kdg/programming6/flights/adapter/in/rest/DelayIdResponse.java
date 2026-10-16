package be.kdg.programming6.flights.adapter.in.rest;

import be.kdg.programming6.flights.domain.DelayId;

public record DelayIdResponse(String delayId) {

    public static DelayIdResponse from(DelayId delayId) {
        return new DelayIdResponse(delayId.value().toString());
    }
}
