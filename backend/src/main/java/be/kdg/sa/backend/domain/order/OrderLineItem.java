package be.kdg.sa.backend.domain.order;

import be.kdg.sa.backend.domain.Money;
import be.kdg.sa.backend.domain.restaurant.DishId;
import org.jmolecules.ddd.annotation.Entity;
import org.springframework.util.Assert;

import java.math.BigDecimal;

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
}
