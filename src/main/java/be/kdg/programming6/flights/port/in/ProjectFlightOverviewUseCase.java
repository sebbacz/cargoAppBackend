package be.kdg.programming6.flights.port.in;

public interface ProjectFlightOverviewUseCase {
    void projectScheduled(ProjectFlightScheduledCommand command);
    void projectChange(ProjectFlightChangeCommand command);
}
