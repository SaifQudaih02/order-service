package be.kdg.sa.backend.application;

import be.kdg.sa.backend.domain.customer.Address;
import be.kdg.sa.backend.domain.customer.Customer;
import be.kdg.sa.backend.domain.customer.CustomerId;
import be.kdg.sa.backend.domain.customer.CustomerRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@Transactional
public class CustomerService {
    private final CustomerRepository customerRepository;

    public CustomerService(CustomerRepository customerRepository) {
        this.customerRepository = customerRepository;
    }

    public Customer createCustomer(CustomerId customerId, String name, String email, Address address) {
        Customer customer = new Customer(customerId, name, address, email);
        customerRepository.save(customer);
        log.info("Customer saved: {}", customerId);
        return customer;
    }

    public Customer getById(CustomerId customerId) {
        return customerRepository.findById(customerId)
                .orElseThrow(() -> new RuntimeException("Customer not found: " + customerId));
    }
}
