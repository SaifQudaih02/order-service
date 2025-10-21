package be.kdg.sa.backend.infrastructure.messaging.events;

import org.jmolecules.ddd.annotation.ValueObject;

import java.util.UUID;

@ValueObject
public record OrderAcceptedEvent(
    UUID orderId,
    UUID ownerId
) {}