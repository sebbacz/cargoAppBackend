package be.kdg.programming6.cargo.adapter.in.rest;

import be.kdg.programming6.cargo.domain.UldBooking;

import java.math.BigDecimal;

public record UldBookingResponse(String uldCode, BigDecimal weight, String unit, String destination, String position) {

    public static UldBookingResponse from(UldBooking booking) {
        return new UldBookingResponse(
                booking.getUldCode().code(),
                booking.getWeight().value(),
                booking.getWeight().unit().name(),
                booking.getDestination().code(),
                booking.hasPosition() ? booking.getPosition().code() : null);
    }
}
