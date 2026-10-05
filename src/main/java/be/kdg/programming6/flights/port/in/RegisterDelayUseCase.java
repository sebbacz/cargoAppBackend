package be.kdg.programming6.flights.port.in;

import be.kdg.programming6.flights.domain.DelayId;

public interface RegisterDelayUseCase {
    DelayId register(RegisterDelayCommand command);
}
