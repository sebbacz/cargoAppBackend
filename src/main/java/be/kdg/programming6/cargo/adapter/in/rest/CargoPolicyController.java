package be.kdg.programming6.cargo.adapter.in.rest;

import be.kdg.programming6.cargo.domain.CheckKind;
import be.kdg.programming6.cargo.port.in.CargoPolicyQuery;
import be.kdg.programming6.cargo.port.in.UpdateCargoPolicyCommand;
import be.kdg.programming6.cargo.port.in.UpdateCargoPolicyUseCase;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin/cargo-policy")
public class CargoPolicyController {

    private final CargoPolicyQuery cargoPolicyQuery;
    private final UpdateCargoPolicyUseCase updateCargoPolicyUseCase;

    public CargoPolicyController(CargoPolicyQuery cargoPolicyQuery,
                                  UpdateCargoPolicyUseCase updateCargoPolicyUseCase) {
        this.cargoPolicyQuery = cargoPolicyQuery;
        this.updateCargoPolicyUseCase = updateCargoPolicyUseCase;
    }

    // returns the active cargo policy
    @GetMapping
    public CargoPolicyResponse get() {
        return CargoPolicyResponse.from(cargoPolicyQuery.cargoPolicy());
    }

    // partially updates cargo policy
    // skipped fields keep their current values.
    @PatchMapping
    public CargoPolicyResponse update(@RequestBody CargoPolicyPatchRequest request) {
        updateCargoPolicyUseCase.updateCargoPolicy(new UpdateCargoPolicyCommand(
                request.maxLateralWeightDifferencePercent(),
                request.offloadingConstraint() != null
                        ? CheckKind.valueOf(request.offloadingConstraint().toUpperCase()) : null));
        return CargoPolicyResponse.from(cargoPolicyQuery.cargoPolicy());
    }
}
