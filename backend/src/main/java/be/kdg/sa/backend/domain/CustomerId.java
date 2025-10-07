package be.kdg.sa.backend.domain;

import be.kdg.sa.backend.NotFoundException;
import org.springframework.util.Assert;

import java.util.UUID;

public record CustomerId(UUID id) {

    public CustomerId {
        Assert.notNull(id, "Id can't be null");
    }

    public NotFoundException notFound() {
        return new NotFoundException("Customer [" + id + "] not found");
    }

    public static CustomerId create() {
        return new CustomerId(UUID.randomUUID());
    }
}
