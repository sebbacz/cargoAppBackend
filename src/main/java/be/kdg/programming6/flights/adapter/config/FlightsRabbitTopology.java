package be.kdg.programming6.flights.adapter.config;

import org.springframework.amqp.core.*;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class FlightsRabbitTopology {

    public static final String EXCHANGE    = "flights.events";
    public static final String FLM         = "flights.flm";
    public static final String MVT_ED      = "flights.mvt.ed";
    public static final String MVT_EA      = "flights.mvt.ea";
    public static final String MVT_AD      = "flights.mvt.ad";
    public static final String MVT_AA      = "flights.mvt.aa";

    public static final String QUEUE               = "afo.flights.ssm";
    private static final String SSM_ROUTING_KEY    = "flights.ssm";
    private static final String DEAD_LETTER_EXCHANGE = "afo.flights.ssm.dlx";
    private static final String DEAD_LETTER_QUEUE  = QUEUE + ".dlq";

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
        return BindingBuilder.bind(flightsSsmQueue()).to(new TopicExchange("afo")).with(SSM_ROUTING_KEY);
    }

    @Bean
    Binding flightsSsmDeadLetterBinding() {
        return BindingBuilder.bind(flightsSsmDeadLetterQueue()).to(flightsSsmDeadLetterExchange());
    }
}
