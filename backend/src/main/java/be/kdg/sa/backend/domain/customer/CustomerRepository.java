package be.kdg.sa.backend.domain.customer;

import org.springframework.stereotype.Repository;

import java.util.Optional;
@Repository
public interface CustomerRepository {
    void save(Customer customer);
    Optional<Customer> findById(CustomerId customerId);
}
