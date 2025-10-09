package be.kdg.sa.backend.infrastructure.restaurant;

import be.kdg.sa.backend.domain.restaurant.Dish;
import be.kdg.sa.backend.domain.restaurant.Menu;
import be.kdg.sa.backend.domain.restaurant.Restaurant;
import be.kdg.sa.backend.domain.restaurant.RestaurantClient;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpStatusCodeException;
import org.springframework.web.client.RestClient;


import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Component
public class RestRestaurantClient implements RestaurantClient {

    // todo: deze moet Dto terug geven en geen Domain objecten
    private final static Logger LOGGER = LoggerFactory.getLogger(RestRestaurantClient.class);

    private final RestClient restClient;

    public RestRestaurantClient(@Value("restaurantApiClient")final RestClient restClient, RestClient restClient1) {
        this.restClient = restClient1;
    }

    @Override
    public List<Restaurant> getAllRestaurants() {
        return null;
    }
    @Override
    public Optional<Menu> getMenu(UUID menuId) {
        try{
            final RestaurantResponse response = restClient
                    .get()
                    .uri("/" + menuId.toString())
                    .retrieve()
                    .body(RestaurantResponse.class);

            return Optional.ofNullable(response)
                    .map(RestaurantResponse::);
        } catch (final HttpStatusCodeException e) {
            LOGGER.warn("Could not retrieve price for product {}", menuId , e);
            return Optional.empty();
        }
    }



    @Override
    public Restaurant getRestaurant(UUID id) {
        return null;
    }

    public record RestaurantResponse(
            UUID id,
            List<Dish> dishes) {
    }
}



