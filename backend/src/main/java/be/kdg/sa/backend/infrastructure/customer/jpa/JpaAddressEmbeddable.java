package be.kdg.sa.backend.infrastructure.customer.jpa;

import be.kdg.sa.backend.domain.customer.Address;
import jakarta.persistence.Embeddable;

@Embeddable
public class JpaAddressEmbeddable {

    String street;
    String number;
    String city;
    String postalCode;
    String country;

    protected JpaAddressEmbeddable() {}

    public JpaAddressEmbeddable(String street, String number, String postalCode, String city, String country) {
        this.street = street;
        this.number = number;
        this.postalCode = postalCode;
        this.city = city;
        this.country = country;
    }

    public static JpaAddressEmbeddable fromDomain(Address address) {
        if (address == null) return null;
        return new JpaAddressEmbeddable(
                address.street(),
                address.number(),
                address.postalCode(),
                address.city(),
                address.country()
        );
    }

    public Address toDomain() {
        return new Address(street, number, city, postalCode, country);
    }
}
