package be.kdg.sa.backend.application;
import be.kdg.sa.backend.NotFoundException;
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

import java.util.UUID;

@Service
public class OrderService {

    private final OrderRepository orderRepository;
    private final RestaurantClient restaurantClient;

    public OrderService(final OrderRepository orderRepository, RestaurantClient restaurantClient) {
        this.orderRepository = orderRepository;
        this.restaurantClient = restaurantClient;
    }

    public Order placeOrder(final CustomerId customerId , final RestaurantId ownerId){
        final Order order = Order.placeOrder(customerId , ownerId);
        orderRepository.save(order);
        return order;
    }

//    public Order addDish(final OrderId orderId , final OwnerId ownerId, final DishId dishId , final int quantity){
//        final Order order = orderRepository.findById(orderId).orElseThrow(orderId::notFound);
//        Money price = restaurantClient.getPrice(ownerId, dishId)
//                .orElseThrow(dishId::notFound);
//        order.addDish(dishId , price , quantity);
//        orderRepository.save(order);
//        return order;
//    }

    public Order addDish(final OrderId orderId, final OwnerId ownerId, final DishId dishId, final int quantity){
        final Order order = orderRepository.findById(orderId).orElseThrow(orderId::notFound);

        Money price = restaurantClient.getPrice(ownerId, dishId)
                .orElseThrow(() -> new NotFoundException("Dish " + dishId + " not found for owner " + ownerId));

        order.addDish(dishId, price, quantity);
        orderRepository.save(order);
        return order;
    }


    public Order getById(final OrderId orderId) {
        return orderRepository.findById(orderId).orElseThrow(orderId::notFound);
    }

}