package be.kdg.sa.backend.domain.restaurant;

import be.kdg.sa.backend.domain.exceptions.NotFoundException;
import org.jmolecules.ddd.annotation.ValueObject;
import org.springframework.util.Assert;

import java.util.UUID;
@ValueObject
public record DishId(UUID id) {
    public DishId{
        Assert.notNull(id, "id should not be null");
    }

    public static DishId create(){
        return new DishId( UUID.randomUUID());
    }

    public NotFoundException notFound() {
        return new NotFoundException("Dish [" + id + "] not found");
    }
}
