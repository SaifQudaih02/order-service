package be.kdg.sa.backend.api.stripe;

import be.kdg.sa.backend.api.stripe.dto.PaymentIntentResponse;
import be.kdg.sa.backend.application.PaymentService;
import be.kdg.sa.backend.domain.order.OrderId;
import com.stripe.exception.StripeException;
import com.stripe.model.PaymentIntent;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@Slf4j
@RestController
@RequestMapping("/api/payments")
public class PaymentController {
    private final PaymentService paymentService;

    public PaymentController(PaymentService paymentService) {
        this.paymentService = paymentService;
    }

    @PostMapping("/create-payment-intent/{orderId}")
    public ResponseEntity<PaymentIntentResponse> createPaymentIntent(@PathVariable UUID orderId) {
        try {
            PaymentIntent paymentIntent = paymentService.createPaymentIntent(new OrderId(orderId));
            
            PaymentIntentResponse response = new PaymentIntentResponse(
                paymentIntent.getClientSecret(),
                paymentIntent.getId(),
                paymentIntent.getAmount(),
                paymentIntent.getCurrency()
            );
            
            return ResponseEntity.ok(response);
        } catch (StripeException e) {
            log.error("Stripe error: {}", e.getMessage());
            return ResponseEntity.internalServerError().build();
        }
    }

    @GetMapping("/status/{paymentIntentId}")
    public ResponseEntity<String> getPaymentStatus(@PathVariable String paymentIntentId) {
        try {
            PaymentIntent paymentIntent = paymentService.confirmPayment(paymentIntentId);
            return ResponseEntity.ok(paymentIntent.getStatus());
        } catch (StripeException e) {
            log.error("Stripe error: {}", e.getMessage());
            return ResponseEntity.internalServerError().build();
        }
    }
}
