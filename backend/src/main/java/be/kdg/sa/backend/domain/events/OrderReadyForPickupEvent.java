package be.kdg.sa.backend.domain.events;

import org.jmolecules.ddd.annotation.ValueObject;

import java.util.UUID;

@ValueObject
public record OrderReadyForPickupEvent(
    UUID orderId,
    UUID ownerId
) {}