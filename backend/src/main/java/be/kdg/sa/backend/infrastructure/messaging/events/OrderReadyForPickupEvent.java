package be.kdg.sa.backend.infrastructure.messaging.events;

import java.util.UUID;

public record OrderReadyForPickupEvent(
    UUID orderId,
    UUID restaurantId
) {}