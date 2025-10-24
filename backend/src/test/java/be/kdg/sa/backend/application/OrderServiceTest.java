package be.kdg.sa.backend.application;

import be.kdg.sa.backend.domain.Money;
import be.kdg.sa.backend.domain.customer.CustomerId;
import be.kdg.sa.backend.domain.exceptions.NotFoundException;
import be.kdg.sa.backend.domain.order.Order;
import be.kdg.sa.backend.domain.order.OrderId;
import be.kdg.sa.backend.domain.order.OrderLineItem;
import be.kdg.sa.backend.domain.order.OrderRepository;
import be.kdg.sa.backend.domain.restaurant.DishId;
import be.kdg.sa.backend.domain.restaurant.OwnerId;
import be.kdg.sa.backend.domain.restaurant.RestaurantClient;
import be.kdg.sa.backend.domain.restaurant.RestaurantId;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
public class OrderServiceTest {

    @Mock
    private OrderRepository orderRepository;
    @Mock
    private RestaurantClient restaurantClient;


    @InjectMocks
    private OrderService sut;

    @Test
    void shouldAddProductToOrder() {
        // Arrange
        OrderId orderId = OrderId.create();
        DishId dishId = new DishId(UUID.randomUUID());
        OwnerId ownerId = new OwnerId(UUID.randomUUID());
        CustomerId customerId = new CustomerId(UUID.randomUUID());
        RestaurantId restaurantId = new RestaurantId(UUID.randomUUID());
        Order order = Order.create(customerId, restaurantId);

        given(orderRepository.findById(orderId)).willReturn(Optional.of(order));
        given(restaurantClient.getPrice(ownerId, dishId)).willReturn(Optional.of(Money.of(10)));

        // Act
        sut.addDish(orderId, ownerId, dishId, 3);

        // Assert
        assertThat(order.getLineItems())
                .usingRecursiveFieldByFieldElementComparator()
                .containsExactly(new OrderLineItem(dishId, Money.of(10), 3));
        verify(orderRepository, times(1)).save(order);

    }

    @Test
    void shouldNotAddProductToNonExistingOrder() {
        // Arrange
        OrderId orderId = OrderId.create();
        OwnerId ownerId = new OwnerId(UUID.randomUUID());
        DishId dishId = new DishId(UUID.randomUUID());

        given(orderRepository.findById(orderId)).willReturn(Optional.empty());

        // Act & Assert
        assertThrows(NotFoundException.class, () -> sut.addDish(orderId, ownerId, dishId, 3));
    }

    @Test
    void shouldNotAddNonExistingProductToOrder() {
        // Arrange
        OrderId orderId = OrderId.create();
        DishId dishId = new DishId(UUID.randomUUID());
        OwnerId ownerId = new OwnerId(UUID.randomUUID());
        RestaurantId restaurantId = new RestaurantId(UUID.randomUUID());
        CustomerId customerId = new CustomerId(UUID.randomUUID());
        Order order = Order.create(customerId, restaurantId);

        given(orderRepository.findById(orderId)).willReturn(Optional.of(order));
        given(restaurantClient.getPrice(ownerId,dishId)).willReturn(Optional.empty());

        // Act & Assert
        assertThrows(NotFoundException.class, () -> sut.addDish(orderId, ownerId, dishId, 3));
    }

    @Test
    void shouldPlaceOrder() {
        // Arrange
        CustomerId customerId = new CustomerId(UUID.randomUUID());
        RestaurantId restaurantId = new RestaurantId(UUID.randomUUID());

        // Act
        Order result = sut.placeOrder(customerId, restaurantId);

        // Assert
        assertThat(result).isNotNull();
        assertThat(result.getCustomerId()).isEqualTo(customerId);
        assertThat(result.getOwnerId()).isEqualTo(restaurantId);
        verify(orderRepository, times(1)).save(result);
    }

    @Test
    void shouldPlaceExistingOrder() {
        // Arrange
        OrderId orderId = OrderId.create();
        CustomerId customerId = new CustomerId(UUID.randomUUID());
        RestaurantId restaurantId = new RestaurantId(UUID.randomUUID());
        Order order = Order.create(customerId, restaurantId);
        DishId dishId = new DishId(UUID.randomUUID());
        order.addDish(dishId, Money.of(10), 2);

        given(orderRepository.findById(orderId)).willReturn(Optional.of(order));

        // Act
        Order result = sut.place(orderId);

        // Assert
        assertThat(result.getOrderStatus()).isEqualTo(be.kdg.sa.backend.domain.order.OrderStatus.PLACED);
        verify(orderRepository, times(1)).save(order);
    }

    @Test
    void shouldNotPlaceNonExistingOrder() {
        // Arrange
        OrderId orderId = OrderId.create();
        given(orderRepository.findById(orderId)).willReturn(Optional.empty());

        // Act & Assert
        assertThrows(NotFoundException.class, () -> sut.place(orderId));
    }

