package be.kdg.sa.backend.api.stripe;

import be.kdg.sa.backend.application.OrderService;
import be.kdg.sa.backend.domain.order.OrderId;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@Slf4j
@RestController
@RequestMapping("/api/payments/webhook")
public class StripeWebhookController {
    
    private final OrderService orderService;
    private final ObjectMapper objectMapper = new ObjectMapper();

    public StripeWebhookController(OrderService orderService) {
        this.orderService = orderService;
    }

    @PostMapping
    public ResponseEntity<String> handleWebhook(@RequestBody String payload) {
        
        try {
            JsonNode eventJson = objectMapper.readTree(payload);
            String eventType = eventJson.get("type").asText();
            
            log.info("Received Stripe webhook event: {}", eventType);

            if ("checkout.session.completed".equals(eventType)) {
                JsonNode dataNode = eventJson.get("data").get("object");
                
                // Extract orderId from metadata
                JsonNode metadataNode = dataNode.get("metadata");
                if (metadataNode != null && metadataNode.has("orderId")) {
                    String orderIdString = metadataNode.get("orderId").asText();
                    String sessionId = dataNode.get("id").asText();
                    
                    handleSuccessfulPayment(sessionId, orderIdString);
                }
            }

            return ResponseEntity.ok("Webhook received");
            
        } catch (Exception e) {
            log.error("Error processing webhook: {}", e.getMessage(), e);
            return ResponseEntity.badRequest().body("Error processing webhook");
        }
    }

    private void handleSuccessfulPayment(String sessionId, String orderIdString) {
        try {
            UUID orderIdUuid = UUID.fromString(orderIdString);
            OrderId orderId = new OrderId(orderIdUuid);
            
            log.info("Payment successful for session {} - Order: {}", sessionId, orderId);
            
            // Confirm order (PLACED -> CONFIRMED)
            orderService.confirm(orderId);
            
            log.info("Order {} confirmed after successful payment", orderId);
            
        } catch (Exception e) {
            log.error("Error confirming order after payment: {}", e.getMessage(), e);
        }
    }
}
