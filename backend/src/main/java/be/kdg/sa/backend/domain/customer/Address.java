package be.kdg.sa.backend.domain.customer;

public record Address(
    String street,
    String number,
    String city,
    String postalCode,
    String country
) {
}
