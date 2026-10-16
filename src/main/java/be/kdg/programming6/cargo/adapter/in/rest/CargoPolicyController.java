package be.kdg.programming6.cargo.adapter.in.rest;

import be.kdg.programming6.cargo.domain.CheckKind;
import be.kdg.programming6.cargo.port.in.GetCargoPolicyUseCase;
import be.kdg.programming6.cargo.port.in.UpdateCargoPolicyCommand;
import be.kdg.programming6.cargo.port.in.UpdateCargoPolicyUseCase;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin/cargo-policy")
public class CargoPolicyController {

    private final GetCargoPolicyUseCase getCargoPolicyUseCase;
    private final UpdateCargoPolicyUseCase updateCargoPolicyUseCase;

    public CargoPolicyController(GetCargoPolicyUseCase getCargoPolicyUseCase,
                                  UpdateCargoPolicyUseCase updateCargoPolicyUseCase) {
        this.getCargoPolicyUseCase = getCargoPolicyUseCase;
        this.updateCargoPolicyUseCase = updateCargoPolicyUseCase;
    }

    // returns the active cargo policy
    @GetMapping
    public CargoPolicyResponse get() {
        return CargoPolicyResponse.from(getCargoPolicyUseCase.getCargoPolicy());
    }

    // partially updates cargo policy
    // skipped fields keep their current values.
    @PatchMapping
    public CargoPolicyResponse update(@RequestBody CargoPolicyPatchRequest request) {
        updateCargoPolicyUseCase.updateCargoPolicy(new UpdateCargoPolicyCommand(
                request.maxLateralWeightDifferencePercent(),
                request.offloadingConstraint() != null
                        ? CheckKind.valueOf(request.offloadingConstraint().toUpperCase()) : null));
        return CargoPolicyResponse.from(getCargoPolicyUseCase.getCargoPolicy());
    }
}
