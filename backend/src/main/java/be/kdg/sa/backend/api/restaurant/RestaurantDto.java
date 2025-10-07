package be.kdg.sa.backend.api.restaurant;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.List;
import java.util.UUID;

@JsonIgnoreProperties(ignoreUnknown = true)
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
    ) {}
}
