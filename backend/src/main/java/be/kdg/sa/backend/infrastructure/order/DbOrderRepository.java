package be.kdg.sa.backend.infrastructure.order;

import be.kdg.sa.backend.domain.order.Order;
import be.kdg.sa.backend.domain.order.OrderId;
import be.kdg.sa.backend.domain.order.OrderRepository;
import be.kdg.sa.backend.infrastructure.order.jpa.JpaOrderEntity;
import be.kdg.sa.backend.infrastructure.order.jpa.JpaOrderRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public class DbOrderRepository implements OrderRepository {

    private final JpaOrderRepository jpaOrderRepository;

    public DbOrderRepository(JpaOrderRepository jpaOrderRepository) {
        this.jpaOrderRepository = jpaOrderRepository;
    }


    @Override
    public Optional<Order> findById(OrderId orderId) {
        return this.jpaOrderRepository.findById(orderId.id())
                .map(JpaOrderEntity::toDomain);
    }

    @Override
    public void save(Order order) {

        JpaOrderEntity jpaOrderEntity =  JpaOrderEntity.fromDomain(order);

        this.jpaOrderRepository.save(jpaOrderEntity);
    }
}
