package be.kdg.programming6.cargo.adapter.out;

import be.kdg.programming6.cargo.adapter.config.CargoRabbitTopology;
import be.kdg.programming6.common.events.LoadDeclaredFinalEvent;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.modulith.events.ApplicationModuleListener;
import org.springframework.stereotype.Component;

@Component
class CargoRabbitPublisherAdapter {

    private final RabbitTemplate rabbitTemplate;

    CargoRabbitPublisherAdapter(RabbitTemplate cargoRabbitTemplate) {
        this.rabbitTemplate = cargoRabbitTemplate;
    }

    @ApplicationModuleListener
    void publish(LoadDeclaredFinalEvent event) {
        rabbitTemplate.convertAndSend(CargoRabbitTopology.EXCHANGE, CargoRabbitTopology.CPM, CpmMessage.from(event));
    }
}
