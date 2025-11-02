package be.kdg.sa.backend.application;

import be.kdg.sa.backend.domain.restaurant.Menu;
import be.kdg.sa.backend.domain.restaurant.Restaurant;
import be.kdg.sa.backend.infrastructure.restaurant.RestRestaurantClient;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class RestaurantService {

    private final RestRestaurantClient restaurantClient;

    public RestaurantService(RestRestaurantClient restaurantClient) {
        this.restaurantClient = restaurantClient;
    }

    public List<Restaurant> getAllRestaurants() {
        return restaurantClient.getAllRestaurants();
    }
//    public List<Restaurant> getAllOpenRestaurants() {
//        return restaurantClient.getAllOpenRestaurants();
//    }

    public Restaurant getRestaurant(UUID id) {
        return restaurantClient.getRestaurant(id);
    }

    public Optional<Menu> getMenu(UUID menuId) {
        return restaurantClient.getMenu(menuId);
    }

}