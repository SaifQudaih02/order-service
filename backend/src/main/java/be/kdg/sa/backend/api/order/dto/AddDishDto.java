package be.kdg.sa.backend.api.order.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public record AddDishDto(
        UUID ownerId,
        @NotNull UUID dishId,
        @Min(0) int quantity
) {
}
