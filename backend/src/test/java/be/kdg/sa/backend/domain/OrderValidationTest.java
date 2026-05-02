package be.kdg.sa.backend.domain;

import be.kdg.sa.backend.domain.customer.CustomerId;
import be.kdg.sa.backend.domain.order.DishValidationResult;
import be.kdg.sa.backend.domain.order.Order;
import be.kdg.sa.backend.domain.restaurant.DishId;
import be.kdg.sa.backend.domain.restaurant.OwnerId;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class OrderValidationTest {

    @Test
    void shouldRejectOrderWhenDishNotAvailable() {
        // Arrange
        final CustomerId customerId = new CustomerId(UUID.randomUUID());
        final OwnerId ownerId = new OwnerId(UUID.randomUUID());
        final Order order = Order.create(customerId, ownerId);
        final DishId dishId = new DishId(UUID.randomUUID());
        order.addDish(dishId, Money.of(10), 2);

        // Dish is not available
        var validationResults = List.of(
                new DishValidationResult(dishId, "Pasta Carbonara", false, Money.of(10))
        );

        // Act & Assert
        IllegalStateException exception = assertThrows(
                IllegalStateException.class,
                () -> order.validateAgainstCurrentMenu(validationResults)
        );
        assertThat(exception.getMessage()).contains("Pasta Carbonara");
        assertThat(exception.getMessage()).contains("no longer available");
    }

    @Test
    void shouldRejectOrderWhenPriceHasChanged() {
        // Arrange
        final CustomerId customerId = new CustomerId(UUID.randomUUID());
        final OwnerId ownerId = new OwnerId(UUID.randomUUID());
        final Order order = Order.create(customerId, ownerId);
        final DishId dishId = new DishId(UUID.randomUUID());
        order.addDish(dishId, Money.of(10), 2);

        // Price has changed from €10 to €12
        var validationResults = List.of(
                new DishValidationResult(dishId, "Pizza Margherita", true, Money.of(12))
        );

        // Act & Assert
        IllegalStateException exception = assertThrows(
                IllegalStateException.class,
                () -> order.validateAgainstCurrentMenu(validationResults)
        );
        assertThat(exception.getMessage()).contains("Pizza Margherita");
        assertThat(exception.getMessage()).contains("changed from");
        assertThat(exception.getMessage()).contains("10");
        assertThat(exception.getMessage()).contains("12");
    }

    @Test
    void shouldRejectOrderWhenDishNoLongerExists() {
        // Arrange
        final CustomerId customerId = new CustomerId(UUID.randomUUID());
        final OwnerId ownerId = new OwnerId(UUID.randomUUID());
        final Order order = Order.create(customerId, ownerId);
        final DishId dishId = new DishId(UUID.randomUUID());
        order.addDish(dishId, Money.of(10), 2);

        // Dish not found in validation results
        var validationResults = List.<DishValidationResult>of();

        // Act & Assert
        IllegalStateException exception = assertThrows(
                IllegalStateException.class,
                () -> order.validateAgainstCurrentMenu(validationResults)
        );
        assertThat(exception.getMessage()).contains("no longer exists");
    }

    @Test
    void shouldPlaceOrderWhenAllValidationsPassed() {
        // Arrange
        final CustomerId customerId = new CustomerId(UUID.randomUUID());
        final OwnerId ownerId = new OwnerId(UUID.randomUUID());
        final Order order = Order.create(customerId, ownerId);
        final DishId dishId1 = new DishId(UUID.randomUUID());
        final DishId dishId2 = new DishId(UUID.randomUUID());
        order.addDish(dishId1, Money.of(10), 2);
        order.addDish(dishId2, Money.of(15), 1);

        // All dishes available and prices match
        var validationResults = List.of(
                new DishValidationResult(dishId1, "Pasta", true, Money.of(10)),
                new DishValidationResult(dishId2, "Pizza", true, Money.of(15))
        );

        // Act
        order.validateAgainstCurrentMenu(validationResults);
        order.place();

        // Assert
        assertThat(order.getOrderStatus()).isEqualTo(be.kdg.sa.backend.domain.order.OrderStatus.PLACED);
    }
}
