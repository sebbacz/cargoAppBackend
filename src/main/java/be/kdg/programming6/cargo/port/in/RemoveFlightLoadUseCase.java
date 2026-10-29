package be.kdg.programming6.cargo.port.in;

// the flight is gone after its retention period, so its load goes too
public interface RemoveFlightLoadUseCase {
    void remove(RemoveFlightLoadCommand command);
}
