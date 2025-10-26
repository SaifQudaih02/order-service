package be.kdg.sa.backend.application;

import be.kdg.sa.backend.domain.order.Order;
import be.kdg.sa.backend.domain.order.OrderId;
import be.kdg.sa.backend.domain.order.OrderRepository;
import com.stripe.exception.StripeException;
import com.stripe.model.PaymentIntent;
import com.stripe.param.PaymentIntentCreateParams;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@Transactional
public class PaymentService {
    private final OrderRepository orderRepository;

    public PaymentService(OrderRepository orderRepository) {
        this.orderRepository = orderRepository;
    }

    public PaymentIntent createPaymentIntent(OrderId orderId) throws StripeException {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(orderId::notFound);

        // Convert to cents (Stripe uses smallest currency unit)
        long amountInCents = order.getTotalAmount().amount().movePointRight(2).longValue();

        PaymentIntentCreateParams params = PaymentIntentCreateParams.builder()
                .setAmount(amountInCents)
                .setCurrency("eur")
                .setAutomaticPaymentMethods( // Hiermee kan Stripe automatisch alle beschikbare betaalmethoden voor de regio activeren
                        PaymentIntentCreateParams.AutomaticPaymentMethods.builder()
                                .setEnabled(true)
                                .build()
                )
                .putMetadata("orderId", orderId.id().toString())
                .putMetadata("customerId", order.getCustomerId().customerId().toString()) //orderId en customerId zijn opgeslagen in de PaymentIntent.
                .build();

        PaymentIntent paymentIntent = PaymentIntent.create(params);
        log.info("Created payment intent {} for order {}", paymentIntent.getId(), orderId);
        
        return paymentIntent;
    }

    public PaymentIntent confirmPayment(String paymentIntentId) throws StripeException {
        PaymentIntent paymentIntent = PaymentIntent.retrieve(paymentIntentId);
        log.info("Payment intent {} status: {}", paymentIntentId, paymentIntent.getStatus());
        return paymentIntent;
    }
}
