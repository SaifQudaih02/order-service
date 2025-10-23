package be.kdg.sa.backend.infrastructure.order.jpa;

import be.kdg.sa.backend.domain.Money;
import be.kdg.sa.backend.domain.customer.CustomerId;
import be.kdg.sa.backend.domain.order.Order;
import be.kdg.sa.backend.domain.order.OrderId;
import be.kdg.sa.backend.domain.restaurant.DishId;
import be.kdg.sa.backend.domain.restaurant.RestaurantId;
import jakarta.persistence.*;
import be.kdg.sa.backend.domain.order.OrderStatus;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "orders")
public class JpaOrderEntity {
    @Id
    private UUID orderId;

    @Column(nullable = false)
    private UUID ownerId;

    @Column(nullable = false)
    private UUID customerId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private OrderStatus orderStatus;

    @Column(name = "rejection_reason")
    private String rejectionReason;

    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<JpaOrderLineItemEntity> lineItems = new ArrayList<>();

    public JpaOrderEntity() {}

    public JpaOrderEntity(UUID orderId, UUID ownerId, UUID customerId, OrderStatus orderStatus) {
        this.orderId = orderId;
        this.ownerId = ownerId;
        this.customerId = customerId;
        this.orderStatus = orderStatus;
    }

    // Getters and Setters
    public UUID getOrderId() {
        return orderId;
    }

    public void setOrderId(UUID orderId) {
        this.orderId = orderId;
    }

    public UUID getOwnerId() {
        return ownerId;
    }

    public UUID getCustomerId() {
        return customerId;
    }

    public static JpaOrderEntity fromDomain(Order order) {
        JpaOrderEntity jpaOrderEntity = new JpaOrderEntity(order.getOrderId().id(), order.getOwnerId().id() , order.getCustomerId().customerId(), order.getOrderStatus());
        jpaOrderEntity.rejectionReason = order.getRejectionReason();

        List<JpaOrderLineItemEntity> jpaOrderLineEntities = new ArrayList<>();
        for (int i = 0; i < order.getLineItems().size(); i++) {
            jpaOrderLineEntities.add(JpaOrderLineItemEntity.fromDomain(order.getLineItems().get(i), order.getOrderId().id(), i));
        }

        jpaOrderEntity.setLines(jpaOrderLineEntities);

        return jpaOrderEntity;
    }

    public Order toDomain() {
        Order order = new Order(new OrderId(orderId),new RestaurantId(ownerId),new CustomerId(customerId), orderStatus);
        
        if (rejectionReason != null && !rejectionReason.isEmpty()) {
            // Set rejection reason via reflection or add setter in domain
            try {
                var field = Order.class.getDeclaredField("rejectionReason");
                field.setAccessible(true);
                field.set(order, rejectionReason);
            } catch (Exception e) {
                // Log error
            }
        }
        
        lineItems.forEach(line -> order.addDish(
                new DishId(line.getId().getDishId()),
                new Money(line.getPrice()),
                line.getQuantity()
        ));
        return order;
    }

    public void setLines(List<JpaOrderLineItemEntity> lines){
        this.lineItems = lines;
        this.lineItems.forEach(line -> line.setOrder(this));
    }

}
