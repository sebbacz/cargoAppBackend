package be.kdg.programming6.flights.adapter.in.rest;

import be.kdg.programming6.common.AirportCode;
import be.kdg.programming6.common.FlightId;
import be.kdg.programming6.flights.domain.DelayCode;
import be.kdg.programming6.flights.domain.DelayId;
import be.kdg.programming6.flights.domain.DelayType;
import be.kdg.programming6.flights.port.in.*;
import be.kdg.programming6.flights.port.out.FlightLoadPort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/flights")
public class FlightController {

    private final FlightLoadPort flightLoadPort;
    private final RegisterDelayUseCase registerDelayUseCase;
    private final ChangeDelayUseCase changeDelayUseCase;
    private final RemoveDelayUseCase removeDelayUseCase;
    private final RecordActualDepartureUseCase recordActualDepartureUseCase;
    private final RecordActualArrivalUseCase recordActualArrivalUseCase;



    public FlightController(
            FlightLoadPort flightLoadPort,
            RegisterDelayUseCase registerDelayUseCase,
            ChangeDelayUseCase changeDelayUseCase,
            RemoveDelayUseCase removeDelayUseCase,
            RecordActualDepartureUseCase recordActualDepartureUseCase,
            RecordActualArrivalUseCase recordActualArrivalUseCase) {
        this.flightLoadPort = flightLoadPort;
        this.registerDelayUseCase = registerDelayUseCase;
        this.changeDelayUseCase = changeDelayUseCase;
        this.removeDelayUseCase = removeDelayUseCase;
        this.recordActualDepartureUseCase = recordActualDepartureUseCase;
        this.recordActualArrivalUseCase = recordActualArrivalUseCase;
    }

    // returns all flights known to the system regardless of state
    @GetMapping
    public List<FlightResponse> listFlights() {
        return flightLoadPort.findAll().stream()
                .map(FlightResponse::from)
                .toList();
    }

    // looks up a single flight by its natural key (number + departure date + origin airport)
    @GetMapping("/{flightNumber}/{date}/{departureAirport}")
    public ResponseEntity<FlightResponse> getFlight(
            @PathVariable String flightNumber,
            @PathVariable LocalDate date,
            @PathVariable String departureAirport) {
        return flightLoadPort.findById(flightId(flightNumber, date, departureAirport))
                .map(FlightResponse::from)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // registers a new departure or arrival delay against a flight and returns the generated delay id
    @PostMapping("/{flightNumber}/{date}/{departureAirport}/delays")
    @ResponseStatus(HttpStatus.CREATED)
    public DelayIdResponse registerDelay(
            @PathVariable String flightNumber,
            @PathVariable LocalDate date,
            @PathVariable String departureAirport,
            @RequestBody RegisterDelayRequest request) {
        DelayId delayId = registerDelayUseCase.register(new RegisterDelayCommand(
                flightId(flightNumber, date, departureAirport),
                DelayType.valueOf(request.type().toUpperCase()),
                new DelayCode(request.code()),
                request.minutes(),
                request.description()));
        return DelayIdResponse.from(delayId);
    }

    // updates the IATA delay code, duration, and description
    @PatchMapping("/{flightNumber}/{date}/{departureAirport}/delays/{delayId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void changeDelay(
            @PathVariable String flightNumber,
            @PathVariable LocalDate date,
            @PathVariable String departureAirport,
            @PathVariable UUID delayId,
            @RequestBody ChangeDelayRequest request) {
        changeDelayUseCase.change(new ChangeDelayCommand(
                flightId(flightNumber, date, departureAirport),
                new DelayId(delayId),
                new DelayCode(request.code()),
                request.minutes(),
                request.description()));
    }

    // removes a delay that was registered in error
    // only allowed while the flight has not departed
    @DeleteMapping("/{flightNumber}/{date}/{departureAirport}/delays/{delayId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void removeDelay(
            @PathVariable String flightNumber,
            @PathVariable LocalDate date,
            @PathVariable String departureAirport,
            @PathVariable UUID delayId) {
        removeDelayUseCase.remove(new RemoveDelayCommand(
                flightId(flightNumber, date, departureAirport),
                new DelayId(delayId)));
    }

    // records the start flight time (ATD), transitions the flight to DEPARTED, and launch  an MVT-AD telegram
    @PostMapping("/{flightNumber}/{date}/{departureAirport}/actual-departure")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void recordActualDeparture(
            @PathVariable String flightNumber,
            @PathVariable LocalDate date,
            @PathVariable String departureAirport,
            @RequestBody ActualTimeRequest request) {
        recordActualDepartureUseCase.recordDeparture(new RecordActualDepartureCommand(
                flightId(flightNumber, date, departureAirport),
                OffsetDateTime.parse(request.time())));
    }


    // records the actual time  (ATA), transitions the flight to LANDED, and launch an MVT-AA telegram
    @PostMapping("/{flightNumber}/{date}/{departureAirport}/actual-arrival")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void recordActualArrival(
            @PathVariable String flightNumber,
            @PathVariable LocalDate date,
            @PathVariable String departureAirport,
            @RequestBody ActualTimeRequest request) {
        recordActualArrivalUseCase.recordArrival(new RecordActualArrivalCommand(
                flightId(flightNumber, date, departureAirport),
                OffsetDateTime.parse(request.time())));
    }


    private FlightId flightId(String flightNumber, LocalDate date, String airport) {
        return new FlightId(flightNumber, date, new AirportCode(airport));
    }
}
