package be.kdg.programming6.flights.adapter.in.cli;

import be.kdg.programming6.flights.port.in.RebuildFlightOverviewsUseCase;
import org.springframework.shell.core.command.annotation.Command;
import org.springframework.stereotype.Component;


@Component
public class FlightShellCommands {

    private final RebuildFlightOverviewsUseCase rebuildFlightOverviewsUseCase;

    public FlightShellCommands(RebuildFlightOverviewsUseCase rebuildFlightOverviewsUseCase) {
        this.rebuildFlightOverviewsUseCase = rebuildFlightOverviewsUseCase;
    }

    @Command(name = "rebuild-flight-overview")
    public String rebuildFlightOverview() {
        rebuildFlightOverviewsUseCase.rebuildFlightOverviews();
        return "Flight overview rebuilt";
    }

    @Command(name = "exit", description = "Stop the application")
    public void exit() {
        System.exit(0);
    }
}
