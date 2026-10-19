package be.kdg.programming6.cargo.port.in;

// prepares an empty load for a newly announced flight so ulds can be booked on it
public interface CreateFlightLoadUseCase {
    void create(CreateFlightLoadCommand command);
}
