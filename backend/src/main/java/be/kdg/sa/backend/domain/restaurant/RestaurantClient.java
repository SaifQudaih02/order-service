package be.kdg.sa.backend.domain.restaurant;

import be.kdg.sa.backend.domain.Money;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface RestaurantClient {
     Optional<Menu> getMenu(UUID id);
     List<Restaurant> getAllRestaurants();
//    List<Restaurant> getAllOpenRestaurants();
     Restaurant getRestaurant(UUID id);

     Optional<Money>getPrice(OwnerId ownerId, DishId dishId);
}
