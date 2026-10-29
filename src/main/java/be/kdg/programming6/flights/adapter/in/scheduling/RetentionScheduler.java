package be.kdg.programming6.flights.adapter.in.scheduling;

import be.kdg.programming6.flights.port.in.RemoveExpiredFlightsCommand;
import be.kdg.programming6.flights.port.in.RemoveExpiredFlightsUseCase;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.ZoneOffset;

@Component
class RetentionScheduler {

    private final RemoveExpiredFlightsUseCase removeExpiredFlightsUseCase;

    RetentionScheduler(RemoveExpiredFlightsUseCase removeExpiredFlightsUseCase) {
        this.removeExpiredFlightsUseCase = removeExpiredFlightsUseCase;
    }

    // aviation runs on utc, so the day starts at midnight utc
    @Scheduled(cron = "0 0 0 * * *", zone = "UTC")
    void everyNight() {
        removeExpiredFlightsUseCase.removeExpiredFlights(new RemoveExpiredFlightsCommand(LocalDate.now(ZoneOffset.UTC)));
    }
}
