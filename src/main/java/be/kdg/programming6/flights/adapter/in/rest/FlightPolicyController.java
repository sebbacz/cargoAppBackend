package be.kdg.programming6.flights.adapter.in.rest;

import be.kdg.programming6.flights.port.in.GetFlightPolicyUseCase;
import be.kdg.programming6.flights.port.in.UpdateFlightPolicyCommand;
import be.kdg.programming6.flights.port.in.UpdateFlightPolicyUseCase;
import org.springframework.web.bind.annotation.*;

import java.time.Duration;

@RestController
@RequestMapping("/api/admin/flight-policy")
public class FlightPolicyController {

    private final GetFlightPolicyUseCase getFlightPolicyUseCase;
    private final UpdateFlightPolicyUseCase updateFlightPolicyUseCase;

    public FlightPolicyController(GetFlightPolicyUseCase getFlightPolicyUseCase,
                                   UpdateFlightPolicyUseCase updateFlightPolicyUseCase) {
        this.getFlightPolicyUseCase = getFlightPolicyUseCase;
        this.updateFlightPolicyUseCase = updateFlightPolicyUseCase;
    }

    // returns the active flight policy
    @GetMapping
    public FlightPolicyResponse get() {
        return FlightPolicyResponse.from(getFlightPolicyUseCase.getFlightPolicy());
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
                request.flightRetentionDays()));
        return FlightPolicyResponse.from(getFlightPolicyUseCase.getFlightPolicy());
    }
}
