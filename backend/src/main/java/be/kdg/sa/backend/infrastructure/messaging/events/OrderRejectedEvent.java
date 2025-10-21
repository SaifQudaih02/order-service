package be.kdg.sa.backend.infrastructure.messaging.events;

import org.jmolecules.ddd.annotation.ValueObject;

import java.util.UUID;

@ValueObject
public record OrderRejectedEvent(
    UUID orderId,
    UUID restaurantId,
    String reason
) {}