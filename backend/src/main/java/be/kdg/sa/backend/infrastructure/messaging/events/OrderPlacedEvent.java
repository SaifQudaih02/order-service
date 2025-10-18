package be.kdg.sa.backend.infrastructure.messaging.events;

import org.jmolecules.ddd.annotation.ValueObject;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
@ValueObject
public record OrderPlacedEvent(
    UUID orderId,
    UUID customerId,
    UUID ownerId,
    List<OrderLineItemMessage> lineItems,
    BigDecimal totalAmount,
    Instant placedAt
) {
}