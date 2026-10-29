package be.kdg.programming6.flights.core;

import be.kdg.programming6.common.FlightId;
import be.kdg.programming6.flights.domain.FlightPolicy;
import be.kdg.programming6.flights.port.in.RemoveExpiredFlightsCommand;
import be.kdg.programming6.flights.port.in.RemoveExpiredFlightsUseCase;
import be.kdg.programming6.flights.port.out.FlightLoadPort;
import be.kdg.programming6.flights.port.out.FlightPolicyLoadPort;
import be.kdg.programming6.flights.port.out.FlightUpdatePort;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;



@Service
class DefaultRemoveExpiredFlightsUseCase implements RemoveExpiredFlightsUseCase {

    private static final Logger logger = LoggerFactory.getLogger(DefaultRemoveExpiredFlightsUseCase.class);

    private final FlightLoadPort flightLoadPort;
    private final FlightPolicyLoadPort flightPolicyLoadPort;
    private final List<FlightUpdatePort> flightUpdatePorts;

    DefaultRemoveExpiredFlightsUseCase(FlightLoadPort flightLoadPort, FlightPolicyLoadPort flightPolicyLoadPort,
                                       List<FlightUpdatePort> flightUpdatePorts) {
        this.flightLoadPort = flightLoadPort;
        this.flightPolicyLoadPort = flightPolicyLoadPort;
        this.flightUpdatePorts = List.copyOf(flightUpdatePorts);
    }

    @Override
    @Transactional
    public void removeExpiredFlights(RemoveExpiredFlightsCommand command) {
        FlightPolicy policy = flightPolicyLoadPort.get();
        LocalDate lastExpired = policy.lastExpiredDepartureDate(command.today());
        for (FlightId flightId : flightLoadPort.findIdsDepartingOnOrBefore(lastExpired)) {
            flightLoadPort.findById(flightId).ifPresent(flight -> {
                flight.remove();
                flightUpdatePorts.forEach(port -> port.update(flight));
                logger.info("Flight {} removed, its retention of {} days has passed",
                        flightId, policy.retention().toDays());
            });
        }
    }
}
