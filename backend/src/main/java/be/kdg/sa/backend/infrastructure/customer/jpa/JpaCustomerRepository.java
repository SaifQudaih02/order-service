package be.kdg.sa.backend.infrastructure.customer.jpa;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface JpaCustomerRepository extends JpaRepository<JpaCustomerEntity, UUID> {
}
