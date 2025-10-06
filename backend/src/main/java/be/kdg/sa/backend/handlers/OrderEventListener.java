package be.kdg.sa.backend.handlers;

import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
public class OrderEventListener {
    @RabbitListener(queues = "order-accepted-queue")
    public void handleOrderAccepted(String orderId) {
        System.out.println("Order accepted: " + orderId);
    }
}
