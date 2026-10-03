package be.kdg.programming6.cargo.port.in;

import be.kdg.programming6.cargo.domain.CheckReport;


public interface DeclareLoadFinalUseCase {
    CheckReport declareFinal(DeclareLoadFinalCommand command);
}
