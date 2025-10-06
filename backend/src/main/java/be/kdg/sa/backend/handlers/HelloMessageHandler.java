package be.kdg.sa.backend.handlers;

import be.kdg.sa.backend.config.RabbitMQConfig;
import be.kdg.sa.backend.config.RabbitMQTopology;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
public class HelloMessageHandler {

    private static final Logger log = LoggerFactory.getLogger(HelloMessageHandler.class);

    @RabbitListener(queues= RabbitMQTopology.ORDER_ACCEPTED_QUEUE_NAME)
    void onHelloMessageRecieved(HelloMessage message) {
        log.info("hello: {}", message);
    }
}
