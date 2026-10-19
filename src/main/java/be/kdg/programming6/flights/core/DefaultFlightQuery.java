package be.kdg.programming6.flights.core;

import be.kdg.programming6.common.FlightId;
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

    @Override
    @Transactional(readOnly = true)
    public List<Flight> listFlights() {
        return flightLoadPort.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public Flight getFlight(FlightId flightId) {
        return flightLoadPort.findById(flightId)
                .orElseThrow(() -> new FlightNotFoundException(flightId));
    }
}
