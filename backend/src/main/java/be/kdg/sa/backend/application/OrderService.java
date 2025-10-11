package be.kdg.sa.backend.application;
import be.kdg.sa.backend.domain.Money;
import be.kdg.sa.backend.domain.customer.CustomerId;
import be.kdg.sa.backend.domain.order.Order;
import be.kdg.sa.backend.domain.order.OrderId;
import be.kdg.sa.backend.domain.order.OrderLineItem;
import be.kdg.sa.backend.domain.order.OrderRepository;
import be.kdg.sa.backend.domain.restaurant.DishId;
import be.kdg.sa.backend.domain.restaurant.RestaurantId;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class OrderService {

    private final OrderRepository orderRepository;

    public OrderService(final OrderRepository orderRepository) {
        this.orderRepository = orderRepository;
    }

    public Order placeOrder(final CustomerId customerId , final RestaurantId ownerId){
        final Order order = Order.placeOrder(customerId , ownerId);
        orderRepository.save(order);
        return order;
    }

    public Order addDish(final OrderId orderId , final DishId dishId ,  final int quantity){
        final Order order = orderRepository.findById(orderId).orElseThrow(orderId::notFound);
        final Money price = Money.of(10); // tijdelijk, later via menu service
        order.addDish(dishId , price , quantity);
        orderRepository.save(order);
        return order;
    }

    public Order getById(final OrderId orderId) {
        return orderRepository.findById(orderId).orElseThrow(orderId::notFound);
    }

}