package be.kdg.programming6.flights.core;

import be.kdg.programming6.flights.port.in.CreateFlightCommand;
import be.kdg.programming6.flights.port.in.CreateFlightUseCase;
import be.kdg.programming6.flights.port.in.ProcessScheduleMessageUseCase;
import be.kdg.programming6.flights.port.in.ScheduleRecord;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;

// expands an SSM into one flight per matching weekday in the period
// each new flight triggers an FLM to partners
@Service
class DefaultProcessScheduleMessageUseCase implements ProcessScheduleMessageUseCase {

    private final CreateFlightUseCase createFlightUseCase;

    DefaultProcessScheduleMessageUseCase(CreateFlightUseCase createFlightUseCase) {
        this.createFlightUseCase = createFlightUseCase;
    }

    @Override
    public void process(List<ScheduleRecord> records) {
        for (ScheduleRecord record : records) {
            for (LocalDate date : record.scheduledDatesInPeriod()) {
                // arrival time at or before departure time means the aircraft lands the next calendar day
                LocalDate arrivalDate = record.isOvernightFlight() ? date.plusDays(1) : date;
                OffsetDateTime std = OffsetDateTime.of(date, record.scheduledDepartureTime(), ZoneOffset.UTC);
                OffsetDateTime sta = OffsetDateTime.of(arrivalDate, record.scheduledArrivalTime(), ZoneOffset.UTC);
                createFlightUseCase.createIfAbsent(new CreateFlightCommand(
                        record.toFlightIdFor(date),
                        std,
                        sta,
                        record.arrivalAirport(),
                        record.aircraftRegistration()
                ));
            }
        }
    }
}
