package be.kdg.sa.backend.domain.order;

import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface OrderRepository {
    Optional<Order> findById(OrderId orderId);

    void save(Order order);
}
