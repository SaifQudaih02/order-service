package be.kdg.sa.backend.domain.customer;

import org.jmolecules.ddd.annotation.ValueObject;

@ValueObject
public record Address(
    String street,
    String number,
    String city,
    String postalCode,
    String country
) {
}
