package be.kdg.sa.backend.api.order;

import be.kdg.sa.backend.api.order.dto.OrderDto;
import be.kdg.sa.backend.application.OrderService;
import be.kdg.sa.backend.domain.customer.CustomerId;
import be.kdg.sa.backend.domain.order.Order;
import be.kdg.sa.backend.domain.restaurant.RestaurantId;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @PostMapping
    public ResponseEntity<OrderDto> create() {
        // todo: Dit id's moet halen uit auth context
        final Order order = orderService.placeOrder(new CustomerId(UUID.randomUUID()), new RestaurantId(UUID.randomUUID()));
        final OrderDto orderDto = OrderDto.from(order);
        return ResponseEntity.ok(orderDto);
    }

}