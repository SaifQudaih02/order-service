package be.kdg.sa.backend.infrastructure.messaging.events;

import org.jmolecules.ddd.annotation.ValueObject;

import java.math.BigDecimal;
import java.util.UUID;
@ValueObject
public record OrderLineItemMessage(
    UUID dishId,
    BigDecimal unitPrice,
    int quantity
) {
}
