package be.kdg.sa.backend.domain;

import org.jmolecules.ddd.annotation.Entity;

@Entity
public class OrderLineItem {
    // we gaan geen orderLineItemId hebben want een Dish is een orderLine
    private DishId dishId;

}
