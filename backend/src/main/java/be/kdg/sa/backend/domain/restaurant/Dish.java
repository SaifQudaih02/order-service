package be.kdg.sa.backend.domain.restaurant;

import org.jmolecules.ddd.annotation.ValueObject;

import java.math.BigDecimal;
import java.util.UUID;
@ValueObject
public record Dish(
        UUID id,
        String name,
        String description,
        BigDecimal price,
        String status,
        boolean inStock
) {
}