    @Test
    void shouldConfirmOrder() {
        // Arrange
        OrderId orderId = OrderId.create();
        CustomerId customerId = new CustomerId(UUID.randomUUID());
        RestaurantId restaurantId = new RestaurantId(UUID.randomUUID());
        Order order = Order.create(customerId, restaurantId);
        order.addDish(new DishId(UUID.randomUUID()), Money.of(10), 2);
        order.place();

        given(orderRepository.findById(orderId)).willReturn(Optional.of(order));

        // Act
        Order result = sut.confirm(orderId);

        // Assert
        assertThat(result.getOrderStatus()).isEqualTo(be.kdg.sa.backend.domain.order.OrderStatus.CONFIRMED);
        verify(orderRepository, times(1)).save(order);
    }

    @Test
    void shouldNotConfirmNonExistingOrder() {
        // Arrange
        OrderId orderId = OrderId.create();
        given(orderRepository.findById(orderId)).willReturn(Optional.empty());

        // Act & Assert
        assertThrows(NotFoundException.class, () -> sut.confirm(orderId));
    }

    @Test
    void shouldAcceptOrder() {
        // Arrange
        OrderId orderId = OrderId.create();
        CustomerId customerId = new CustomerId(UUID.randomUUID());
        RestaurantId restaurantId = new RestaurantId(UUID.randomUUID());
        Order order = Order.create(customerId, restaurantId);
        order.addDish(new DishId(UUID.randomUUID()), Money.of(10), 1);
        order.place();
        order.confirm();

        given(orderRepository.findById(orderId)).willReturn(Optional.of(order));

        // Act
        Order result = sut.acceptOrder(orderId);

        // Assert
        assertThat(result.getOrderStatus()).isEqualTo(be.kdg.sa.backend.domain.order.OrderStatus.ACCEPTED);
        verify(orderRepository, times(1)).save(order);
    }

    @Test
    void shouldNotAcceptNonExistingOrder() {
        // Arrange
        OrderId orderId = OrderId.create();
        given(orderRepository.findById(orderId)).willReturn(Optional.empty());

        // Act & Assert
        assertThrows(NotFoundException.class, () -> sut.acceptOrder(orderId));
    }

    @Test
    void shouldRejectOrder() {
        // Arrange
        OrderId orderId = OrderId.create();
        CustomerId customerId = new CustomerId(UUID.randomUUID());
        RestaurantId restaurantId = new RestaurantId(UUID.randomUUID());
        Order order = Order.create(customerId, restaurantId);
        order.addDish(new DishId(UUID.randomUUID()), Money.of(10), 1);
        order.place();
        order.confirm();

        given(orderRepository.findById(orderId)).willReturn(Optional.of(order));

        // Act
        Order result = sut.rejectOrder(orderId," ");

        // Assert
        assertThat(result.getOrderStatus()).isEqualTo(be.kdg.sa.backend.domain.order.OrderStatus.REJECTED);
        verify(orderRepository, times(1)).save(order);
    }

    @Test
    void shouldNotRejectNonExistingOrder() {
        // Arrange
        OrderId orderId = OrderId.create();
        given(orderRepository.findById(orderId)).willReturn(Optional.empty());

        // Act & Assert
        assertThrows(NotFoundException.class, () -> sut.rejectOrder(orderId, " "));
    }

    @Test
    void shouldMarkOrderReadyForPickup() {
        // Arrange
        OrderId orderId = OrderId.create();
        CustomerId customerId = new CustomerId(UUID.randomUUID());
        RestaurantId restaurantId = new RestaurantId(UUID.randomUUID());
        Order order = Order.create(customerId, restaurantId);
        order.addDish(new DishId(UUID.randomUUID()), Money.of(10), 1);
        order.place();
        order.confirm();
        order.markAccepted();

        given(orderRepository.findById(orderId)).willReturn(Optional.of(order));

        // Act
        Order result = sut.markOrderReadyForPickup(orderId);

        // Assert
        assertThat(result.getOrderStatus()).isEqualTo(be.kdg.sa.backend.domain.order.OrderStatus.READY_FOR_PICKUP);
        verify(orderRepository, times(1)).save(order);
    }

    @Test
    void shouldNotMarkNonExistingOrderReady() {
        // Arrange
        OrderId orderId = OrderId.create();
        given(orderRepository.findById(orderId)).willReturn(Optional.empty());

        // Act & Assert
        assertThrows(NotFoundException.class, () -> sut.markOrderReadyForPickup(orderId));
    }

    @Test
    void shouldGetOrderById() {
        // Arrange
        OrderId orderId = OrderId.create();
        CustomerId customerId = new CustomerId(UUID.randomUUID());
        RestaurantId restaurantId = new RestaurantId(UUID.randomUUID());
        Order order = Order.create(customerId, restaurantId);

        given(orderRepository.findById(orderId)).willReturn(Optional.of(order));

        // Act
        Order result = sut.getById(orderId);

        // Assert
        assertThat(result).isEqualTo(order);
        verify(orderRepository, times(1)).findById(orderId);
    }

    @Test
    void shouldNotGetNonExistingOrder() {
        // Arrange
        OrderId orderId = OrderId.create();
        given(orderRepository.findById(orderId)).willReturn(Optional.empty());

        // Act & Assert
        assertThrows(NotFoundException.class, () -> sut.getById(orderId));
    }
}
