package be.kdg.sa.backend.infrastructure.messaging.events;

import java.util.UUID;

public record OrderAcceptedEvent(
    UUID orderId,
    UUID ownerId
) {}