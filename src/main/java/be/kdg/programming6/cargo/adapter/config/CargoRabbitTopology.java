package be.kdg.programming6.cargo.adapter.config;

import be.kdg.programming6.common.events.DomainEvent;
import org.springframework.amqp.core.*;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.JacksonJsonMessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import tools.jackson.databind.json.JsonMapper;

@Configuration
public class CargoRabbitTopology {

    // partners -> shared partner exchange
    public static final String EXCHANGE = "partner-exchange";
    // routing key the partners read the final load message from
    public static final String CPM = "cpm";

    public static final String QUEUE   = "afo.cargo.uld";
    private static final String ULD_ROUTING_KEY  = "cargo.uld";

    // messages that keep failing are here instead of being lost
    private static final String DEAD_LETTER_EXCHANGE = "afo.cargo.uld.dlx";
    private static final String DEAD_LETTER_QUEUE = QUEUE + ".dlq";

    // the ULD feed arrives on this exchange
    private static final String SIMULATION_EXCHANGE = "afo";

    // the CPM leaves for the partners through this exchange
    @Bean
    TopicExchange cargoEventsExchange() {
        return new TopicExchange(EXCHANGE);
    }

    // durable so bookings survive a broker restart, failed ones go to the dead letter exchange
    @Bean
    Queue cargoUldQueue() {
        return QueueBuilder.durable(QUEUE).deadLetterExchange(DEAD_LETTER_EXCHANGE).build();
    }

    // fanout because every failed booking goes to the same place, whatever its key
    @Bean
    FanoutExchange cargoUldDeadLetterExchange() {
        return new FanoutExchange(DEAD_LETTER_EXCHANGE);
    }

    // keeps refused bookings so operations can inspect them
    @Bean
    Queue cargoUldDeadLetterQueue() {
        return QueueBuilder.durable(DEAD_LETTER_QUEUE).build();
    }

    // only ULD feed messages reach the booking queue
    @Bean
    Binding cargoUldBinding() {
        return BindingBuilder.bind(cargoUldQueue()).to(new TopicExchange(SIMULATION_EXCHANGE)).with(ULD_ROUTING_KEY);
    }

    // connects the dead letter exchange to the queue operations
    @Bean
    Binding cargoUldDeadLetterBinding() {
        return BindingBuilder.bind(cargoUldDeadLetterQueue()).to(cargoUldDeadLetterExchange());
    }


    // cargo messages travel as json
    @Bean
    JacksonJsonMessageConverter cargoMessageConverter(JsonMapper jsonMapper) {
        return new JacksonJsonMessageConverter(jsonMapper, DomainEvent.class.getPackageName());
    }


    // sends the CPM to the partners as json
    @Bean
    RabbitTemplate cargoRabbitTemplate(ConnectionFactory connectionFactory, JacksonJsonMessageConverter cargoMessageConverter) {
        RabbitTemplate rabbitTemplate = new RabbitTemplate(connectionFactory);
        rabbitTemplate.setMessageConverter(cargoMessageConverter);
        return rabbitTemplate;
    }
}
