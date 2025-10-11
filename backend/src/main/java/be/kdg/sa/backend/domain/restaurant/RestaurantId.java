package be.kdg.sa.backend.domain.restaurant;

import org.springframework.util.Assert;

import java.util.UUID;

public record RestaurantId(UUID id) {
    public RestaurantId {
        Assert.notNull(id, "id can not be null");
    }
}
