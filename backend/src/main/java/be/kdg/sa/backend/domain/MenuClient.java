package be.kdg.sa.backend.domain;

import be.kdg.sa.backend.api.menu.MenuDto;

import java.util.UUID;

public interface MenuClient {
    MenuDto getMenu(UUID menuId);
}
