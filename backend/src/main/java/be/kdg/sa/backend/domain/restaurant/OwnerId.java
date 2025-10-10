package be.kdg.sa.backend.domain.restaurant;

import org.springframework.util.Assert;

import java.util.UUID;

public record OwnerId(UUID id) {
    public OwnerId{
        Assert.notNull(id, "id can not be null");
    }
}
