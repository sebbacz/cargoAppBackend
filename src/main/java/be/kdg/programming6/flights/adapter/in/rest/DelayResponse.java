package be.kdg.programming6.flights.adapter.in.rest;

import be.kdg.programming6.flights.domain.Delay;

public record DelayResponse(String id, String type, String code, int minutes, String description) {

    public static DelayResponse from(Delay delay) {
        return new DelayResponse(
                delay.id().value().toString(),
                delay.type().name(),
                delay.code().value(),
                delay.minutes(),
                delay.description());
    }
}
