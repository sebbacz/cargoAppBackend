package be.kdg.programming6.cargo.adapter.in.listeners;

import be.kdg.programming6.cargo.adapter.config.CargoRabbitTopology;
import be.kdg.programming6.cargo.domain.UldCode;
import be.kdg.programming6.cargo.domain.Weight;
import be.kdg.programming6.cargo.domain.WeightUnit;
import be.kdg.programming6.cargo.port.in.ProcessUldMessageUseCase;
import be.kdg.programming6.cargo.port.in.UldRecord;
import be.kdg.programming6.common.AirportCode;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component
class UldRabbitListenerAdapter {

    private final ProcessUldMessageUseCase processUldMessageUseCase;

    UldRabbitListenerAdapter(ProcessUldMessageUseCase processUldMessageUseCase) {
        this.processUldMessageUseCase = processUldMessageUseCase;
    }

    @RabbitListener(queues = CargoRabbitTopology.QUEUE, messageConverter = "cargoMessageConverter")
    void handleUldMessage(UldMessage message) {
        processUldMessageUseCase.process(new UldRecord(
                message.flightNumber(),
                message.dayOfMonth(),
                new AirportCode(message.departureAirport()),
                new UldCode(message.uldCode()),
                new Weight(BigDecimal.valueOf(message.weightKg()), WeightUnit.KG),
                new AirportCode(message.destination())));
    }
}
