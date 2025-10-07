package be.kdg.sa.backend.controllers;

import be.kdg.sa.backend.infrastructure.messaging.config.RabbitMQTopology;
import be.kdg.sa.backend.infrastructure.messaging.events.OrderAcceptedEvent;
import be.kdg.sa.backend.infrastructure.messaging.events.OrderRejectedEvent;
import be.kdg.sa.backend.infrastructure.messaging.events.OrderReadyForPickupEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.UUID;

@RestController
@RequestMapping("/test")
public class TestController {
    
    private static final Logger log = LoggerFactory.getLogger(TestController.class);
    
    private final RabbitTemplate rabbitTemplate;
    
    public TestController(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }
    
    @PostMapping("/order-accepted/{orderId}")
    public ResponseEntity<String> testOrderAccepted(@PathVariable String orderId) {
        UUID orderUuid = UUID.fromString(orderId.replace("ORDER-", ""));
        UUID ownerUuid = UUID.randomUUID();
        
        OrderAcceptedEvent event = new OrderAcceptedEvent(orderUuid, ownerUuid);
        
        log.info("Sending OrderAcceptedEvent for orderId: {}", orderId);
        
        rabbitTemplate.convertAndSend(
            RabbitMQTopology.ORDER_EVENTS_EXCHANGE,
            RabbitMQTopology.ORDER_ACCEPTED_ROUTING_KEY,
            event
        );
        
        return ResponseEntity.ok("OrderAcceptedEvent sent for orderId: " + orderId);
    }
    
    @PostMapping("/order-rejected/{orderId}")
    public ResponseEntity<String> testOrderRejected(@PathVariable String orderId) {
        UUID orderUuid = UUID.fromString(orderId.replace("ORDER-", ""));
        UUID restaurantUuid = UUID.randomUUID();
        
        OrderRejectedEvent event = new OrderRejectedEvent(orderUuid, restaurantUuid);
        
        log.info("Sending OrderRejectedEvent for orderId: {}", orderId);
        
        rabbitTemplate.convertAndSend(
            RabbitMQTopology.ORDER_EVENTS_EXCHANGE,
            RabbitMQTopology.ORDER_REJECTED_ROUTING_KEY,
            event
        );
        
        return ResponseEntity.ok("OrderRejectedEvent sent for orderId: " + orderId);
    }
    
    @PostMapping("/order-ready/{orderId}")
    public ResponseEntity<String> testOrderReady(@PathVariable String orderId) {
        UUID orderUuid = UUID.fromString(orderId.replace("ORDER-", ""));
        UUID restaurantUuid = UUID.randomUUID();
        
        OrderReadyForPickupEvent event = new OrderReadyForPickupEvent(orderUuid, restaurantUuid);
        
        log.info("Sending OrderReadyForPickupEvent for orderId: {}", orderId);
        
        rabbitTemplate.convertAndSend(
            RabbitMQTopology.ORDER_EVENTS_EXCHANGE,
            RabbitMQTopology.ORDER_READY_ROUTING_KEY,
            event
        );
        
        return ResponseEntity.ok("OrderReadyForPickupEvent sent for orderId: " + orderId);
    }
    
    @PostMapping("/order-accepted-random")
    public ResponseEntity<String> testOrderAcceptedRandom() {
        UUID orderUuid = UUID.randomUUID();
        UUID ownerUuid = UUID.randomUUID();
        
        OrderAcceptedEvent event = new OrderAcceptedEvent(orderUuid, ownerUuid);
        
        log.info("Sending OrderAcceptedEvent for random orderId: {}", orderUuid);
        
        rabbitTemplate.convertAndSend(
            RabbitMQTopology.ORDER_EVENTS_EXCHANGE,
            RabbitMQTopology.ORDER_ACCEPTED_ROUTING_KEY,
            event
        );
        
        return ResponseEntity.ok("OrderAcceptedEvent sent for orderId: " + orderUuid);
    }
    
    @PostMapping("/order-rejected-random")
    public ResponseEntity<String> testOrderRejectedRandom() {
        UUID orderUuid = UUID.randomUUID();
        UUID restaurantUuid = UUID.randomUUID();
        
        OrderRejectedEvent event = new OrderRejectedEvent(orderUuid, restaurantUuid);
        
        log.info("Sending OrderRejectedEvent for random orderId: {}", orderUuid);
        
        rabbitTemplate.convertAndSend(
            RabbitMQTopology.ORDER_EVENTS_EXCHANGE,
            RabbitMQTopology.ORDER_REJECTED_ROUTING_KEY,
            event
        );
        
        return ResponseEntity.ok("OrderRejectedEvent sent for orderId: " + orderUuid);
    }
    
    @PostMapping("/order-ready-random")
    public ResponseEntity<String> testOrderReadyRandom() {
        UUID orderUuid = UUID.randomUUID();
        UUID restaurantUuid = UUID.randomUUID();
        
        OrderReadyForPickupEvent event = new OrderReadyForPickupEvent(orderUuid, restaurantUuid);
        
        log.info("Sending OrderReadyForPickupEvent for random orderId: {}", orderUuid);
        
        rabbitTemplate.convertAndSend(
            RabbitMQTopology.ORDER_EVENTS_EXCHANGE,
            RabbitMQTopology.ORDER_READY_ROUTING_KEY,
            event
        );
        
        return ResponseEntity.ok("OrderReadyForPickupEvent sent for orderId: " + orderUuid);
    }
    
    @GetMapping("/info")
    public ResponseEntity<String> getInfo() {
        return ResponseEntity.ok("""
            Available test endpoints for RabbitMQ messaging:
            
            POST /test/order-accepted-random - Send OrderAcceptedEvent with random UUID
            POST /test/order-rejected-random - Send OrderRejectedEvent with random UUID
            POST /test/order-ready-random - Send OrderReadyForPickupEvent with random UUID
            
            Examples:
            curl -X POST http://localhost:9090/test/order-accepted-random
            curl -X POST http://localhost:9090/test/order-rejected-random  
            curl -X POST http://localhost:9090/test/order-ready-random
            
            Check the application logs to see if the OrderEventListener receives the messages!
            
            Queues being used:
            - order.order-accepted (for OrderAcceptedEvent)
            - order.order-rejected (for OrderRejectedEvent) 
            - delivery.order-ready (for OrderReadyForPickupEvent)
            """);
    }
}