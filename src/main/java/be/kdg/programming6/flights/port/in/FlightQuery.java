package be.kdg.programming6.flights.port.in;

import be.kdg.programming6.common.FlightId;
import be.kdg.programming6.flights.domain.Flight;

import java.util.List;

// everyone in operations may look at every flight
public interface FlightQuery {
    List<Flight> listFlights();

    // throws FlightNotFoundException when no flight exists with that flight number, date and departure airport
    Flight getFlight(FlightId flightId);
}
