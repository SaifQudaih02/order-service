package be.kdg.sa.backend.infrastructure.messaging.listeners;

import be.kdg.sa.backend.application.OrderService;
import be.kdg.sa.backend.domain.order.OrderId;
import be.kdg.sa.backend.infrastructure.messaging.config.RabbitMQTopology;
import be.kdg.sa.backend.domain.events.OrderAcceptedEvent;
import be.kdg.sa.backend.domain.events.OrderReadyForPickupEvent;
import be.kdg.sa.backend.domain.events.OrderRejectedEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
public class OrderEventListener {
    private static final Logger log = LoggerFactory.getLogger(OrderEventListener.class);

    private final OrderService orderService;

    public OrderEventListener(OrderService orderService) {
        this.orderService = orderService;
    }

    @RabbitListener(queues = RabbitMQTopology.ORDER_ACCEPTED_QUEUE)
    public void handleOrderAccepted(OrderAcceptedEvent orderAcceptedEvent){
        log.info("Order accepted for orderId: {}", orderAcceptedEvent.orderId());

        orderService.acceptOrder(new OrderId(orderAcceptedEvent.orderId()));
    }

    @RabbitListener(queues = RabbitMQTopology.ORDER_REJECTED_QUEUE)
    public void handleOrderRejected(OrderRejectedEvent orderRejectedEvent){
        log.info("Order rejected for orderId: {} with reason: {}", 
                 orderRejectedEvent.orderId(), 
                 orderRejectedEvent.reason());

        orderService.rejectOrder(new OrderId(orderRejectedEvent.orderId()), orderRejectedEvent.reason());
    }

    @RabbitListener(queues = RabbitMQTopology.ORDER_READY_QUEUE)
    public void handleOrderReadyForPickup(OrderReadyForPickupEvent orderReadyForPickupEvent){
        log.info("Order ready for pickup for orderId: {}", orderReadyForPickupEvent.orderId());

        orderService.markOrderReadyForPickup(new OrderId(orderReadyForPickupEvent.orderId()));
    }
}
