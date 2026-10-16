package be.kdg.programming6.flights.adapter.in.rest;

public record RegisterDelayRequest(String type, String code, int minutes, String description) {

    public RegisterDelayRequest {
        if (type == null || type.isBlank()) throw new IllegalArgumentException("type must not be blank");
        if (code == null || code.isBlank()) throw new IllegalArgumentException("code must not be blank");
        if (description == null) throw new IllegalArgumentException("description must not be null");
    }
}
