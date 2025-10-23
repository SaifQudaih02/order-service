package be.kdg.sa.backend.domain.customer;

import org.jmolecules.ddd.annotation.Identity;

public class Customer {
    @Identity
    private final CustomerId customerId;
    private String name;
    private Address address;
    private  String email;

    public Customer(CustomerId customerId, String name, Address address, String email) {
        this.customerId = customerId;
        this.name = name;
        this.address = address;
        this.email = email;
    }

    public CustomerId getCustomerId() {
        return customerId;
    }

    public String getName() {
        return name;
    }

    public Address getAddress() {
        return address;
    }

    public String getEmail() {
        return email;
    }
}
