package be.kdg.sa.backend.domain;

import be.kdg.sa.backend.api.menu.MenuDto;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Service;
import org.springframework.beans.factory.annotation.Value;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.UUID;

@Service
public class RestMenuClient implements MenuClient {
    @Value("${restaurant.service.base-url:http://localhost:8080}")
    private String menuServiceUrl;

    private final HttpClient httpClient = HttpClient.newHttpClient();
    private final ObjectMapper objectMapper = new ObjectMapper();


    @Override public MenuDto getMenu(UUID menuId) {
        try {
            String url = menuServiceUrl + "/api/menus/" + menuId;

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(url))
                    .header("Content-Type", "application/json")
                    .GET()
                    .build();

            HttpResponse<String> response = httpClient.send(request,
                    HttpResponse.BodyHandlers.ofString());



            if (response.statusCode() == 200) {
                return objectMapper.readValue(response.body(), MenuDto.class);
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
