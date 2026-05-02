package be.kdg.sa.backend.infrastructure.messaging.listeners;

import be.kdg.sa.backend.application.OrderService;
import be.kdg.sa.backend.domain.events.OrderDeliveredEvent;
import be.kdg.sa.backend.domain.events.OrderPickedUpEvent;
import be.kdg.sa.backend.domain.order.OrderId;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class DeliveryEventListener {
    private final OrderService orderService;

    public DeliveryEventListener(OrderService orderService) {
        this.orderService = orderService;
    }

    @RabbitListener(queues = "order.delivery-picked-up")
    public void onOrderPickedUp(OrderPickedUpEvent event) {
        log.info("Received OrderPickedUpEvent: {}", event);
        orderService.markOrderAsPickedUp(new OrderId(event.orderId()));
    }


    @RabbitListener(queues = "order.delivery-delivered")
    public void onOrderDelivered(OrderDeliveredEvent event) {
        log.info("Received OrderDeliveredEvent: {}", event);
        orderService.markOrderAsDelivered(new OrderId(event.orderId()));

    }
}
