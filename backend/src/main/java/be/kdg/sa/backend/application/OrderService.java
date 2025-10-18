package be.kdg.sa.backend.application;
import be.kdg.sa.backend.domain.exceptions.NotFoundException;
import be.kdg.sa.backend.domain.Money;
import be.kdg.sa.backend.domain.customer.CustomerId;
import be.kdg.sa.backend.domain.order.Order;
import be.kdg.sa.backend.domain.order.OrderId;
import be.kdg.sa.backend.domain.order.OrderRepository;
import be.kdg.sa.backend.domain.restaurant.DishId;
import be.kdg.sa.backend.domain.restaurant.OwnerId;
import be.kdg.sa.backend.domain.restaurant.RestaurantClient;
import be.kdg.sa.backend.domain.restaurant.RestaurantId;
import org.springframework.stereotype.Service;
import be.kdg.sa.backend.infrastructure.messaging.publishers.OrderEventPublisher;
import be.kdg.sa.backend.infrastructure.messaging.events.OrderPlacedEvent;
import be.kdg.sa.backend.infrastructure.messaging.events.OrderLineItemMessage;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class OrderService {

    private final OrderRepository orderRepository;
    private final RestaurantClient restaurantClient;
    private final OrderEventPublisher orderEventPublisher;

    public OrderService(final OrderRepository orderRepository, RestaurantClient restaurantClient, OrderEventPublisher orderEventPublisher) {
        this.orderRepository = orderRepository;
        this.restaurantClient = restaurantClient;
        this.orderEventPublisher = orderEventPublisher;
    }

    // todo: deze beter maken
    public Order placeOrder(final CustomerId customerId , final RestaurantId ownerId){
        final Order order = Order.create(customerId , ownerId);
        orderRepository.save(order);
        return order;
    }

    public Order addDish(final OrderId orderId, final OwnerId ownerId, final DishId dishId, final int quantity){
        final Order order = orderRepository.findById(orderId).orElseThrow(orderId::notFound);

        Money price = restaurantClient.getPrice(ownerId, dishId)
                .orElseThrow(() -> new NotFoundException("Dish " + dishId + " not found for owner " + ownerId));

        order.addDish(dishId, price, quantity);
        orderRepository.save(order);
        return order;
    }

    public Order place(final OrderId orderId) {
        final Order order = orderRepository.findById(orderId).orElseThrow(orderId::notFound);
        order.place();
        orderRepository.save(order);
        return order;
    }

    public Order confirm(final OrderId orderId) {
        final Order order = orderRepository.findById(orderId).orElseThrow(orderId::notFound);
        order.confirm();
        orderRepository.save(order);
        
        // Build enriched OrderPlacedEvent and publish so restaurant is notified
        try {
            List<OrderLineItemMessage> lineItems = order.getLineItems().stream()
                    .map(li -> new OrderLineItemMessage(li.getDishId().id(), li.getUnitPrice().amount(), li.getQuantity()))
                    .collect(Collectors.toList());

            BigDecimal total = lineItems.stream()
                    .map(li -> li.unitPrice().multiply(java.math.BigDecimal.valueOf(li.quantity())))
                    .reduce(BigDecimal.ZERO, BigDecimal::add);

            OrderPlacedEvent event = new OrderPlacedEvent(
                    order.getOrderId().id(),
                    order.getCustomerId().customerId(),
                    order.getOwnerId().id(),
                    lineItems,
                    total,
                    Instant.now()
            );

            orderEventPublisher.publishOrderPlaced(event);
        } catch (Exception ex) {
            // Log but don't break order confirmation
            System.err.println("Failed to publish OrderPlacedEvent: " + ex.getMessage());
        }
        
        return order;
    }

    public Order getById(final OrderId orderId) {
        return orderRepository.findById(orderId).orElseThrow(orderId::notFound);
    }

}