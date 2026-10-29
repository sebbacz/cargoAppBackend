package be.kdg.programming6.flights.adapter.in.rest;

import be.kdg.programming6.flights.port.in.FlightPolicyQuery;
import be.kdg.programming6.flights.port.in.UpdateFlightPolicyCommand;
import be.kdg.programming6.flights.port.in.UpdateFlightPolicyUseCase;
import org.springframework.web.bind.annotation.*;

import java.time.Duration;

@RestController
@RequestMapping("/api/admin/flight-policy")
public class FlightPolicyController {

    private final FlightPolicyQuery flightPolicyQuery;
    private final UpdateFlightPolicyUseCase updateFlightPolicyUseCase;

    public FlightPolicyController(FlightPolicyQuery flightPolicyQuery,
                                   UpdateFlightPolicyUseCase updateFlightPolicyUseCase) {
        this.flightPolicyQuery = flightPolicyQuery;
        this.updateFlightPolicyUseCase = updateFlightPolicyUseCase;
    }

    // returns the active flight policy
    @GetMapping
    public FlightPolicyResponse get() {
        return FlightPolicyResponse.from(flightPolicyQuery.flightPolicy());
    }



    // updates flight policy
    // skipped  fields keep their current values
    @PatchMapping
    public FlightPolicyResponse update(@RequestBody FlightPolicyPatchRequest request) {
        updateFlightPolicyUseCase.updateFlightPolicy(new UpdateFlightPolicyCommand(
                request.loadingWindowOpeningMinutes() != null
                        ? Duration.ofMinutes(request.loadingWindowOpeningMinutes()) : null,
                request.loadingWindowClosingMinutes() != null
                        ? Duration.ofMinutes(request.loadingWindowClosingMinutes()) : null,
                request.actualTimeToleranceMinutes() != null
                        ? Duration.ofMinutes(request.actualTimeToleranceMinutes()) : null,
                request.retentionDays() != null
                        ? Duration.ofDays(request.retentionDays()) : null));
        return FlightPolicyResponse.from(flightPolicyQuery.flightPolicy());
    }
}
