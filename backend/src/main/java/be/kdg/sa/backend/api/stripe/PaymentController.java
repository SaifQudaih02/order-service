package be.kdg.sa.backend.api.stripe;

import be.kdg.sa.backend.api.stripe.dto.CheckoutSessionResponse;
import be.kdg.sa.backend.application.PaymentService;
import be.kdg.sa.backend.domain.order.OrderId;
import com.stripe.exception.StripeException;
import com.stripe.model.checkout.Session;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

import org.springframework.web.bind.annotation.CrossOrigin;

@Slf4j
@RestController
@RequestMapping("/api/payments")
@CrossOrigin(origins = "http://localhost:5173")
public class PaymentController {
    private final PaymentService paymentService;

    public PaymentController(PaymentService paymentService) {
        this.paymentService = paymentService;
    }

    @PostMapping("/create-checkout-session/{orderId}")
    public ResponseEntity<CheckoutSessionResponse> createCheckoutSession(@PathVariable UUID orderId) {
        try {
            log.info("Creating checkout session for order: {}", orderId);
            Session session = paymentService.createCheckoutSession(new OrderId(orderId));
            
            CheckoutSessionResponse response = new CheckoutSessionResponse(
                session.getId(),
                session.getUrl()
            );
            
            log.info("Checkout session created: {} -> {}", session.getId(), session.getUrl());
            return ResponseEntity.ok(response);
        } catch (StripeException e) {
            log.error("Stripe error: {}", e.getMessage(), e);
            return ResponseEntity.internalServerError().build();
        }
    }

    // success and cancel endpoints can be handled on the frontend
}
