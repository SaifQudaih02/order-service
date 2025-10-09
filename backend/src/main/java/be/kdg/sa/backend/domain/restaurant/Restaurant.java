package be.kdg.sa.backend.domain.restaurant;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import org.jmolecules.ddd.annotation.ValueObject;

import java.util.List;
import java.util.UUID;

@ValueObject
public record Restaurant(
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
