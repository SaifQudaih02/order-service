package be.kdg.sa.backend.infrastructure.customer.jpa;

import be.kdg.sa.backend.domain.customer.Customer;
import be.kdg.sa.backend.domain.customer.CustomerId;
import jakarta.persistence.*;

import java.util.UUID;

@Entity
@Table(name = "customers")
public class JpaCustomerEntity {
    @Id
    private UUID customerId;
    @Column(nullable = false)
    private String name;

    @Column(nullable = false)

    private String email;

    @Embedded
    private JpaAddressEmbeddable address;

    protected JpaCustomerEntity() {
    }

    public JpaCustomerEntity(UUID customerId, String name, String email, JpaAddressEmbeddable address) {
        this.customerId = customerId;
        this.name = name;
        this.email = email;
        this.address = address;
    }


    public static JpaCustomerEntity fromDomain(Customer customer) {

        return new JpaCustomerEntity(
                customer.getCustomerId().customerId(),
                customer.getName(),
                customer.getEmail(),
                JpaAddressEmbeddable.fromDomain(customer.getAddress())
        );
    }

    public Customer toDomain() {
        return new Customer(
                new CustomerId(this.customerId),
                this.name,
                this.address.toDomain(),
                this.email
        );
    }
}
