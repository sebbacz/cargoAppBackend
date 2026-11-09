package be.kdg.programming6.simulation.adapter.in.rest;

import org.springframework.context.annotation.Profile;
import be.kdg.programming6.simulation.domain.SsmRecord;
import be.kdg.programming6.simulation.domain.UldRecord;
import be.kdg.programming6.simulation.port.in.SimulateSsmUseCase;
import be.kdg.programming6.simulation.port.in.SimulateUldUseCase;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.stream.Collectors;

// disabled in production
@Profile("!prod")
@RestController
@RequestMapping("/simulate")
class SimulationController {

    private final SimulateSsmUseCase simulateSsmUseCase;
    private final SimulateUldUseCase simulateUldUseCase;

    SimulationController(SimulateSsmUseCase simulateSsmUseCase, SimulateUldUseCase simulateUldUseCase) {
        this.simulateSsmUseCase = simulateSsmUseCase;
        this.simulateUldUseCase = simulateUldUseCase;
    }

    // accepts one or more schedule records and publishes each as an SSM message to rabbitmq
    @PostMapping("/ssm")
    @ResponseStatus(HttpStatus.ACCEPTED)
    void publishSsm(@RequestBody List<SsmRequest> requests) {
        List<SsmRecord> records = requests.stream()
                .map(r -> new SsmRecord(
                        r.flightNumber(),
                        r.departureAirport(),
                        r.arrivalAirport(),
                        LocalDate.parse(r.periodStart()),
                        LocalDate.parse(r.periodEnd()),
                        r.operatingDays().stream().map(DayOfWeek::valueOf).collect(Collectors.toSet()),
                        LocalTime.parse(r.scheduledDepartureTime()),
                        LocalTime.parse(r.scheduledArrivalTime()),
                        r.aircraftRegistration()
                ))
                .toList();
        simulateSsmUseCase.simulate(records);
    }

    // accepts one or more ULD booking records and publishes each as a ULD message to rabbitmq
    @PostMapping("/uld")
    @ResponseStatus(HttpStatus.ACCEPTED)
    void publishUld(@RequestBody List<UldRequest> requests) {
        List<UldRecord> records = requests.stream()
                .map(r -> new UldRecord(
                        r.flightNumber(),
                        LocalDate.parse(r.scheduledDepartureDate()),
                        r.departureAirport(),
                        r.uldCode(),
                        r.weightKg(),
                        r.destination()
                ))
                .toList();
        simulateUldUseCase.simulate(records);
    }
}
