package be.kdg.sa.backend.domain.restaurant;

import java.math.BigDecimal;
import java.util.UUID;

public record Dish(
        UUID id,
        String name,
        String description,
        BigDecimal price,
        String status,
        boolean inStock
) {
}