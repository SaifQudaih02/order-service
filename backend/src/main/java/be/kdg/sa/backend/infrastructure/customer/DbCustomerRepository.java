package be.kdg.sa.backend.infrastructure.customer;

import be.kdg.sa.backend.domain.customer.Customer;
import be.kdg.sa.backend.domain.customer.CustomerId;
import be.kdg.sa.backend.domain.customer.CustomerRepository;
import be.kdg.sa.backend.infrastructure.customer.jpa.JpaCustomerEntity;
import be.kdg.sa.backend.infrastructure.customer.jpa.JpaCustomerRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public class DbCustomerRepository implements CustomerRepository {
    private final JpaCustomerRepository jpaCustomerRepository;

    public DbCustomerRepository(JpaCustomerRepository jpaCustomerRepository) {
        this.jpaCustomerRepository = jpaCustomerRepository;
    }

    @Override
    public void save(Customer customer) {
        JpaCustomerEntity entity = JpaCustomerEntity.fromDomain(customer);
        jpaCustomerRepository.save(entity);
    }

    @Override
    public Optional<Customer> findById(CustomerId customerId) {
        return jpaCustomerRepository.findById(customerId.customerId())
                .map(JpaCustomerEntity::toDomain);
    }
}
