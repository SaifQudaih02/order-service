package be.kdg.sa.backend.domain.order;

import be.kdg.sa.backend.domain.Money;
import be.kdg.sa.backend.domain.customer.CustomerId;
import be.kdg.sa.backend.domain.restaurant.DishId;
import be.kdg.sa.backend.domain.restaurant.RestaurantId;
import lombok.Getter;
import org.jmolecules.ddd.annotation.AggregateRoot;
import org.jmolecules.ddd.annotation.Identity;

import java.util.ArrayList;
import java.util.List;

@Getter
@AggregateRoot
public class Order {

    @Identity
    private OrderId orderId;
    private final RestaurantId ownerId;
    private final CustomerId customerId;
    private final OrderStatus orderStatus;
    private final List<OrderLineItem> lineItems = new ArrayList<>();  // we beschouwen dit als basket

    public Order(OrderId orderId, RestaurantId ownerId, CustomerId customerId, OrderStatus orderStatus) {
        this.orderId = orderId;
        this.ownerId = ownerId;
        this.customerId = customerId;
        this.orderStatus = orderStatus;
    }

    //todo: methode om order te maken! Hebben we de restaurant id nodig om order te maken? "placeOrder" op basis van customer en resturantID
    public static Order placeOrder(final CustomerId customerId, RestaurantId ownerId) {
        return new Order(OrderId.create(), ownerId, customerId, OrderStatus.DRAFT); // voor nu by default draft
    }

    public void addDish(final DishId dishId, final Money price, final int quantity) {
        final var existingLine = lineItems.stream()
                .filter(line -> line.isForProductWithPrice(dishId, price))
                .findFirst();

        existingLine.ifPresentOrElse(
                line -> line.addQuantity(quantity),
                () -> lineItems.add(new OrderLineItem(dishId, price, quantity))
        );
    }

    public List<OrderLineItem> getLineItems() {
        return new ArrayList<>(lineItems);
    }

}
