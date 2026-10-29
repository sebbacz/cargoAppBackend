package be.kdg.programming6.flights.core;

import be.kdg.programming6.common.FlightId;
import be.kdg.programming6.common.events.DomainEvent;
import be.kdg.programming6.flights.domain.EntryWindow;
import be.kdg.programming6.flights.domain.Flight;
import be.kdg.programming6.flights.domain.exception.FlightNotFoundException;
import be.kdg.programming6.flights.port.in.FlightQuery;
import be.kdg.programming6.flights.port.out.FlightLoadPort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;


@Service
class DefaultFlightQuery implements FlightQuery {

    private final FlightLoadPort flightLoadPort;

    DefaultFlightQuery(FlightLoadPort flightLoadPort) {
        this.flightLoadPort = flightLoadPort;
    }

    // overview of all scheduled flights
    @Override
    @Transactional(readOnly = true)
    public List<Flight> listFlights() {
        return flightLoadPort.findAll();
    }

    // current state of one flight, unknown flights are an error
    @Override
    @Transactional(readOnly = true)
    public Flight getFlight(FlightId flightId) {
        return flightLoadPort.findById(flightId)
                .orElseThrow(() -> new FlightNotFoundException(flightId));
    }

    // what happened to a flight within the requested time window
    @Override
    @Transactional(readOnly = true)
    public List<DomainEvent> getHistory(FlightId flightId, EntryWindow window) {
        return getFlight(flightId).getEventStore().stream()
                .filter(event -> window.contains(event.eventPit()))
                .toList();
    }
}
