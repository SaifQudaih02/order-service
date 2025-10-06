package be.kdg.sa.backend.infrastructure.messaging.events;

import java.util.UUID;

public record OrderPlacedEvent(
    UUID orderId,
    UUID customerId,
    UUID ownerId
) {
}