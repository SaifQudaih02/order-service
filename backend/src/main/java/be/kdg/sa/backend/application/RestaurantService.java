package be.kdg.sa.backend.application;

import be.kdg.sa.backend.api.restaurant.RestaurantDto;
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

}