package be.kdg.sa.backend.api.order.dto;

import be.kdg.sa.backend.api.customer.dto.CustomerDto;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import org.jmolecules.ddd.annotation.ValueObject;

import java.util.UUID;

@ValueObject
public record CreateOrderDto(
        @NotNull(message = "Owner ID is required")
        UUID ownerId,
        @Valid
        @NotNull(message = "Customer information is required")
        CustomerDto customer
) {}
