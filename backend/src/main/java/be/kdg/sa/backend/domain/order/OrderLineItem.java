package be.kdg.sa.backend.domain.order;

import be.kdg.sa.backend.domain.Money;
import be.kdg.sa.backend.domain.restaurant.DishId;
import org.jmolecules.ddd.annotation.Entity;


@Entity
public class OrderLineItem {
    private final DishId dishId;
    private final Money unitPrice;
    private int quantity;

    public OrderLineItem(final DishId dishId, final Money price, final int quantity) {
        this.dishId = dishId;
        this.unitPrice = price;
        this.quantity = quantity;
    }

    public DishId getDishId() {
        return dishId;
    }

    public Money getUnitPrice() {
        return unitPrice;
    }


    public int getQuantity() {
        return quantity;
    }

    public void addQuantity(final int quantity) {
        validateQuantityMustBeLargerThanZero(quantity);
        this.quantity += quantity;
    }

    public Money getTotalPrice() {
        return unitPrice.multiply(quantity);
    }

    public boolean isForProductWithPrice(DishId dishId, Money price) {
        return this.dishId.equals(dishId) && this.unitPrice.equals(price);
    }

    private static void validateQuantityMustBeLargerThanZero(final int quantity) {
        if (quantity <= 0) {
            throw new IllegalArgumentException("Quantity must be > 0");
        }
    }
}
