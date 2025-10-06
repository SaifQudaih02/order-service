package be.kdg.sa.backend.infrastructure.messaging.publishers;

import be.kdg.sa.backend.infrastructure.messaging.config.RabbitMQTopology;
import be.kdg.sa.backend.infrastructure.messaging.events.OrderPlacedEvent;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.annotation.PostMapping;

import java.util.logging.Logger;
@Component
public class OrderEventPublisher {
    private static final Logger log = Logger.getLogger(OrderEventPublisher.class.getName());

    private final RabbitTemplate rabbitTemplate;

    public OrderEventPublisher(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    @PostMapping("/publishOrderPlaced") //todo: deze url aanpassen als nodig
    public void publishOrderPlaced(OrderPlacedEvent event){
      log.info("Publishing OrderPlaced event for order: " + event.orderId());

      rabbitTemplate.convertAndSend(RabbitMQTopology.ORDER_EVENTS_EXCHANGE,
                RabbitMQTopology.ORDER_PLACED_ROUTING_KEY, event
        );
    }
}
