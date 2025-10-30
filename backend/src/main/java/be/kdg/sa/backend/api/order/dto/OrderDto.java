package be.kdg.sa.backend.api.order.dto;

import be.kdg.sa.backend.domain.order.Order;
import be.kdg.sa.backend.domain.order.OrderLineItem;
import be.kdg.sa.backend.domain.order.OrderStatus;
import org.jmolecules.ddd.annotation.ValueObject;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@ValueObject
public record OrderDto(
        UUID id,
        UUID restaurantId,
        UUID customerId,
        OrderStatus orderStatus,
        String rejectionReason,
        List<OrderLineDto> lineItems
) {
    public static OrderDto from(Order order) {
        List<OrderLineDto> lineItems = order.getLineItems().stream()
            .map(OrderLineDto::from)
            .toList();
            
        return new OrderDto(
            order.getOrderId().id(),
            order.getOwnerId().id(),
            order.getCustomerId().customerId(),
            order.getOrderStatus(),
            order.getRejectionReason(),
            lineItems
        );
    }

    public record OrderLineDto(
        UUID dishId,
        BigDecimal unitPrice,
        int quantity
    ) {
        public static OrderLineDto from(OrderLineItem item) {
            return new OrderLineDto(
                item.getDishId().id(),
                item.getUnitPrice().amount(),
                item.getQuantity()
            );
        }
    }
}
