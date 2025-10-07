package be.kdg.sa.backend.api.restaurant;

import java.util.UUID;

public record RestaurantDto(UUID id, String name, String address, String logoUrl, String typeRestaurant) {
}
