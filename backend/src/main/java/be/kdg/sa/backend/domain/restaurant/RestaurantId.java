package be.kdg.sa.backend.domain.restaurant;

import org.jmolecules.ddd.annotation.ValueObject;
import org.springframework.util.Assert;

import java.util.UUID;
@ValueObject
public record RestaurantId(UUID id) {
    public RestaurantId {
        Assert.notNull(id, "id can not be null");
    }
}
