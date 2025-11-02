package be.kdg.sa.backend.domain.order;

import be.kdg.sa.backend.domain.Money;
import be.kdg.sa.backend.domain.customer.CustomerId;
import be.kdg.sa.backend.domain.restaurant.DishId;
import be.kdg.sa.backend.domain.restaurant.OwnerId;
import lombok.Getter;
import org.jmolecules.ddd.annotation.AggregateRoot;
import org.jmolecules.ddd.annotation.Identity;
import java.util.ArrayList;
import java.util.List;

@Getter
@AggregateRoot
public class Order {

    public static final int MAX_ORDER_LINES = 10;
    @Identity
    private OrderId orderId;
    private final OwnerId ownerId;
    private final CustomerId customerId;
    private OrderStatus orderStatus;
    private String rejectionReason;
    private final List<OrderLineItem> lineItems = new ArrayList<>();  // we beschouwen dit als basket

    public Order(OrderId orderId, OwnerId ownerId, CustomerId customerId, OrderStatus orderStatus) {
        this.orderId = orderId;
        this.ownerId = ownerId;
        this.customerId = customerId;
        this.orderStatus = orderStatus;
    }
    public static Order create(final CustomerId customerId, OwnerId ownerId) {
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

    public void validateAgainstCurrentMenu(List<DishValidationResult> currentMenuState) {
        // Domain validation: check each line item against current menu
        for (OrderLineItem lineItem : lineItems) {
            DishValidationResult currentDish = currentMenuState.stream()
                    .filter(r -> r.dishId().equals(lineItem.getDishId()))
                    .findFirst()
                    .orElseThrow(() -> new IllegalStateException(
                            "Dish with ID " + lineItem.getDishId().id() + " no longer exists in the menu"));

            if (!currentDish.isAvailable()) {
                throw new IllegalStateException(
                        "Dish '" + currentDish.dishName() + "' is no longer available");
            }

            if (!currentDish.currentPrice().equals(lineItem.getUnitPrice())) {
                throw new IllegalStateException(
                        "Price for '" + currentDish.dishName() + "' has changed from €" + 
                        lineItem.getUnitPrice().amount() + " to €" + currentDish.currentPrice().amount());
            }
        }
    }

    public void place() {
        if (orderStatus != OrderStatus.DRAFT) {
            throw new IllegalStateException("Order can only be placed when in DRAFT state, current state: " + orderStatus);
        }
        if (lineItems.isEmpty()) {
            throw new IllegalStateException("Cannot place an order with no products");
        }
        orderStatus = OrderStatus.PLACED;
    }

    public void confirm() {
        if (orderStatus != OrderStatus.PLACED) {
            throw new IllegalStateException("Order cannot be confirmed in state " + orderStatus);
        }
        if (lineItems.isEmpty()) {
            throw new IllegalStateException("This order has no products");
        }
        if (lineItems.size() > MAX_ORDER_LINES) {
            throw new IllegalStateException("This order is too large");
        }
        orderStatus = OrderStatus.CONFIRMED;
    }

    public void markAccepted() {
        if (orderStatus != OrderStatus.CONFIRMED) {
            throw new IllegalStateException("Order can only be accepted when confirmed, current: " + orderStatus);
        }
        orderStatus = OrderStatus.ACCEPTED;
    }

    public void markRejected(String reason) {
        if (orderStatus != OrderStatus.CONFIRMED) {
            throw new IllegalStateException("Order can only be rejected when confirmed, current: " + orderStatus);
        }
        this.orderStatus = OrderStatus.REJECTED;
        this.rejectionReason = reason;
    }

    public void markReadyForPickup() {
        if (orderStatus != OrderStatus.ACCEPTED) {
            throw new IllegalStateException("Order can only be marked ready when accepted, current: " + orderStatus);
        }
        orderStatus = OrderStatus.READY_FOR_PICKUP;
    }
    public void markAsPickup() {
        orderStatus = OrderStatus.PICKED_UP;
    }
    public void markAsDelivered() {
        orderStatus = OrderStatus.DELIVERED;
    }

    public List<OrderLineItem> getLineItems() {
        return new ArrayList<>(lineItems);
    }

    public Money getTotalAmount() {
        return lineItems.stream()
                .map(OrderLineItem::getTotalPrice)
                .reduce(Money.ZERO, Money::add);
    }

}
