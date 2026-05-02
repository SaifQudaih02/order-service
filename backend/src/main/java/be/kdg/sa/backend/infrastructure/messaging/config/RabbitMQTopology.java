package be.kdg.sa.backend.infrastructure.messaging.config;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMQTopology {
    // Exchange names
    public static final String ORDER_EVENTS_EXCHANGE = "order-events";
    
    // Queue names - Restaurant consumes
    public static final String ORDER_PLACED_QUEUE = "restaurant.order-placed";
    
    // Queue names - Restaurant publishes to (consumed by Order & Delivery services)
    public static final String ORDER_ACCEPTED_QUEUE = "order.order-accepted";
    public static final String ORDER_REJECTED_QUEUE = "order.order-rejected";
    public static final String ORDER_READY_QUEUE = "delivery.order-ready";

    // --- Delivery → Order queues ---
    public static final String DELIVERY_PICKED_UP_QUEUE = "order.delivery-picked-up";
    public static final String DELIVERY_DELIVERED_QUEUE = "order.delivery-delivered";
    
    // Routing keys
    public static final String ORDER_PLACED_ROUTING_KEY = "order.placed";
    public static final String ORDER_ACCEPTED_ROUTING_KEY = "order.accepted";
    public static final String ORDER_REJECTED_ROUTING_KEY = "order.rejected";
    public static final String ORDER_READY_ROUTING_KEY = "order.ready";
    // --- Delivery → Order routing keys ---
    public static final String DELIVERY_PICKED_UP_ROUTING_KEY = "delivery.picked-up";
    public static final String DELIVERY_DELIVERED_ROUTING_KEY = "delivery.delivered";


    // 1. Declare the exchange
    @Bean
    TopicExchange orderEventsExchange() {
        return new TopicExchange(ORDER_EVENTS_EXCHANGE);
    }

    // Queue that Restaurant consumes from (Order service publishes)
    @Bean
    Queue orderPlacedQueue() {
        return new Queue(ORDER_PLACED_QUEUE, true);
    }
    
    // Queues that Restaurant publishes to (Order & Delivery services consume)
    @Bean
    Queue orderAcceptedQueue() {
        return new Queue(ORDER_ACCEPTED_QUEUE, true);
    }
    
    @Bean
    Queue orderRejectedQueue() {
        return new Queue(ORDER_REJECTED_QUEUE, true);
    }
    
    @Bean
    Queue orderReadyQueue() {
        return new Queue(ORDER_READY_QUEUE, true);
    }

    // Bindings
    @Bean
    Binding orderPlacedBinding(Queue orderPlacedQueue, TopicExchange orderEventsExchange) {
        return BindingBuilder
                .bind(orderPlacedQueue)
                .to(orderEventsExchange)
                .with(ORDER_PLACED_ROUTING_KEY);
    }
    
    @Bean
    Binding orderAcceptedBinding(Queue orderAcceptedQueue, TopicExchange orderEventsExchange) {
        return BindingBuilder
                .bind(orderAcceptedQueue)
                .to(orderEventsExchange)
                .with(ORDER_ACCEPTED_ROUTING_KEY);
    }
    
    @Bean
    Binding orderRejectedBinding(Queue orderRejectedQueue, TopicExchange orderEventsExchange) {
        return BindingBuilder
                .bind(orderRejectedQueue)
                .to(orderEventsExchange)
                .with(ORDER_REJECTED_ROUTING_KEY);
    }
    
    @Bean
    Binding orderReadyBinding(Queue orderReadyQueue, TopicExchange orderEventsExchange) {
        return BindingBuilder
                .bind(orderReadyQueue)
                .to(orderEventsExchange)
                .with(ORDER_READY_ROUTING_KEY);
    }
    @Bean
    Queue deliveryPickedUpQueue() {
        return new Queue(DELIVERY_PICKED_UP_QUEUE, true);
    }

    @Bean
    Queue deliveryDeliveredQueue() {
        return new Queue(DELIVERY_DELIVERED_QUEUE, true);
    }
    @Bean
    Binding deliveryPickedUpBinding(Queue deliveryPickedUpQueue, TopicExchange orderEventsExchange) {
        return BindingBuilder
                .bind(deliveryPickedUpQueue)
                .to(orderEventsExchange)
                .with(DELIVERY_PICKED_UP_ROUTING_KEY);
    }

    @Bean
    Binding deliveryDeliveredBinding(Queue deliveryDeliveredQueue, TopicExchange orderEventsExchange) {
        return BindingBuilder
                .bind(deliveryDeliveredQueue)
                .to(orderEventsExchange)
                .with(DELIVERY_DELIVERED_ROUTING_KEY);
    }
}