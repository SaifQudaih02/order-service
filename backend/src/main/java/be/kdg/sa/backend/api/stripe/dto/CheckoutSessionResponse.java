package be.kdg.sa.backend.api.stripe.dto;

import org.jmolecules.ddd.annotation.ValueObject;

@ValueObject
public record CheckoutSessionResponse(
    String sessionId,
    String url
) {
}
