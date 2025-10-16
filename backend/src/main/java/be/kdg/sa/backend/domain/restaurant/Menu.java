package be.kdg.sa.backend.domain.restaurant;

import org.jmolecules.ddd.annotation.ValueObject;

import java.util.List;
import java.util.UUID;
@ValueObject
public record Menu (
        UUID id,
        List<Dish> dishes
){
}
