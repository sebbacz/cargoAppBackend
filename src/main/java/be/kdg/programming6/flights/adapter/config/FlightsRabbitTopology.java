package be.kdg.programming6.flights.adapter.config;

import be.kdg.programming6.common.events.DomainEvent;
import org.springframework.amqp.core.*;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.JacksonJsonMessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import tools.jackson.databind.json.JsonMapper;

@Configuration
public class FlightsRabbitTopology {

    // shared partner exchange, routing keys fixed
    public static final String EXCHANGE    = "partner-exchange";
    public static final String FLM         = "flm";
    public static final String MVT_ED      = "mvt.ed";
    public static final String MVT_EA      = "mvt.ea";
    public static final String MVT_AD      = "mvt.ad";
    public static final String MVT_AA      = "mvt.aa";

    public static final String QUEUE               = "afo.flights.ssm";
    private static final String SSM_ROUTING_KEY    = "flights.ssm";
    private static final String DEAD_LETTER_EXCHANGE = "afo.flights.ssm.dlx";
    private static final String DEAD_LETTER_QUEUE  = QUEUE + ".dlq";

    private static final String SIMULATION_EXCHANGE = "afo";

    @Bean
    TopicExchange flightsEventsExchange() {
        return new TopicExchange(EXCHANGE);
    }

    @Bean
    Queue flightsSsmQueue() {
        return QueueBuilder.durable(QUEUE).deadLetterExchange(DEAD_LETTER_EXCHANGE).build();
    }

    @Bean
    FanoutExchange flightsSsmDeadLetterExchange() {
        return new FanoutExchange(DEAD_LETTER_EXCHANGE);
    }

    @Bean
    Queue flightsSsmDeadLetterQueue() {
        return QueueBuilder.durable(DEAD_LETTER_QUEUE).build();
    }

    @Bean
    Binding flightsSsmBinding() {
        return BindingBuilder.bind(flightsSsmQueue()).to(new TopicExchange(SIMULATION_EXCHANGE)).with(SSM_ROUTING_KEY);
    }

    @Bean
    Binding flightsSsmDeadLetterBinding() {
        return BindingBuilder.bind(flightsSsmDeadLetterQueue()).to(flightsSsmDeadLetterExchange());
    }


    @Bean
    JacksonJsonMessageConverter flightsMessageConverter(JsonMapper jsonMapper) {
        return new JacksonJsonMessageConverter(jsonMapper, DomainEvent.class.getPackageName());
    }


    @Bean
    RabbitTemplate flightsRabbitTemplate(ConnectionFactory connectionFactory, JacksonJsonMessageConverter flightsMessageConverter) {
        RabbitTemplate rabbitTemplate = new RabbitTemplate(connectionFactory);
        rabbitTemplate.setMessageConverter(flightsMessageConverter);
        return rabbitTemplate;
    }
}
