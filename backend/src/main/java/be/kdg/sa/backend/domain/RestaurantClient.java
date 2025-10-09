package be.kdg.sa.backend.domain;

import be.kdg.sa.backend.domain.restaurant.Menu;
import be.kdg.sa.backend.domain.restaurant.Restaurant;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.List;
import java.util.UUID;
//
//@Service
public class RestaurantClient {

    @Value("${restaurant.service.base-url:http://localhost:8080}")
    private String restaurantServiceUrl;

    private final HttpClient httpClient = HttpClient.newHttpClient();
    private final ObjectMapper objectMapper = new ObjectMapper();

    public List<Restaurant> getAllRestaurants() {
        try {
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(restaurantServiceUrl + "/api/restaurants"))
                    .header("Content-Type", "application/json")
                    .GET()
                    .build();

            HttpResponse<String> response = httpClient.send(request,
                    HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() == 200) {
                return objectMapper.readValue(response.body(),
                        new TypeReference<List<Restaurant>>() {});
            } else {
                throw new RuntimeException("Failed to fetch restaurants. Status: " +
                        response.statusCode() + ", Body: " + response.body());
            }
        } catch (Exception e) {
            throw new RuntimeException("Error calling restaurant service for all restaurants", e);
        }
    }

    public Restaurant getRestaurant(UUID id) {
        try {
            String url = restaurantServiceUrl + "/api/restaurants/" + id;


            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(url))
                    .header("Content-Type", "application/json")
                    .GET()
                    .build();

            HttpResponse<String> response = httpClient.send(request,
                    HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() == 200) {
                return objectMapper.readValue(response.body(), Restaurant.class);
            } else if (response.statusCode() == 404) {
                throw new RuntimeException("Restaurant with id " + id + " not found");
            } else {
                throw new RuntimeException("Failed to fetch restaurant. Status: " +
                        response.statusCode() + ", Body: " + response.body());
            }
        } catch (Exception e) {
            System.err.println("Error calling restaurant service for restaurant " + id + ": " + e.getMessage());
            e.printStackTrace();
            throw new RuntimeException("Error calling restaurant service for restaurant " + id, e);
        }
    }

    public Menu getMenu(UUID menuId) {
        try {
            String url = restaurantServiceUrl + "/api/menus/" + menuId;

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(url))
                    .header("Content-Type", "application/json")
                    .GET()
                    .build();

            HttpResponse<String> response = httpClient.send(request,
                    HttpResponse.BodyHandlers.ofString());



            if (response.statusCode() == 200) {
                return objectMapper.readValue(response.body(), Menu.class);
            } else if (response.statusCode() == 404) {
                throw new RuntimeException("Menu for restaurant " + menuId + " not found");
            } else {
                throw new RuntimeException("Failed to fetch menu. Status: " +
                        response.statusCode() + ", Body: " + response.body());
            }
        } catch (Exception e) {
            System.err.println("Error calling restaurant service for menu " + menuId + ": " + e.getMessage());
            e.printStackTrace();
            throw new RuntimeException("Error calling restaurant service for menu " + menuId, e);
        }
    }

}
