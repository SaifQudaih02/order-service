package be.kdg.sa.backend.infrastructure.messaging.events;

import java.util.UUID;

public record OrderRejectedEvent(
    UUID orderId,
    UUID restaurantId
) {}