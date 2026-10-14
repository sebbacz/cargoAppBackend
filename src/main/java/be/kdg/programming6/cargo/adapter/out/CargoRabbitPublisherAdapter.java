package be.kdg.programming6.cargo.adapter.out;

import be.kdg.programming6.cargo.adapter.config.CargoRabbitTopology;
import be.kdg.programming6.common.events.LoadDeclaredFinalEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.modulith.events.ApplicationModuleListener;
import org.springframework.stereotype.Component;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

@Component
class CargoRabbitPublisherAdapter {

    private static final Logger logger = LoggerFactory.getLogger(CargoRabbitPublisherAdapter.class);

    private final RabbitTemplate rabbitTemplate;

    CargoRabbitPublisherAdapter(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    @ApplicationModuleListener
    void onLoadDeclaredFinal(LoadDeclaredFinalEvent event) {
        List<CpmMessage.PlacedUld> placements = event.placedUlds().stream()
                .map(u -> new CpmMessage.PlacedUld(
                        u.uldCode(),
                        u.positionCode(),
                        u.weightKg().doubleValue(),
                        u.destination().code()
                ))
                .toList();

        CpmMessage msg = new CpmMessage(
                UUID.randomUUID(),
                OffsetDateTime.now(),
                "1.0",
                event.flightId().flightNumber(),
                event.flightId().scheduledDepartureDate(),
                event.flightId().departureAirport().code(),
                placements
        );
        rabbitTemplate.convertAndSend(CargoRabbitTopology.EXCHANGE, CargoRabbitTopology.CPM, msg);
        logger.info("Published CPM for flight {}/{}", event.flightId().flightNumber(),
                event.flightId().scheduledDepartureDate());
    }
}
