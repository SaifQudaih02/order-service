package be.kdg.sa.backend.domain.order;

public enum OrderStatus {
    DRAFT,
    PLACED,
    CONFIRMED,
    ACCEPTED,
    REJECTED,
    READY_FOR_PICKUP,
    PICKED_UP,
    DELIVERED
}
