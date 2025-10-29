package be.kdg.sa.backend.api.order.dto;

import be.kdg.sa.backend.api.customer.dto.CustomerDto;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public record CreateOrderDto(
        @NotNull(message = "Owner ID is required")
        UUID ownerId,
        @Valid
        @NotNull(message = "Customer information is required")
        CustomerDto customer
) {}
