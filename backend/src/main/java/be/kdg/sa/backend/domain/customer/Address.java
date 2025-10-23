package be.kdg.sa.backend.domain.customer;

public record Address(
    String street,
    String city,
    String postalCode,
    String country
) {
}
