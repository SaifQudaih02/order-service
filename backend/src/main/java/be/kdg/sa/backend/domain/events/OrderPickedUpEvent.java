package be.kdg.sa.backend.domain.events;

import org.jmolecules.ddd.annotation.ValueObject;

import java.time.Instant;
import java.util.UUID;

@ValueObject
public record OrderPickedUpEvent(UUID orderId, UUID driverId, Instant pickedUpAt) {}
