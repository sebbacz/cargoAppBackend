package be.kdg.programming6.flights.adapter.out;

import be.kdg.programming6.common.events.FlightCreatedEvent;
import be.kdg.programming6.flights.adapter.config.FlightsRabbitTopology;
import be.kdg.programming6.flights.domain.IataTelegram;
import be.kdg.programming6.flights.domain.events.ActualArrivalRecordedEvent;
import be.kdg.programming6.flights.domain.events.ActualDepartureRecordedEvent;
import be.kdg.programming6.flights.domain.events.ETAChangedEvent;
import be.kdg.programming6.flights.domain.events.ETDChangedEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.core.MessageProperties;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.modulith.events.ApplicationModuleListener;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.time.OffsetDateTime;
import java.util.UUID;

@Component
class FlightRabbitPublisherAdapter {

    private static final Logger logger = LoggerFactory.getLogger(FlightRabbitPublisherAdapter.class);

    private final RabbitTemplate rabbitTemplate;

    FlightRabbitPublisherAdapter(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    // sends one FLM to partners the moment a new flight is announced, so they learn about it immediately
    @ApplicationModuleListener
    void onFlightCreated(FlightCreatedEvent event) {
        FlmMessage payload = new FlmMessage(
                UUID.randomUUID(),
                OffsetDateTime.now(),
                "1.0",
                event.flightId().flightNumber(),
                event.flightId().scheduledDepartureDate(),
                event.std(),
                event.sta(),
                event.flightId().departureAirport().code(),
                event.arrivalAirport().code()
        );
        rabbitTemplate.convertAndSend(FlightsRabbitTopology.EXCHANGE, FlightsRabbitTopology.FLM, payload);
        logger.info("Published FLM for flight {}/{}", event.flightId().flightNumber(),
                event.flightId().scheduledDepartureDate());
    }

    // publishes MVT-ED so partners know the new estimated departure
    // ETD change also triggers MVT-EA because arrival shifts too
    @ApplicationModuleListener
    void onETDChanged(ETDChangedEvent event) {
        sendMvt(FlightsRabbitTopology.MVT_ED,
                IataTelegram.estimatedDeparture(event.flightId(), event.aircraftRegistration(), event.newETD()));
        logger.info("Published MVT-ED for flight {}", event.flightId().flightNumber());
    }

    // publishes MVT-EA when only the arrival estimate changes,
    @ApplicationModuleListener
    void onETAChanged(ETAChangedEvent event) {
        sendMvt(FlightsRabbitTopology.MVT_EA,
                IataTelegram.estimatedArrival(event.flightId(), event.aircraftRegistration(),
                        event.arrivalAirport(), event.newETA()));
        logger.info("Published MVT-EA for flight {}", event.flightId().flightNumber());
    }

    // publishes MVT-AD the moment the aircraft leaves the gate, confirming the actual departure time to partners
    @ApplicationModuleListener
    void onActualDeparture(ActualDepartureRecordedEvent event) {
        sendMvt(FlightsRabbitTopology.MVT_AD,
                IataTelegram.actualDeparture(event.flightId(), event.aircraftRegistration(), event.atd()));
        logger.info("Published MVT-AD for flight {}", event.flightId().flightNumber());
    }

    // publishes MVT-AA once the aircraft has landed, giving partners the confirmed arrival time
    @ApplicationModuleListener
    void onActualArrival(ActualArrivalRecordedEvent event) {
        sendMvt(FlightsRabbitTopology.MVT_AA,
                IataTelegram.actualArrival(event.flightId(), event.aircraftRegistration(),
                        event.arrivalAirport(), event.ata()));
        logger.info("Published MVT-AA for flight {}", event.flightId().flightNumber());
    }

    // wraps the IATA telegram text in a plain-text AMQP message and routes it to the correct exchange key
    private void sendMvt(String routingKey, String telegram) {
        MessageProperties props = new MessageProperties();
        props.setContentType(MessageProperties.CONTENT_TYPE_TEXT_PLAIN);
        rabbitTemplate.send(FlightsRabbitTopology.EXCHANGE, routingKey,
                new Message(telegram.getBytes(StandardCharsets.US_ASCII), props));
    }
}
