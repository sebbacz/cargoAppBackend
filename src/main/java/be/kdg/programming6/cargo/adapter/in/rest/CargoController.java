package be.kdg.programming6.cargo.adapter.in.rest;

import be.kdg.programming6.cargo.domain.Position;
import be.kdg.programming6.cargo.domain.UldCode;
import be.kdg.programming6.cargo.port.in.*;
import be.kdg.programming6.cargo.port.out.CargoLoadPort;
import be.kdg.programming6.common.AirportCode;
import be.kdg.programming6.common.FlightId;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

@RestController
@RequestMapping("/api/flights/{flightNumber}/{date}/{departureAirport}/load")
public class CargoController {


    private final CargoLoadPort cargoLoadPort;
    private final AssignPositionUseCase assignPositionUseCase;
    private final CheckLoadUseCase checkLoadUseCase;
    private final DeclareLoadFinalUseCase declareLoadFinalUseCase;


    public CargoController(
            CargoLoadPort cargoLoadPort,
            AssignPositionUseCase assignPositionUseCase,
            CheckLoadUseCase checkLoadUseCase,
            DeclareLoadFinalUseCase declareLoadFinalUseCase) {
        this.cargoLoadPort = cargoLoadPort;
        this.assignPositionUseCase = assignPositionUseCase;
        this.checkLoadUseCase = checkLoadUseCase;
        this.declareLoadFinalUseCase = declareLoadFinalUseCase;
    }

    // returns the current flight load: all ULD bookings and their fllor positions
    @GetMapping
    public ResponseEntity<FlightLoadResponse> getLoad(
            @PathVariable String flightNumber,
            @PathVariable LocalDate date,
            @PathVariable String departureAirport) {
        return cargoLoadPort.findByFlightId(flightId(flightNumber, date, departureAirport))
                .map(FlightLoadResponse::from)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // places a ULD at a named floor  position
    // replaces any previously assigned position.
    @PutMapping("/positions")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void assignPosition(
            @PathVariable String flightNumber,
            @PathVariable LocalDate date,
            @PathVariable String departureAirport,
            @RequestBody AssignPositionRequest request) {
        assignPositionUseCase.assign(new AssignPositionCommand(
                flightId(flightNumber, date, departureAirport),
                new UldCode(request.uldCode()),
                new Position(request.position())));
    }

    // runs all load checks (lateral balance, all cargo loaded, offloading)
    @GetMapping("/check")
    public CheckReportResponse checkLoad(
            @PathVariable String flightNumber,
            @PathVariable LocalDate date,
            @PathVariable String departureAirport) {
        return CheckReportResponse.from(
                checkLoadUseCase.check(flightId(flightNumber, date, departureAirport)));
    }

    // finalises the load after passing all hard checks;
    // ppublishes a CPM message to the ground handler.
    @PostMapping("/final")
    public CheckReportResponse declareFinal(
            @PathVariable String flightNumber,
            @PathVariable LocalDate date,
            @PathVariable String departureAirport,
            @RequestBody DeclareFinalRequest request) {
        return CheckReportResponse.from(
                declareLoadFinalUseCase.declareFinal(new DeclareLoadFinalCommand(
                        flightId(flightNumber, date, departureAirport),
                        request.softWarningsConfirmed())));
    }

    private FlightId flightId(String flightNumber, LocalDate date, String airport) {
        return new FlightId(flightNumber, date, new AirportCode(airport));
    }
}
