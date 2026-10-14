package be.kdg.programming6.flights.adapter.in.listeners;

import be.kdg.programming6.common.AirportCode;
import be.kdg.programming6.flights.adapter.config.FlightsRabbitTopology;
import be.kdg.programming6.flights.port.in.ProcessScheduleMessageUseCase;
import be.kdg.programming6.flights.port.in.ScheduleRecord;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.AmqpRejectAndDontRequeueException;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Component
class SsmRabbitListenerAdapter {

    private static final Logger logger = LoggerFactory.getLogger(SsmRabbitListenerAdapter.class);

    private final ProcessScheduleMessageUseCase processScheduleMessageUseCase;

    SsmRabbitListenerAdapter(ProcessScheduleMessageUseCase processScheduleMessageUseCase) {
        this.processScheduleMessageUseCase = processScheduleMessageUseCase;
    }

    // receives a schedule message from the feed, creates one flight per matching weekday in the period
    @RabbitListener(queues = FlightsRabbitTopology.QUEUE)
    void onMessage(SsmMessage message) {
        logger.info("received SSM for flight {}", message.flightNumber());
        try {
            Set<DayOfWeek> operatingDays = message.operatingDays().stream()
                    .map(DayOfWeek::valueOf)
                    .collect(Collectors.toSet());
            ScheduleRecord record = new ScheduleRecord(
                    LocalDate.parse(message.periodStart()),
                    LocalDate.parse(message.periodEnd()),
                    operatingDays,
                    LocalTime.parse(message.scheduledDepartureTime()),
                    LocalTime.parse(message.scheduledArrivalTime()),
                    message.flightNumber(),
                    new AirportCode(message.departureAirport()),
                    new AirportCode(message.arrivalAirport()),
                    message.aircraftRegistration()
            );
            processScheduleMessageUseCase.process(List.of(record));
        } catch (DateTimeParseException | IllegalArgumentException e) {
            logger.error("wrong SSM for flight {} ", message.flightNumber());
            throw new AmqpRejectAndDontRequeueException("wrong SSM: " + e.getMessage(), e);
        } catch (Exception e) {
            logger.warn("failed to process SSM for flight {},  {}", message.flightNumber(), e.getMessage());
            throw e;
        }
    }
}
