package be.kdg.programming6.flights.adapter.in.rest;

public record ActualTimeRequest(String time) {

    public ActualTimeRequest {
        if (time == null || time.isBlank()) throw new IllegalArgumentException("time must not be blank");
    }
}
