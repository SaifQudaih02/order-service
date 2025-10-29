package be.kdg.sa.backend.api.order;

import be.kdg.sa.backend.api.customer.dto.CustomerDto;
import be.kdg.sa.backend.api.order.dto.AddDishDto;
import be.kdg.sa.backend.api.order.dto.CreateOrderDto;
import be.kdg.sa.backend.api.order.dto.OrderDto;
import be.kdg.sa.backend.application.CustomerService;
import be.kdg.sa.backend.application.OrderService;
import be.kdg.sa.backend.domain.customer.Address;
import be.kdg.sa.backend.domain.customer.CustomerId;
import be.kdg.sa.backend.domain.order.Order;
import be.kdg.sa.backend.domain.order.OrderId;
import be.kdg.sa.backend.domain.restaurant.DishId;
import be.kdg.sa.backend.domain.restaurant.OwnerId;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

    private final OrderService orderService;
    private final CustomerService customerService;

    public OrderController(OrderService orderService, CustomerService customerService) {
        this.orderService = orderService;
        this.customerService = customerService;
    }

    @PostMapping
    public ResponseEntity<OrderDto> create(@Valid @RequestBody CreateOrderDto createOrderDto) {

        final CustomerId customerId = new CustomerId(UUID.randomUUID());
        final Address address = new Address(
                createOrderDto.customer().street(),
                createOrderDto.customer().number(),
                createOrderDto.customer().city(),
                createOrderDto.customer().postalCode(),
                createOrderDto.customer().country()
        );

        customerService.createCustomer(
                customerId,
                createOrderDto.customer().name(),
                createOrderDto.customer().email(),
                address
        );

        final OwnerId ownerId = new OwnerId(createOrderDto.ownerId());
        final Order order = orderService.placeOrder(customerId, ownerId);
        final OrderDto orderDto = OrderDto.from(order);
        return ResponseEntity.ok(orderDto);
    }
    @PostMapping("{id}/dishes")
    public ResponseEntity<List<OrderDto.OrderLineDto>> addDish(
            @PathVariable final UUID id,
            @Valid @RequestBody final AddDishDto dto) {

        final OrderId orderId = new OrderId(id);
        final OwnerId ownerId = new OwnerId(dto.ownerId()); 
        final DishId dishId = new DishId(dto.dishId());

        final Order order = orderService.addDish(orderId, ownerId, dishId, dto.quantity());

        return ResponseEntity.ok(
                order.getLineItems().stream()
                        .map(OrderDto.OrderLineDto::from)
                        .toList()
        );
    }

    @GetMapping("/{id}")
    public ResponseEntity<OrderDto> getById(@PathVariable final UUID id) {
        final OrderId orderId = new OrderId(id);
        final Order order = orderService.getById(orderId);
        final OrderDto orderDto = OrderDto.from(order);
        return ResponseEntity.ok(orderDto);
    }

    @PostMapping("/{id}/place")
    public ResponseEntity<OrderDto> place(@PathVariable("id") final UUID id) {
        final OrderId orderId = new OrderId(id);
        final Order order = orderService.place(orderId);
        final OrderDto dto = OrderDto.from(order);
        return ResponseEntity.ok(dto);
    }

    @PostMapping("/{id}/confirm")
    public ResponseEntity<OrderDto> confirm(@PathVariable("id") final UUID id) {
        final OrderId orderId = new OrderId(id);
        final Order order = orderService.confirm(orderId);
        final OrderDto dto = OrderDto.from(order);
        return ResponseEntity.ok(dto);
    }
}