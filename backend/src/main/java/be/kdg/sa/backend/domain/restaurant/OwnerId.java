package be.kdg.sa.backend.domain.restaurant;

import be.kdg.sa.backend.domain.exceptions.NotFoundException;
import org.jmolecules.ddd.annotation.ValueObject;
import org.springframework.util.Assert;
import java.util.UUID;

@ValueObject
public record OwnerId(UUID id) {
    public OwnerId {
        Assert.notNull(id, "Id can't be null");
    }
    public NotFoundException notFound() {
        return new NotFoundException("Owner [" + id + "] not found");
    }
}
