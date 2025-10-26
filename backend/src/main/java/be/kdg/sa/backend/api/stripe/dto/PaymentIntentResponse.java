package be.kdg.sa.backend.api.stripe.dto;

import org.jmolecules.ddd.annotation.ValueObject;

@ValueObject
public record PaymentIntentResponse(
    String clientSecret,
    String paymentIntentId,
    Long amount,
    String currency
) {
}
