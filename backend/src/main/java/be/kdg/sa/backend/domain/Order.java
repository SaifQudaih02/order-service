package be.kdg.sa.backend.domain;

import java.util.List;
import org.jmolecules.ddd.annotation.AggregateRoot;


@AggregateRoot
public class Order {

    private OrderId orderId;
    private List<OrderLineItem> baskets;
    private OrderStatus orderStatus;

//get all restaurant
// get restaurant/1/menu
    //order-*orderlines


}
