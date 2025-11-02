package be.kdg.sa.backend.domain.order;

import be.kdg.sa.backend.domain.Money;
import be.kdg.sa.backend.domain.restaurant.DishId;
import org.jmolecules.ddd.annotation.ValueObject;

@ValueObject
public record DishValidationResult(
        DishId dishId,
        String dishName,
        boolean isAvailable,
        Money currentPrice
) {
}
