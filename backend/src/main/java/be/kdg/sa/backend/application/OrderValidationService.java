package be.kdg.sa.backend.application;

import be.kdg.sa.backend.domain.Money;
import be.kdg.sa.backend.domain.order.DishValidationResult;
import be.kdg.sa.backend.domain.order.Order;
import be.kdg.sa.backend.domain.restaurant.Dish;
import be.kdg.sa.backend.domain.restaurant.DishId;
import be.kdg.sa.backend.domain.restaurant.Menu;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
@Service
public class OrderValidationService {
    private final RestaurantService restaurantService;

    public OrderValidationService(RestaurantService restaurantService) {
        this.restaurantService = restaurantService;
    }

    public List<DishValidationResult> validateOrderDishes(Order order) {
        log.info("Fetching current menu state for order {}", order.getOrderId());

        Menu menu = restaurantService.getMenu(order.getOwnerId().id())
                .orElseThrow(() -> new IllegalStateException(
                        "Restaurant menu not found for owner " + order.getOwnerId().id()));
        
        log.info("Found menu with {} dishes", menu.dishes().size());
        
        Map<DishId, Dish> dishMap = menu.dishes().stream()
                .collect(Collectors.toMap(
                        dish -> new DishId(dish.id()),
                        dish -> dish
                ));

        List<DishValidationResult> results = new ArrayList<>();
        
        // Just map current menu state - no validation logic here
        for (var lineItem : order.getLineItems()) {
            Dish currentDish = dishMap.get(lineItem.getDishId());
            
            if (currentDish == null) {
                log.warn("Dish {} not found in current menu", lineItem.getDishId());
                results.add(new DishValidationResult(
                        lineItem.getDishId(),
                        "Unknown Dish",
                        false,
                        Money.ZERO
                ));
            } else {
                results.add(new DishValidationResult(
                        lineItem.getDishId(),
                        currentDish.name(),
                        currentDish.inStock(),
                        new Money(currentDish.price())
                ));
            }
        }

        log.info("Current menu state fetched: {} dishes", results.size());
        return results;
    }
}