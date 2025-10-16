package be.kdg.sa.backend.domain.order;

import be.kdg.sa.backend.domain.exceptions.NotFoundException;
import org.jmolecules.ddd.annotation.ValueObject;
import org.springframework.util.Assert;

import java.util.UUID;
@ValueObject
public record OrderId(UUID id) {
    public OrderId{
        Assert.notNull(id, "id must not be null");
    }

    public static OrderId create(){
        return new OrderId(UUID.randomUUID());
    }

    public NotFoundException notFound() {
        return new NotFoundException("Order [" + id + "] not found");
    }
}
