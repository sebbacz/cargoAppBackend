package be.kdg.programming6.cargo.adapter.in.listeners;

import be.kdg.programming6.cargo.adapter.config.CargoRabbitTopology;
import be.kdg.programming6.cargo.domain.UldCode;
import be.kdg.programming6.cargo.domain.Weight;
import be.kdg.programming6.cargo.domain.WeightUnit;
import be.kdg.programming6.cargo.port.in.ProcessUldMessageUseCase;
import be.kdg.programming6.cargo.port.in.UldRecord;
import be.kdg.programming6.common.AirportCode;
import be.kdg.programming6.common.IataDateResolver;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;

@Component
class UldRabbitListenerAdapter {

    private final ProcessUldMessageUseCase processUldMessageUseCase;
    private final IataDateResolver iataDateResolver = new IataDateResolver();

    UldRabbitListenerAdapter(ProcessUldMessageUseCase processUldMessageUseCase) {
        this.processUldMessageUseCase = processUldMessageUseCase;
    }

    @RabbitListener(queues = CargoRabbitTopology.QUEUE, messageConverter = "cargoMessageConverter")
    void handleUldMessage(UldMessage message) {
        processUldMessageUseCase.process(new UldRecord(
                message.flightNumber(),
                // only  gives the day of the month, read the same way as in a telegram
                iataDateResolver.resolveDate(message.dayOfMonth(), OffsetDateTime.now(ZoneOffset.UTC)),
                new AirportCode(message.departureAirport()),
                new UldCode(message.uldCode()),
                new Weight(BigDecimal.valueOf(message.weightKg()), WeightUnit.KG),
                new AirportCode(message.destination())));
    }
}
