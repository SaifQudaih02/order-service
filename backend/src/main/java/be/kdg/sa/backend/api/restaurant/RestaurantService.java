package be.kdg.sa.backend.api.restaurant;

import be.kdg.sa.backend.application.RestaurantClient;
import be.kdg.sa.backend.api.menu.MenuDto;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
public class RestaurantService {
    
    private final RestaurantClient restaurantClient;

    public RestaurantService(RestaurantClient restaurantClient) {
        this.restaurantClient = restaurantClient;
    }

    public List<RestaurantDto> getAllRestaurants() {
        return restaurantClient.getAllRestaurants();
    }

    public RestaurantDto getRestaurant(UUID id) {
        return restaurantClient.getRestaurant(id);
    }

    public MenuDto getRestaurantMenu(UUID restaurantId) {
        return restaurantClient.getRestaurantMenu(restaurantId);
    }
}