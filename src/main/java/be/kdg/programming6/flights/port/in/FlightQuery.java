package be.kdg.programming6.flights.port.in;

import be.kdg.programming6.common.FlightId;
import be.kdg.programming6.common.events.DomainEvent;
import be.kdg.programming6.flights.domain.EntryWindow;
import be.kdg.programming6.flights.domain.Flight;

import java.util.List;

// everyone in operations may look at every flight
public interface FlightQuery {

    // throws FlightNotFoundException when no flight exists with that flight number, date and departure airport
    Flight getFlight(FlightId flightId);

    // replays the stored events of the flight and returns the ones in the window, oldest first
    List<DomainEvent> getHistory(FlightId flightId, EntryWindow window);
}
