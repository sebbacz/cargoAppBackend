package be.kdg.programming6.flights.adapter.in.listeners;

import be.kdg.programming6.common.AirportCode;
import be.kdg.programming6.flights.adapter.config.FlightsRabbitTopology;
import be.kdg.programming6.flights.port.in.ProcessScheduleMessageUseCase;
import be.kdg.programming6.flights.port.in.ScheduleRecord;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.stream.Collectors;

@Component
class SsmRabbitListenerAdapter {

    private final ProcessScheduleMessageUseCase processScheduleMessageUseCase;

    SsmRabbitListenerAdapter(ProcessScheduleMessageUseCase processScheduleMessageUseCase) {
        this.processScheduleMessageUseCase = processScheduleMessageUseCase;
    }

    // receives a schedule message, creates one flight per matching weekday in the period
    @RabbitListener(queues = FlightsRabbitTopology.QUEUE, messageConverter = "flightsMessageConverter")
    void handleSsmMessage(SsmMessage message) {
        processScheduleMessageUseCase.process(List.of(new ScheduleRecord(
                LocalDate.parse(message.periodStart()),
                LocalDate.parse(message.periodEnd()),
                message.operatingDays().stream().map(DayOfWeek::valueOf).collect(Collectors.toSet()),
                LocalTime.parse(message.scheduledDepartureTime()),
                LocalTime.parse(message.scheduledArrivalTime()),
                message.flightNumber(),
                new AirportCode(message.departureAirport()),
                new AirportCode(message.arrivalAirport()),
                message.aircraftRegistration())));
    }
}
