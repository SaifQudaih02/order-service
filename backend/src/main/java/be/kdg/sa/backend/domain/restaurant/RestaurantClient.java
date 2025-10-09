package be.kdg.sa.backend.domain.restaurant;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface RestaurantClient {
     Optional<Menu> getMenu(UUID id);
     List<Restaurant> getAllRestaurants();
     Restaurant getRestaurant(UUID id);
}
