package be.kdg.sa.backend.infrastructure.restaurant;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;

@Configuration
class RestaurantRepositoryConfig {
    @Bean("restaurantApiClient")
    RestClient restaurantRepositoryTemplate(@Value("${restaurant.service.base-url}") final String url) {
        return RestClient.create(url);
    }
}