package be.kdg.sa.backend.application;
import be.kdg.sa.backend.domain.customer.CustomerId;
import be.kdg.sa.backend.domain.order.Order;
import be.kdg.sa.backend.domain.order.OrderRepository;
import be.kdg.sa.backend.domain.restaurant.RestaurantId;
import org.springframework.stereotype.Service;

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
}