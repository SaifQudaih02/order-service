package be.kdg.sa.backend.infrastructure.restaurant;

import be.kdg.sa.backend.domain.Money;
import be.kdg.sa.backend.domain.order.OrderId;
import be.kdg.sa.backend.domain.restaurant.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpStatusCodeException;
import org.springframework.web.client.RestClient;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Component
public class RestRestaurantClient implements RestaurantClient {

    // deze Client moet Dto terug geven en geen Domain objecten
    private final static Logger LOGGER = LoggerFactory.getLogger(RestRestaurantClient.class);

    private final RestClient restClient;

    public RestRestaurantClient(@Qualifier("restaurantApiClient") RestClient restClient1) {
        this.restClient = restClient1;
    }

    @Override
    public List<Restaurant> getAllRestaurants() {
        try {
            final List<RestaurantDto> restaurants = restClient
                    .get()
                    .uri("/api/restaurants")
                    .retrieve()
                    .body(new org.springframework.core.ParameterizedTypeReference<List<RestaurantDto>>() {
                    });

            return restaurants != null ?
                    restaurants.stream()
                            .map(this::mapToRestaurant)
                            .toList() :
                    List.of();

        } catch (final HttpStatusCodeException e) {
            LOGGER.warn("Could not retrieve restaurants", e);
            return List.of();
        }
    }

//    @Override
//    public List<Restaurant> getAllOpenRestaurants() {
//        try {
//            final List<RestaurantDto> restaurants = restClient
//                    .get()
//                    .uri("/api/restaurants/open")
//                    .retrieve()
//                    .body(new org.springframework.core.ParameterizedTypeReference<List<RestaurantDto>>() {
//                    });
//
//            return restaurants != null ?
//                    restaurants.stream()
//                            .map(this::mapToRestaurant)
//                            .toList() :
//                    List.of();
//
//        } catch (final HttpStatusCodeException e) {
//            LOGGER.warn("Could not retrieve restaurants", e);
//            return List.of();
//        }
//    }

    @Override
    public Optional<Menu> getMenu(UUID menuId) {
        try {
            final MenuResponse response = restClient
                    .get()
                    .uri("/api/menus/" + menuId.toString())
                    .retrieve()
                    .body(MenuResponse.class);

            return Optional.ofNullable(response)
                    .map(this::mapToMenu);
        } catch (final HttpStatusCodeException e) {
            LOGGER.warn("Could not retrieve menu for id {}", menuId, e);
            return Optional.empty();
        }
    }

    @Override
    public Restaurant getRestaurant(UUID id) {
        try {
            final RestaurantDto response = restClient
                    .get()
                    .uri("/api/restaurants/" + id.toString())
                    .retrieve()
                    .body(RestaurantDto.class);

            return mapToRestaurant(response);

        } catch (final HttpStatusCodeException e) {
            LOGGER.warn("Could not retrieve restaurant with id {}", id, e);
            return null;
        }
    }

    private Restaurant mapToRestaurant(RestaurantDto dto) {
        List<Restaurant.OpeningHoursDto> openingHours = dto.openingHours() != null ?
                dto.openingHours().stream()
                        .map(oh -> new Restaurant.OpeningHoursDto(oh.day(), oh.openAt(), oh.closeAt()))
                        .toList() :
                List.of();

        return new Restaurant(
                dto.id(),
                dto.name(),
                dto.address(),
                dto.logoUrl(),
                dto.typeRestaurant(),
                openingHours
        );
    }

    private Menu mapToMenu(MenuResponse response) {
        List<Dish> dishes = response.dishes() != null ?
                response.dishes() :
                List.of();
        return new Menu(
                response.id(),
                dishes
        );

    }

    @Override
    public Optional<Money> getPrice(final OwnerId ownerId, final DishId dishId) {
        try {
            final DishResponse response = restClient
                    .get()
                    .uri("/api/menus/" + ownerId.id() + "/dishes/" + dishId.id())
                    .retrieve()
                    .body(DishResponse.class);

            return Optional.ofNullable(response)
                    .map(DishResponse::price)
                    .map(Money::new);

        } catch (final HttpStatusCodeException e) {
            LOGGER.warn("Could not retrieve price for dish {} of owner {}", dishId, ownerId, e);
            return Optional.empty();
        }
    }

    public record RestaurantDto(
            UUID id,
            String name,
            String address,
            String logoUrl,
            String typeRestaurant,
            List<OpeningHoursDto> openingHours
    ) {
        public record OpeningHoursDto(
                String day,
                String openAt,
                String closeAt
        ) {
        }
    }

    public record MenuResponse(
            UUID id,
            List<Dish> dishes
    ) {
    }

    private record DishResponse(
            UUID id,
            String name,
            String description,
            BigDecimal price,
            String status,
            boolean inStock
    ) {
    }
}



