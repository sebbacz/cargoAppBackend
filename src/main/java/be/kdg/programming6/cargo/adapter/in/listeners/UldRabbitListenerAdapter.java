package be.kdg.programming6.cargo.adapter.in.listeners;

import be.kdg.programming6.cargo.adapter.config.CargoRabbitTopology;
import be.kdg.programming6.cargo.domain.UldCode;
import be.kdg.programming6.cargo.domain.Weight;
import be.kdg.programming6.cargo.domain.WeightUnit;
import be.kdg.programming6.cargo.port.in.ProcessUldMessageUseCase;
import be.kdg.programming6.cargo.port.in.UldRecord;
import be.kdg.programming6.common.AirportCode;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;

@Component
class UldRabbitListenerAdapter {

    private static final Logger logger = LoggerFactory.getLogger(UldRabbitListenerAdapter.class);

    private final ProcessUldMessageUseCase processUldMessageUseCase;

    UldRabbitListenerAdapter(ProcessUldMessageUseCase processUldMessageUseCase) {
        this.processUldMessageUseCase = processUldMessageUseCase;
    }

    @RabbitListener(queues = CargoRabbitTopology.QUEUE)
    void onMessage(UldMessage message) {
        logger.info("recived uld  {} for flight {}", message.uldCode(), message.flightNumber());
        try {
            UldRecord record = new UldRecord(
                    message.flightNumber(),
                    LocalDate.parse(message.scheduledDepartureDate()),
                    new AirportCode(message.departureAirport()),
                    new UldCode(message.uldCode()),
                    new Weight(BigDecimal.valueOf(message.weightKg()), WeightUnit.KG),
                    new AirportCode(message.destination())
            );
            processUldMessageUseCase.process(record);
        } catch (DateTimeParseException | IllegalArgumentException e) {
            logger.error(" ULD message for {} on flight {}, routing to DLQ: {}",
                    message.uldCode(), message.flightNumber(), e.getMessage());
            throw new RuntimeException("wrong format ULD message: " + e.getMessage(), e);
        } catch (Exception e) {
            logger.warn("Failed to process ULD {} for flight {}, will retry: {}",
                    message.uldCode(), message.flightNumber(), e.getMessage());
            throw e;
        }
    }
}
