package be.kdg.sa.backend.api.restaurant;

import be.kdg.sa.backend.application.RestaurantService;
import be.kdg.sa.backend.domain.restaurant.Menu;
import be.kdg.sa.backend.domain.restaurant.Restaurant;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@RestController
@RequestMapping("/api/restaurants")
public class RestaurantController {

    private final RestaurantService restaurantService;

    public RestaurantController(RestaurantService restaurantService) {
        this.restaurantService = restaurantService;
    }

    @GetMapping
    public ResponseEntity<List<Restaurant>> getAllRestaurants() {
        List<Restaurant> restaurants = restaurantService.getAllRestaurants();
        return ResponseEntity.ok(restaurants);
    }
    @GetMapping("/open")
    public ResponseEntity<List<Restaurant>> getAllOpenRestaurants() {
        List<Restaurant> restaurants = restaurantService.getAllOpenRestaurants();
        return ResponseEntity.ok(restaurants);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Restaurant> getRestaurant(@PathVariable UUID id) {
        Restaurant restaurant = restaurantService.getRestaurant(id);
        return ResponseEntity.ok(restaurant);
    }

    @GetMapping("/{id}/menu")
    public ResponseEntity<Optional<Menu>> getRestaurantMenu(@PathVariable UUID id) {
        Optional<Menu> menu = restaurantService.getMenu(id);
        return ResponseEntity.ok(menu);
    }


}

