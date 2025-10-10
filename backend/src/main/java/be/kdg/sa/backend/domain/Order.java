package be.kdg.sa.backend.domain;

import java.util.ArrayList;
import java.util.List;
import org.jmolecules.ddd.annotation.AggregateRoot;


@AggregateRoot
public class Order {

    private OrderId orderId;
    private OwnerId ownerId;

    private final CustomerId customerId;
    private List<OrderLineItem> lineItems = new ArrayList<>();  // we beschouwen dit als basket
    private OrderStatus orderStatus;

    public Order(OrderId orderId, OwnerId ownerId, CustomerId customerId, OrderStatus orderStatus) {
        this.orderId = orderId;
        this.ownerId = ownerId;
        this.customerId = customerId;
        this.orderStatus = orderStatus;
    }

    //get all restaurant
// get restaurant/1/menu
    //order-*orderlines

    // todo: methode om order te maken! Hebben we de restaurant id nodig om order te maken? "placeOrder" op basis van customer en resturantID
    public static Order placeOrder(final CustomerId customerId , OwnerId ownerId , OrderStatus orderStatus ){
        return new Order(OrderId.create() , ownerId, customerId, OrderStatus.AMMMMMM);
    }

    //todo:  addDish to the "Basket" OrderLineItem






}
