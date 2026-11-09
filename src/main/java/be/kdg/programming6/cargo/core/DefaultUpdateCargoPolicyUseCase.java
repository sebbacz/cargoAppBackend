package be.kdg.programming6.cargo.core;

import be.kdg.programming6.cargo.domain.CargoPolicy;
import be.kdg.programming6.cargo.port.in.UpdateCargoPolicyCommand;
import be.kdg.programming6.cargo.port.in.UpdateCargoPolicyUseCase;
import be.kdg.programming6.cargo.port.out.CargoPolicyLoadPort;
import be.kdg.programming6.cargo.port.out.CargoPolicyUpdatePort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;


@Service
class DefaultUpdateCargoPolicyUseCase implements UpdateCargoPolicyUseCase {

    private final CargoPolicyLoadPort cargoPolicyLoadPort;
    private final CargoPolicyUpdatePort cargoPolicyUpdatePort;

    DefaultUpdateCargoPolicyUseCase(CargoPolicyLoadPort cargoPolicyLoadPort,
                                     CargoPolicyUpdatePort cargoPolicyUpdatePort) {
        this.cargoPolicyLoadPort = cargoPolicyLoadPort;
        this.cargoPolicyUpdatePort = cargoPolicyUpdatePort;
    }

    // adjusts the active cargo thresholds
    // keep their current values and the change takes effect on the next load
    @Override
    @Transactional
    public void updateCargoPolicy(UpdateCargoPolicyCommand command) {

        //   admin leaves out stay as they are
        CargoPolicy current = cargoPolicyLoadPort.getCargoPolicy();
        CargoPolicy updated = new CargoPolicy(
                // how much heavier one side of the aircraft may be than the other
                command.maxLateralWeightDifferencePercent() != null
                        ? command.maxLateralWeightDifferencePercent()
                        : current.maxLateralWeightDifferencePercent(),
                // whether the offloading order blocks the load or only warns
                command.offloadingConstraint() != null
                        ? command.offloadingConstraint()
                        : current.offloadingCheckKind()
        );

        cargoPolicyUpdatePort.save(updated);
    }
}
