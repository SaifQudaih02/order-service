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
        UUID ownerId,
        UUID customerId,
        String state,
        String rejectionReason,
        List<OrderLineDto> lines
) {
    public static OrderDto from(Order order) {
        return new OrderDto(
                order.getOrderId().id(),
                order.getOwnerId().id(),
                order.getCustomerId().customerId(),
                order.getOrderStatus().name(),
                order.getRejectionReason(),
                order.getLineItems().stream()
                        .map(OrderLineDto::from)
                        .toList()
        );
    }

    public record OrderLineDto(UUID dishId, BigDecimal price , int quantity){
        public static OrderLineDto from(OrderLineItem orderLine) {
            return new OrderLineDto(orderLine.getDishId().id(), orderLine.getUnitPrice().amount(),
                     orderLine.getQuantity());
        }
    }
}
