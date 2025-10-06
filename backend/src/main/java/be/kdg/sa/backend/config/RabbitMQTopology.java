package be.kdg.sa.backend.config;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMQTopology {
    public static final String RESTAURANT_ORDER_EVENTS_EXCHANGE_NAME = "restaurant-order-exchange";
    public static final String ORDER_ACCEPTED_QUEUE_NAME = "order-accepted-queue";

    // 1. Declare the exchange
    @Bean
    TopicExchange orderEventsExchange() {
        return new TopicExchange(RESTAURANT_ORDER_EVENTS_EXCHANGE_NAME);
    }

    // 2. Declare a queue
    @Bean
    Queue orderAcceptedQueue() {
        return new Queue(ORDER_ACCEPTED_QUEUE_NAME, true); // durable
    }


    @Bean
    Binding helloQueueToDemoExchangeBinding() {
        return BindingBuilder.bind(orderAcceptedQueue()).to(orderEventsExchange()).with("say.hello.*");
    }

    // 3. Bind the queue to the exchange with a routing key
//    @Bean
//    Binding binding(Queue orderAcceptedQueue, TopicExchange orderEventsExchange) {
//        return BindingBuilder.bind(orderAcceptedQueue)
//                .to(orderEventsExchange)
//                .with("order.accepted"); // routing key
//    }
}
