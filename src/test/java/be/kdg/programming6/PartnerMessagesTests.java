package be.kdg.programming6;

import be.kdg.programming6.cargo.domain.Position;
import be.kdg.programming6.cargo.domain.UldCode;
import be.kdg.programming6.cargo.port.in.AssignPositionCommand;
import be.kdg.programming6.cargo.port.in.AssignPositionUseCase;
import be.kdg.programming6.cargo.port.in.DeclareLoadFinalCommand;
import be.kdg.programming6.cargo.port.in.DeclareLoadFinalUseCase;
import be.kdg.programming6.cargo.port.in.FlightLoadQuery;
import be.kdg.programming6.common.AirportCode;
import be.kdg.programming6.common.FlightId;
import be.kdg.programming6.flights.domain.DelayCode;
import be.kdg.programming6.flights.domain.DelayType;
import be.kdg.programming6.flights.port.in.FlightQuery;
import be.kdg.programming6.flights.port.in.RecordActualArrivalCommand;
import be.kdg.programming6.flights.port.in.RecordActualArrivalUseCase;
import be.kdg.programming6.flights.port.in.RecordActualDepartureCommand;
import be.kdg.programming6.flights.port.in.RecordActualDepartureUseCase;
import be.kdg.programming6.flights.port.in.RegisterDelayCommand;
import be.kdg.programming6.flights.port.in.RegisterDelayUseCase;
import be.kdg.programming6.simulation.domain.SsmRecord;
import be.kdg.programming6.simulation.domain.UldRecord;
import be.kdg.programming6.simulation.port.in.SimulateSsmUseCase;
import be.kdg.programming6.simulation.port.in.SimulateUldUseCase;
import org.junit.jupiter.api.Test;
import org.springframework.amqp.core.AmqpAdmin;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;
import java.util.function.BooleanSupplier;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;


@SpringBootTest
class PartnerMessagesTests {

    private static final String PARTNER_EXCHANGE = "partner-exchange";

    @Autowired private ConnectionFactory connectionFactory;
    @Autowired private AmqpAdmin amqpAdmin;
    @Autowired private SimulateSsmUseCase simulateSsmUseCase;
    @Autowired private SimulateUldUseCase simulateUldUseCase;
    @Autowired private FlightQuery flightQuery;
    @Autowired private RegisterDelayUseCase registerDelayUseCase;
    @Autowired private FlightLoadQuery flightLoadQuery;
    @Autowired private AssignPositionUseCase assignPositionUseCase;
    @Autowired private DeclareLoadFinalUseCase declareLoadFinalUseCase;
    @Autowired private RecordActualDepartureUseCase recordActualDepartureUseCase;
    @Autowired private RecordActualArrivalUseCase recordActualArrivalUseCase;

    @Test
    void oneFlightShouldSendEveryPartnerMessageInOrder() {

        Queue partnerCopy = new Queue("afo.test.partner-copy." + UUID.randomUUID(), true, false, false);
        amqpAdmin.declareQueue(partnerCopy);
        amqpAdmin.declareBinding(BindingBuilder.bind(partnerCopy).to(new TopicExchange(PARTNER_EXCHANGE)).with("#"));
        try {
            driveOneFlightAndExpectEveryPartnerMessage(partnerCopy.getName());
        } finally {
            amqpAdmin.deleteQueue(partnerCopy.getName());
        }
    }

    private void driveOneFlightAndExpectEveryPartnerMessage(String partnerCopy) {
        RabbitTemplate rabbitTemplate = new RabbitTemplate(connectionFactory);

        // departs in 2 hours: the loading window is open and the actual times stay within tolerance
        OffsetDateTime std = OffsetDateTime.now(ZoneOffset.UTC).plusHours(2).truncatedTo(ChronoUnit.MINUTES);
        String flightNumber = "HJ" + ThreadLocalRandom.current().nextInt(100, 1000);
        FlightId flightId = new FlightId(flightNumber, std.toLocalDate(), new AirportCode("BRU"));

        // FLM
        simulateSsmUseCase.simulate(List.of(new SsmRecord(flightNumber, "BRU", "ATH",
                std.toLocalDate(), std.toLocalDate(), Set.of(std.getDayOfWeek()),
                std.toLocalTime(), std.plusHours(3).toLocalTime(), "OO-SXB")));
        waitFor(() -> flightLoadQuery.getLoad(flightId) != null);

        // MVT-ED + MVT-EA
        registerDelayUseCase.register(new RegisterDelayCommand(
                flightId, DelayType.DEPARTURE, new DelayCode("93"), 15, "late inbound aircraft"));

        // CPM
        simulateUldUseCase.simulate(List.of(
                new UldRecord(flightNumber, std.toLocalDate(), "BRU", "AKE16689R7", 1200, "ATH"),
                new UldRecord(flightNumber, std.toLocalDate(), "BRU", "AKE22104AF", 1200, "ATH")));
        waitFor(() -> flightLoadQuery.getLoad(flightId).getBookings().size() == 2);
        assignPositionUseCase.assign(new AssignPositionCommand(flightId, new UldCode("AKE16689R7"), new Position("CL")));
        assignPositionUseCase.assign(new AssignPositionCommand(flightId, new UldCode("AKE22104AF"), new Position("CR")));
        assertTrue(declareLoadFinalUseCase.declareFinal(new DeclareLoadFinalCommand(flightId, true))
                .allHardChecksPassed());
        waitFor(() -> flightQuery.getFlight(flightId).isLoadFinalised());

        // MVT-AD + MVT-AA
        OffsetDateTime now = OffsetDateTime.now(ZoneOffset.UTC);
        recordActualDepartureUseCase.recordDeparture(new RecordActualDepartureCommand(flightId, now.minusMinutes(1)));
        recordActualArrivalUseCase.recordArrival(new RecordActualArrivalCommand(flightId, now));

        List<String> routingKeys = new ArrayList<>();
        while (routingKeys.size() < 6) {
            Message message = rabbitTemplate.receive(partnerCopy, Duration.ofSeconds(10).toMillis());
            assertNotNull(message, "partner messages so far: " + routingKeys);
            // other flights may be sending too, only ours count
            if (new String(message.getBody(), StandardCharsets.UTF_8).contains(flightNumber)) {
                routingKeys.add(message.getMessageProperties().getReceivedRoutingKey());
            }
        }
        // the publication registry delivers in commit order
        assertEquals(List.of("flm", "mvt.ed", "mvt.ea", "cpm", "mvt.ad", "mvt.aa"), routingKeys);
    }

    // the feeds and the cross-module events are handled asynchronously
    private static void waitFor(BooleanSupplier condition) {
        long until = System.currentTimeMillis() + 10_000;
        while (System.currentTimeMillis() < until) {
            try {
                if (condition.getAsBoolean()) return;
            } catch (RuntimeException notThereYet) {
                // the flight or its load does not exist yet
            }
            try {
                Thread.sleep(100);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                throw new IllegalStateException(e);
            }
        }
        throw new AssertionError("condition not met within 10 seconds");
    }
}
