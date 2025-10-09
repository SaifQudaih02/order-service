package be.kdg.sa.backend.domain.restaurant;

import java.util.List;
import java.util.UUID;

public record Menu (
        UUID id,
        List<Dish> dishes
){
}
