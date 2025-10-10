package be.kdg.sa.backend.domain.order;

import java.util.Optional;

public interface OrderRepository {
    Optional<Order> findById(OrderId orderId);
}
