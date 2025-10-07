package be.kdg.sa.backend.api.menu;

import be.kdg.sa.backend.application.MenuService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;


@RestController
@RequestMapping("/api/menu")
public class MenuController {
    private final MenuService menuService;

    public MenuController(MenuService menuService) {
        this.menuService = menuService;
    }

    @GetMapping("/{id}")
    public ResponseEntity<MenuDto> getRestaurantMenu(@PathVariable UUID id) {
        MenuDto menu = menuService.getMenu(id);
        return ResponseEntity.ok(menu);
    }
}
