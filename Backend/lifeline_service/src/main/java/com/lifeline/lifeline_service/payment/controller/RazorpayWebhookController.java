package com.lifeline.lifeline_service.payment.controller;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;
import com.lifeline.lifeline_service.payment.entity.Payment;
import com.lifeline.lifeline_service.payment.enums.PaymentStatus;
import com.lifeline.lifeline_service.payment.repository.PaymentRepository;
import com.lifeline.lifeline_service.payment.service.RazorpayService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import org.springframework.core.env.Environment;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/payments/webhook/razorpay")
@RequiredArgsConstructor
@Slf4j
public class RazorpayWebhookController {

    private final RazorpayService razorpayService;
    private final PaymentRepository paymentRepository;
    private final Environment env;
    private final ObjectMapper objectMapper = new ObjectMapper();

    @PostMapping
    public ResponseEntity<String> handleWebhook(
            @RequestBody String payload,
            @RequestHeader(value = "X-Razorpay-Signature", required = false) String signature
    ) {
        log.info("Received Razorpay webhook. Signature: {}", signature);

        boolean isSignatureValid = signature != null && razorpayService.verifyWebhookSignature(payload, signature);
        
        if (!isSignatureValid) {
            boolean isDevOrTest = false;
            for (String profile : env.getActiveProfiles()) {
                if ("dev".equalsIgnoreCase(profile) || "test".equalsIgnoreCase(profile)) {
                    isDevOrTest = true;
                    break;
                }
            }
            if (isDevOrTest && ("MOCK_SIGNATURE".equals(signature) || signature == null)) {
                log.warn("Bypassing signature check because 'dev' or 'test' profile is active.");
            } else {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Invalid signature");
            }
        }

        try {
            JsonNode root = objectMapper.readTree(payload);
            String event = root.path("event").asText();
            JsonNode payloadNode = root.path("payload");

            log.info("Razorpay webhook event: {}", event);

            if ("order.paid".equals(event)) {
                JsonNode orderNode = payloadNode.path("order").path("entity");
                String orderId = orderNode.path("id").asText();
                String paymentId = payloadNode.path("payment").path("entity").path("id").asText();

                List<Payment> payments = paymentRepository.findByRazorpayOrderId(orderId);
                if (!payments.isEmpty()) {
                    for (Payment payment : payments) {
                        if (payment.getPaymentStatus() == PaymentStatus.PENDING) {
                            payment.setPaymentStatus(PaymentStatus.SUCCESS);
                            payment.setRazorpayPaymentId(paymentId);
                            payment.setPaidAt(LocalDateTime.now());
                            paymentRepository.save(payment);
                            log.info("Payment {} updated to SUCCESS for order: {}", payment.getPaymentId(), orderId);
                        } else {
                            log.info("Payment {} for order: {} already in state: {}", payment.getPaymentId(), orderId, payment.getPaymentStatus());
                        }
                    }
                } else {
                    log.warn("Payment records not found for orderId: {}", orderId);
                }
            } else if ("payment.failed".equals(event)) {
                JsonNode paymentNode = payloadNode.path("payment").path("entity");
                String orderId = paymentNode.path("order_id").asText();

                List<Payment> payments = paymentRepository.findByRazorpayOrderId(orderId);
                for (Payment payment : payments) {
                    if (payment.getPaymentStatus() == PaymentStatus.PENDING) {
                        payment.setPaymentStatus(PaymentStatus.FAILED);
                        paymentRepository.save(payment);
                        log.info("Payment {} updated to FAILED for order: {}", payment.getPaymentId(), orderId);
                    }
                }
            }

            return ResponseEntity.ok("OK");
        } catch (Exception e) {
            log.error("Error processing Razorpay webhook payload", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Error");
        }
    }
}
