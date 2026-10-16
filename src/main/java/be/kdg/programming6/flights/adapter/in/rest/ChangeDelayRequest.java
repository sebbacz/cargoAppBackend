package be.kdg.programming6.flights.adapter.in.rest;

public record ChangeDelayRequest(String code, int minutes, String description) {

    public ChangeDelayRequest {
        if (code == null || code.isBlank()) throw new IllegalArgumentException("code must not be blank");
        if (description == null) throw new IllegalArgumentException("description must not be null");
    }
}
