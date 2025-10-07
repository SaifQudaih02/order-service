package be.kdg.sa.backend.api.menu;

import java.util.List;
import java.util.UUID;

public record MenuDto(
        UUID id,
        List<DishDto> dishes
) {
}