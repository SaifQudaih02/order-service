package be.kdg.sa.backend.application;

import be.kdg.sa.backend.api.restaurant.RestaurantDto;
import be.kdg.sa.backend.api.menu.MenuDto;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.jmolecules.ddd.annotation.Service;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.List;
import java.util.UUID;

@Service
@Component
public class RestaurantClient {
    
    @Value("${restaurant.service.base-url:http://localhost:8080}")
    private String restaurantServiceUrl;

    private final HttpClient httpClient = HttpClient.newHttpClient();
    private final ObjectMapper objectMapper = new ObjectMapper();

    public List<RestaurantDto> getAllRestaurants() {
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
                        new TypeReference<List<RestaurantDto>>() {});
            } else {
                throw new RuntimeException("Failed to fetch restaurants. Status: " + 
                        response.statusCode() + ", Body: " + response.body());
            }
        } catch (Exception e) {
            throw new RuntimeException("Error calling restaurant service for all restaurants", e);
        }
    }

    public RestaurantDto getRestaurant(UUID id) {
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
                return objectMapper.readValue(response.body(), RestaurantDto.class);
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

    public MenuDto getRestaurantMenu(UUID restaurantId) {
        try {
            String url = restaurantServiceUrl + "/api/menus/" + restaurantId;
            System.out.println("Making menu request to: " + url); // Debug logging
            
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(url))
                    .header("Content-Type", "application/json")
                    .GET()
                    .build();

            HttpResponse<String> response = httpClient.send(request, 
                    HttpResponse.BodyHandlers.ofString());
            
            System.out.println("Menu response status: " + response.statusCode()); // Debug logging
            System.out.println("Menu response body: " + response.body()); // Debug logging

            if (response.statusCode() == 200) {
                return objectMapper.readValue(response.body(), MenuDto.class);
            } else if (response.statusCode() == 404) {
                throw new RuntimeException("Menu for restaurant " + restaurantId + " not found");
            } else {
                throw new RuntimeException("Failed to fetch menu. Status: " + 
                        response.statusCode() + ", Body: " + response.body());
            }
        } catch (Exception e) {
            System.err.println("Error calling restaurant service for menu " + restaurantId + ": " + e.getMessage());
            e.printStackTrace();
            throw new RuntimeException("Error calling restaurant service for menu " + restaurantId, e);
        }
    }
}
