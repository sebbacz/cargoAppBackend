package be.kdg.programming6.cargo.adapter.in.rest;

import be.kdg.programming6.cargo.domain.UldBooking;

import java.math.BigDecimal;

public record UldBookingResponse(String uldCode, BigDecimal weight, String unit, String destination, String position) {

    public static UldBookingResponse from(UldBooking booking) {
        return new UldBookingResponse(
                booking.uldCode().code(),
                booking.weight().value(),
                booking.weight().unit().name(),
                booking.destination().code(),
                booking.hasPosition() ? booking.position().code() : null);
    }
}
