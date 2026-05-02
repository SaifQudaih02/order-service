package be.kdg.sa.backend.application;

import be.kdg.sa.backend.domain.order.Order;
import be.kdg.sa.backend.domain.order.OrderId;
import be.kdg.sa.backend.domain.order.OrderRepository;
import com.stripe.exception.StripeException;
import com.stripe.model.checkout.Session;
import com.stripe.param.checkout.SessionCreateParams;
import org.springframework.beans.factory.annotation.Value;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@Transactional
public class PaymentService {
    private final OrderRepository orderRepository;

    @Value("${frontend.base-url}")
    private String frontendBaseUrl;

    public PaymentService(OrderRepository orderRepository) {
        this.orderRepository = orderRepository;
    }

    public Session createCheckoutSession(OrderId orderId) throws StripeException {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(orderId::notFound);

        long amountInCents = order.getTotalAmount().amount().movePointRight(2).longValue();

        log.info("Creating checkout session for order {} with amount {} cents", orderId, amountInCents);

        SessionCreateParams params = SessionCreateParams.builder()
                .setMode(SessionCreateParams.Mode.PAYMENT)
                .setSuccessUrl(frontendBaseUrl + "/payment/success?session_id={CHECKOUT_SESSION_ID}")
                .setCancelUrl(frontendBaseUrl + "/payment/cancel")
                .addLineItem(
                        SessionCreateParams.LineItem.builder() // line item bevat alles over de price
                                .setPriceData(
                                        SessionCreateParams.LineItem.PriceData.builder()
                                                .setCurrency("eur")
                                                .setUnitAmount(amountInCents)
                                                .setProductData(
                                                        SessionCreateParams.LineItem.PriceData.ProductData.builder()
                                                                .setName("Order #" + orderId.id().toString().substring(0, 10))
                                                                .setDescription("Total order amount")
                                                                .build()
                                                )
                                                .build()
                                )
                                .setQuantity(1L)
                                .build()
                )
                .putMetadata("orderId", orderId.id().toString())
                .putMetadata("customerId", order.getCustomerId().customerId().toString())
                .build();

        Session session = Session.create(params);
        log.info("Created checkout session {} with URL: {}", session.getId(), session.getUrl());

        return session;
    }
}
