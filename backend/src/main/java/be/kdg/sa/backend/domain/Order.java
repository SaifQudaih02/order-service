package be.kdg.sa.backend.domain;

import java.util.ArrayList;
import java.util.List;
import org.jmolecules.ddd.annotation.AggregateRoot;


@AggregateRoot
public class Order {

    private OrderId orderId;

    private final CustomerId customerId;
    private List<OrderLineItem> lineItems = new ArrayList<>();  // we beschouwen dit als basket
    private OrderStatus orderStatus;

    public Order(OrderId orderId, CustomerId customerId,  OrderStatus orderStatus) {
        this.orderId = orderId;
        this.customerId = customerId;
        this.orderStatus = orderStatus;
    }

    //get all restaurant
// get restaurant/1/menu
    //order-*orderlines

    // todo: methode om order te maken! Hebben we de restaurant id nodig om order te maken? "placeOrder"

    //todo:  addDish to the "Basket" OrderLineItem






}
