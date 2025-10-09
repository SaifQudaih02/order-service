package be.kdg.sa.backend.application;

import be.kdg.sa.backend.api.menu.MenuDto;
import be.kdg.sa.backend.domain.MenuClient;
import org.springframework.stereotype.Service;


import java.util.UUID;

@Service
public class MenuService {
    private final MenuClient menuClient;

    public MenuService(MenuClient menuClient) {
        this.menuClient = menuClient;
    }

    public MenuDto getMenu(UUID menuId) {
        return menuClient.getMenu(menuId);
    }

}
