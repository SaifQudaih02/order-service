package be.kdg.sa.backend.domain;

import be.kdg.sa.backend.domain.customer.CustomerId;
import be.kdg.sa.backend.domain.order.Order;
import be.kdg.sa.backend.domain.order.OrderLineItem;
import be.kdg.sa.backend.domain.order.OrderStatus;
import be.kdg.sa.backend.domain.restaurant.DishId;
import be.kdg.sa.backend.domain.restaurant.RestaurantId;
import org.junit.jupiter.api.Test;
import java.util.UUID;
import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class OrderTest {

    @Test
    void shouldAddProducts() {
        // Arrange
        final CustomerId customerId = new CustomerId(UUID.randomUUID());
        RestaurantId restaurantId = new RestaurantId(UUID.randomUUID());
        final Order order = Order.create(customerId, restaurantId);
        final DishId dishId1 = new DishId(UUID.randomUUID());
        final DishId dishId2 = new DishId(UUID.randomUUID());

        // Act
        order.addDish(dishId1, Money.of(10), 2);
        order.addDish(dishId2, Money.of(5), 1);

        // Assert
        assertThat(order.getOrderStatus()).isEqualTo(OrderStatus.DRAFT);
        assertThat(order.getLineItems()).usingRecursiveFieldByFieldElementComparator().containsExactly(
                new OrderLineItem(dishId1, Money.of(10), 2),
                new OrderLineItem(dishId2, Money.of(5), 1)
        );
    }

    @Test
    void shouldMergeLinesForSameProduct() {
        // Arrange
        final CustomerId customerId = new CustomerId(UUID.randomUUID());
        RestaurantId restaurantId = new RestaurantId(UUID.randomUUID());
        final Order order = Order.create(customerId, restaurantId);
        final DishId dishId = new DishId(UUID.randomUUID());

        // Act
        order.addDish(dishId, Money.of(10), 2);
        order.addDish(dishId, Money.of(10), 3);

        // Assert
        assertThat(order.getOrderStatus()).isEqualTo(OrderStatus.DRAFT);
        assertThat(order.getLineItems()).usingRecursiveFieldByFieldElementComparator().containsExactly(
                new OrderLineItem(dishId, Money.of(10), 5)
        );
    }

    @Test
    void shouldNotAddNewLineWithInvalidQuantity() {
        // Arrange
        final CustomerId customerId = new CustomerId(UUID.randomUUID());
        RestaurantId restaurantId = new RestaurantId(UUID.randomUUID());
        final Order order = Order.create(customerId, restaurantId);
        final DishId dishId = new DishId(UUID.randomUUID());
        final Money price = Money.of(10);

        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> order.addDish(dishId, price, 0));
        assertThrows(IllegalArgumentException.class, () -> order.addDish(dishId, price, -1));
    }

    @Test
    void shouldNotUpdateExistingLineWithInvalidQuantity() {
        // Arrange
        final CustomerId customerId = new CustomerId(UUID.randomUUID());
        RestaurantId restaurantId = new RestaurantId(UUID.randomUUID());
        final Order order = Order.create(customerId, restaurantId);
        final DishId dishId = new DishId(UUID.randomUUID());
        final Money price = Money.of(10);
        order.addDish(dishId, price, 2);

        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> order.addDish(dishId, price, 0));
        assertThrows(IllegalArgumentException.class, () -> order.addDish(dishId, price, -1));
    }

    @Test
    void shouldNotAddProductWithInvalidPrice() {
        // Arrange
        final CustomerId customerId = new CustomerId(UUID.randomUUID());
        RestaurantId restaurantId = new RestaurantId(UUID.randomUUID());
        final Order order = Order.create(customerId, restaurantId);
        final DishId dishId = new DishId(UUID.randomUUID());

        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> order.addDish(dishId, Money.ZERO, 1));
        assertThrows(IllegalArgumentException.class, () -> order.addDish(dishId, Money.of(-1), 1));
    }

    @Test
    void shouldConfirm() {
        // Arrange
        final CustomerId customerId = new CustomerId(UUID.randomUUID());
        RestaurantId restaurantId = new RestaurantId(UUID.randomUUID());
        final Order order = Order.create(customerId, restaurantId);
        order.addDish(new DishId(UUID.randomUUID()), Money.of(1), 2);

        // Act
        //eerste moet placed
        order.place();
        // daarna confirmed
        order.confirm();

        // Assert
        assertThat(order.getOrderStatus()).isEqualTo(OrderStatus.CONFIRMED);
    }

    @Test
    void shouldNotConfirmEmpty() {
        // Arrange
        final CustomerId customerId = new CustomerId(UUID.randomUUID());
        RestaurantId restaurantId = new RestaurantId(UUID.randomUUID());
        final Order order = Order.create(customerId, restaurantId);

        // Act & Assert
        assertThrows(IllegalStateException.class, order::confirm);
    }

    @Test
    void shouldNotConfirmMoreThen10Dishes() {
        // Arrange
        final CustomerId customerId = new CustomerId(UUID.randomUUID());
        RestaurantId restaurantId = new RestaurantId(UUID.randomUUID());
        final Order order = Order.create(customerId, restaurantId);
        for (int i = 0; i < 10; i++) {
            order.addDish(new DishId(UUID.randomUUID()), Money.of(1), 1);
        }

        // Act & Assert
        assertThrows(IllegalStateException.class, order::confirm);
    }

    @Test
    void shouldNotConfirmAlreadyConfirmed() {
        // Arrange
        // Arrange
        final CustomerId customerId = new CustomerId(UUID.randomUUID());
        RestaurantId restaurantId = new RestaurantId(UUID.randomUUID());
        final Order order = Order.create(customerId, restaurantId);
        order.addDish(new DishId(UUID.randomUUID()), Money.of(1), 1); //Draft

        order.place(); //placed
        order.confirm(); // confirmed

        // Act & Assert
        assertThrows(IllegalStateException.class, order::confirm);
    }

    @Test
    void shouldPlaceOrder() {
        // Arrange
        final CustomerId customerId = new CustomerId(UUID.randomUUID());
        RestaurantId restaurantId = new RestaurantId(UUID.randomUUID());
        final Order order = Order.create(customerId, restaurantId);
        order.addDish(new DishId(UUID.randomUUID()), Money.of(10), 2);

        // Act
        order.place();

        // Assert
        assertThat(order.getOrderStatus()).isEqualTo(OrderStatus.PLACED);
    }

    @Test
    void shouldNotPlaceEmptyOrder() {
        // Arrange
        final CustomerId customerId = new CustomerId(UUID.randomUUID());
        RestaurantId restaurantId = new RestaurantId(UUID.randomUUID());
        final Order order = Order.create(customerId, restaurantId);

        // Act & Assert
        assertThrows(IllegalStateException.class, order::place);
    }

    @Test
    void shouldNotPlaceAlreadyPlacedOrder() {
        // Arrange
        final CustomerId customerId = new CustomerId(UUID.randomUUID());
        RestaurantId restaurantId = new RestaurantId(UUID.randomUUID());
        final Order order = Order.create(customerId, restaurantId);
        order.addDish(new DishId(UUID.randomUUID()), Money.of(10), 1);
        order.place();

        // Act & Assert
        assertThrows(IllegalStateException.class, order::place);
    }

    @Test
    void shouldAcceptConfirmedOrder() {
        // Arrange
        final CustomerId customerId = new CustomerId(UUID.randomUUID());
        RestaurantId restaurantId = new RestaurantId(UUID.randomUUID());
        final Order order = Order.create(customerId, restaurantId);
        order.addDish(new DishId(UUID.randomUUID()), Money.of(10), 1);
        order.place();
        order.confirm();

        // Act
        order.markAccepted();

        // Assert
        assertThat(order.getOrderStatus()).isEqualTo(OrderStatus.ACCEPTED);
    }

    @Test
    void shouldNotAcceptNonConfirmedOrder() {
        // Arrange
        final CustomerId customerId = new CustomerId(UUID.randomUUID());
        RestaurantId restaurantId = new RestaurantId(UUID.randomUUID());
        final Order order = Order.create(customerId, restaurantId);
        order.addDish(new DishId(UUID.randomUUID()), Money.of(10), 1);
        order.place();

        // Act & Assert
        assertThrows(IllegalStateException.class, order::markAccepted);
    }

    @Test
    void shouldRejectConfirmedOrder() {
        // Arrange
        final CustomerId customerId = new CustomerId(UUID.randomUUID());
        RestaurantId restaurantId = new RestaurantId(UUID.randomUUID());
        final Order order = Order.create(customerId, restaurantId);
        order.addDish(new DishId(UUID.randomUUID()), Money.of(10), 1);
        order.place();
        order.confirm();

        // Act
        order.markRejected();

        // Assert
        assertThat(order.getOrderStatus()).isEqualTo(OrderStatus.REJECTED);
    }

    @Test
    void shouldNotRejectNonConfirmedOrder() {
        // Arrange
        final CustomerId customerId = new CustomerId(UUID.randomUUID());
        RestaurantId restaurantId = new RestaurantId(UUID.randomUUID());
        final Order order = Order.create(customerId, restaurantId);
        order.addDish(new DishId(UUID.randomUUID()), Money.of(10), 1);

        // Act & Assert
        assertThrows(IllegalStateException.class, order::markRejected);
    }

    @Test
    void shouldMarkAcceptedOrderAsReady() {
        // Arrange
        final CustomerId customerId = new CustomerId(UUID.randomUUID());
        RestaurantId restaurantId = new RestaurantId(UUID.randomUUID());
        final Order order = Order.create(customerId, restaurantId);
        order.addDish(new DishId(UUID.randomUUID()), Money.of(10), 1);
        order.place();
        order.confirm();
        order.markAccepted();

        // Act
        order.markReadyForPickup();

        // Assert
        assertThat(order.getOrderStatus()).isEqualTo(OrderStatus.READY_FOR_PICKUP);
    }

    @Test
    void shouldNotMarkNonAcceptedOrderAsReady() {
        // Arrange
        final CustomerId customerId = new CustomerId(UUID.randomUUID());
        RestaurantId restaurantId = new RestaurantId(UUID.randomUUID());
        final Order order = Order.create(customerId, restaurantId);
        order.addDish(new DishId(UUID.randomUUID()), Money.of(10), 1);
        order.place();
        order.confirm();

        // Act & Assert
        assertThrows(IllegalStateException.class, order::markReadyForPickup);
    }

    @Test
    void shouldCalculateTotalAmount() {
        // Arrange
        final CustomerId customerId = new CustomerId(UUID.randomUUID());
        RestaurantId restaurantId = new RestaurantId(UUID.randomUUID());
        final Order order = Order.create(customerId, restaurantId);
        order.addDish(new DishId(UUID.randomUUID()), Money.of(10), 2);
        order.addDish(new DishId(UUID.randomUUID()), Money.of(5), 3);

        // Act
        Money total = order.getTotalAmount();

        // Assert
        assertThat(total).isEqualTo(Money.of(35)); // (10*2) + (5*3) = 35
    }
}
