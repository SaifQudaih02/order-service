package be.kdg.sa.backend.infrastructure.order.jpa;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

import java.util.Objects;
import java.util.UUID;

@Embeddable
public class JpaOrderLineId {

    @Column(name = "order_id")
    private UUID orderId;

    @Column(name = "dish_id")
    private UUID dishId;

    protected JpaOrderLineId() {} // for JPA

    public JpaOrderLineId(UUID orderId, UUID productId) {
        this.orderId = orderId;
        this.dishId = productId;
    }

    public UUID getOrderId() {
        return orderId;
    }

    public void setOrderId(UUID orderId) {
        this.orderId = orderId;
    }

    public UUID getDishId() {
        return dishId;
    }

    public void setDishId(UUID productId) {
        this.dishId = productId;
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        JpaOrderLineId that = (JpaOrderLineId) o;
        return Objects.equals(orderId, that.orderId) && Objects.equals(dishId, that.dishId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(orderId, dishId);
    }
}
