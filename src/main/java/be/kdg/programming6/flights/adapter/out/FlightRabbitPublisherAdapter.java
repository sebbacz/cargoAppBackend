package be.kdg.programming6.flights.adapter.out;

import be.kdg.programming6.common.events.FlightCreatedEvent;
import be.kdg.programming6.flights.adapter.config.FlightsRabbitTopology;
import be.kdg.programming6.flights.domain.IataTelegram;
import be.kdg.programming6.flights.domain.events.ActualArrivalRecordedEvent;
import be.kdg.programming6.flights.domain.events.ActualDepartureRecordedEvent;
import be.kdg.programming6.flights.domain.events.ETAChangedEvent;
import be.kdg.programming6.flights.domain.events.ETDChangedEvent;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.modulith.events.ApplicationModuleListener;
import org.springframework.stereotype.Component;

@Component
class FlightRabbitPublisherAdapter {

    private final RabbitTemplate rabbitTemplate;

    FlightRabbitPublisherAdapter(RabbitTemplate flightsRabbitTemplate) {
        this.rabbitTemplate = flightsRabbitTemplate;
    }

    @ApplicationModuleListener
    void publish(FlightCreatedEvent event) {
        rabbitTemplate.convertAndSend(FlightsRabbitTopology.EXCHANGE, FlightsRabbitTopology.FLM, FlmMessage.from(event));
    }

    @ApplicationModuleListener
    void publish(ETDChangedEvent event) {
        rabbitTemplate.convertAndSend(FlightsRabbitTopology.EXCHANGE, FlightsRabbitTopology.MVT_ED, MvtMessage.from(event, event.flightId(),
                IataTelegram.estimatedDeparture(event.flightId(), event.aircraftRegistration(), event.newETD())));
    }

    @ApplicationModuleListener
    void publish(ETAChangedEvent event) {
        rabbitTemplate.convertAndSend(FlightsRabbitTopology.EXCHANGE, FlightsRabbitTopology.MVT_EA, MvtMessage.from(event, event.flightId(),
                IataTelegram.estimatedArrival(event.flightId(), event.aircraftRegistration(), event.arrivalAirport(), event.newETA())));
    }

    @ApplicationModuleListener
    void publish(ActualDepartureRecordedEvent event) {
        rabbitTemplate.convertAndSend(FlightsRabbitTopology.EXCHANGE, FlightsRabbitTopology.MVT_AD, MvtMessage.from(event, event.flightId(),
                IataTelegram.actualDeparture(event.flightId(), event.aircraftRegistration(), event.atd())));
    }

    @ApplicationModuleListener
    void publish(ActualArrivalRecordedEvent event) {
        rabbitTemplate.convertAndSend(FlightsRabbitTopology.EXCHANGE, FlightsRabbitTopology.MVT_AA, MvtMessage.from(event, event.flightId(),
                IataTelegram.actualArrival(event.flightId(), event.aircraftRegistration(), event.arrivalAirport(), event.ata())));
    }
}
