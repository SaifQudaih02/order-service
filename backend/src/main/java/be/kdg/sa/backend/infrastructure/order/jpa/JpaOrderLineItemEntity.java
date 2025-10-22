package be.kdg.sa.backend.infrastructure.order.jpa;

import be.kdg.sa.backend.domain.order.OrderLineItem;
import jakarta.persistence.*;

import java.math.BigDecimal;
import java.util.UUID;

@Entity
@Table(name = "order_lines")
public class JpaOrderLineItemEntity {

    @EmbeddedId
    private JpaOrderLineId id;

    @Column(nullable = false)
    private BigDecimal price;

    @Column(nullable = false)
    private int quantity;

    @Column(name = "position", nullable = false)
    private int position;

    @MapsId("orderId") // This tells JPA to use the orderId from JpaOrderLineId as the foreign key
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    private JpaOrderEntity order;

    protected JpaOrderLineItemEntity() {} // for JPA

    public JpaOrderLineItemEntity(UUID orderId, UUID productId, BigDecimal price, int quantity, int position) {
        this.id = new JpaOrderLineId(orderId, productId);
        this.price = price;
        this.quantity = quantity;
        this.position = position;
    }

    public JpaOrderLineId getId() {
        return id;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public int getQuantity() {
        return quantity;
    }

    public int getPosition() {
        return position;
    }

    public JpaOrderEntity getOrder() {
        return order;
    }

    public void setOrder(JpaOrderEntity order) {
        this.order = order;
    }

    static JpaOrderLineItemEntity fromDomain(OrderLineItem orderLineItem, UUID orderId, int position) {
        return new JpaOrderLineItemEntity(
                orderId,
                orderLineItem.getDishId().id(),
                orderLineItem.getUnitPrice().amount(),
                orderLineItem.getQuantity(),
                position
        );
    }
}
