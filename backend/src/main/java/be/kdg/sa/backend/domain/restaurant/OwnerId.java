package be.kdg.sa.backend.domain.restaurant;

import org.jmolecules.ddd.annotation.ValueObject;
import org.springframework.util.Assert;

import java.util.UUID;
@ValueObject
public record OwnerId(UUID id) {
    public OwnerId {
        Assert.notNull(id, "id can not be null");
    }
}
