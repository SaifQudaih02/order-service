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
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import be.kdg.sa.backend.infrastructure.messaging.publishers.OrderEventPublisher;
import be.kdg.sa.backend.domain.events.OrderPlacedEvent;
import be.kdg.sa.backend.domain.events.OrderLineItemMessage;
import lombok.extern.slf4j.Slf4j;

import java.time.Instant;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@Transactional
public class OrderService {
    private final OrderRepository orderRepository;
    private final RestaurantClient restaurantClient;
    private final OrderEventPublisher orderEventPublisher;
    private final OrderValidationService orderValidationService;

    public OrderService(final OrderRepository orderRepository, RestaurantClient restaurantClient, OrderEventPublisher orderEventPublisher, OrderValidationService orderValidationService) {
        this.orderRepository = orderRepository;
        this.restaurantClient = restaurantClient;
        this.orderEventPublisher = orderEventPublisher;
        this.orderValidationService = orderValidationService;
    }

    public Order placeOrder(final CustomerId customerId, final OwnerId ownerId) {
        final Order order = Order.create(customerId, ownerId);
        orderRepository.save(order);
        return order;
    }

    public Order addDish(final OrderId orderId, final OwnerId ownerId, final DishId dishId, final int quantity) {
        final Order order = orderRepository.findById(orderId).orElseThrow(orderId::notFound);

        Money price = restaurantClient.getPrice(ownerId, dishId)
                .orElseThrow(() -> new NotFoundException("Dish " + dishId + " not found for owner " + ownerId));

        order.addDish(dishId, price, quantity);
        orderRepository.save(order);
        return order;
    }

    public Order place(final OrderId orderId) {
        final Order order = orderRepository.findById(orderId).orElseThrow(orderId::notFound);
        
        log.info("Placing order {} - fetching current menu state", orderId);

        var currentMenuState = orderValidationService.validateOrderDishes(order);
        order.validateAgainstCurrentMenu(currentMenuState);

        order.place();
        orderRepository.save(order);

        log.info("Order {} placed successfully", orderId);
        
        return order;
    }
    public Order confirm(final OrderId orderId) {
        final Order order = orderRepository.findById(orderId).orElseThrow(orderId::notFound);
        order.confirm();
        orderRepository.save(order);

        List<OrderLineItemMessage> lineItems = order.getLineItems().stream()
                .map(li -> new OrderLineItemMessage(li.getDishId().id(), li.getUnitPrice().amount(), li.getQuantity()))
                .collect(Collectors.toList());

        Money total = order.getTotalAmount();

        OrderPlacedEvent event = new OrderPlacedEvent(
                order.getOrderId().id(),
                order.getCustomerId().customerId(),
                order.getOwnerId().id(),
                lineItems,
                total.amount(),
                Instant.now()
        );

        orderEventPublisher.publishOrderPlaced(event);

        return order;
    }

    public Order getById(final OrderId orderId) {
        return orderRepository.findById(orderId).orElseThrow(orderId::notFound);
    }


    public Order acceptOrder(final OrderId orderId) {
        final Order order = orderRepository.findById(orderId).orElseThrow(orderId::notFound);
        order.markAccepted();
        orderRepository.save(order);
        log.info("Order {} accepted by restaurant", orderId);
        return order;
    }

    @Transactional
    public Order rejectOrder(final OrderId orderId, String reason) {
        final Order order = orderRepository.findById(orderId).orElseThrow(orderId::notFound);
        order.markRejected(reason != null ? reason : "No reason provided");
        orderRepository.save(order);
        log.info("Order {} rejected by restaurant: {}", orderId, reason);
        return order;
    }

    public Order markOrderReadyForPickup(final OrderId orderId) {
        final Order order = orderRepository.findById(orderId).orElseThrow(orderId::notFound);
        order.markReadyForPickup();
        orderRepository.save(order);
        log.info("Order {} marked as ready for pickup", orderId);
        return order;
    }
    public void markOrderAsPickedUp(final OrderId orderId) {
        final Order order = orderRepository.findById(orderId).orElseThrow(orderId::notFound);
        order.markAsPickup();
        orderRepository.save(order);
        log.info("Order {} marked as picked up", orderId);
    }
    public void markOrderAsDelivered(final OrderId orderId) {
        final Order order = orderRepository.findById(orderId).orElseThrow(orderId::notFound);
        order.markAsDelivered();
        orderRepository.save(order);
        log.info("Order {} marked Deliverd", orderId);
    }

}