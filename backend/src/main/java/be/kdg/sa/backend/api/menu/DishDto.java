package be.kdg.sa.backend.api.menu;

import java.math.BigDecimal;
import java.util.UUID;

public record DishDto(
        UUID id,
        String name,
        String description,
        BigDecimal price,
        String status,  // String instead of enum to avoid dependency on Restaurant Service enums
        boolean inStock
) {
}