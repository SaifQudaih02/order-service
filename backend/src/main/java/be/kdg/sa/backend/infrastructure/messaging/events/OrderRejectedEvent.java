package be.kdg.sa.backend.infrastructure.messaging.events;

import be.kdg.sa.backend.domain.order.OrderId;
import org.jmolecules.ddd.annotation.ValueObject;

import java.util.UUID;
@ValueObject
public record OrderRejectedEvent(
    //UUID orderId,
    OrderId orderId,
    UUID restaurantId
) {}