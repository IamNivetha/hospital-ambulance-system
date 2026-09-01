package com.lifeline.lifeline_service.payment.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.util.UUID;

@Service
@Slf4j
public class RazorpayService {

    @Value("${razorpay.key-id}")
    private String keyId;

    @Value("${razorpay.key-secret}")
    private String keySecret;

    @Value("${razorpay.webhook-secret}")
    private String webhookSecret;

    public String createOrder(String paymentId, BigDecimal amount) {
        log.info("Creating Razorpay order for payment: {} amount: {}", paymentId, amount);
        return "order_" + UUID.randomUUID().toString().replaceAll("-", "").substring(0, 14);
    }

    public String refund(String razorpayPaymentId, BigDecimal amount) {
        log.info("Initiating Razorpay refund for payment: {} amount: {}", razorpayPaymentId, amount);
        return "rfnd_" + UUID.randomUUID().toString().replaceAll("-", "").substring(0, 14);
    }

    public boolean verifyWebhookSignature(String payload, String signature) {
        if (signature == null || webhookSecret == null) {
            return false;
        }
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            SecretKeySpec secretKeySpec = new SecretKeySpec(webhookSecret.getBytes(StandardCharsets.UTF_8), "HmacSHA256");
            mac.init(secretKeySpec);
            byte[] rawHmac = mac.doFinal(payload.getBytes(StandardCharsets.UTF_8));
            StringBuilder hexString = new StringBuilder();
            for (byte b : rawHmac) {
                String hex = Integer.toHexString(0xff & b);
                if (hex.length() == 1) hexString.append('0');
                hexString.append(hex);
            }
            return hexString.toString().equalsIgnoreCase(signature);
        } catch (Exception e) {
            log.error("Error verifying webhook signature", e);
            return false;
        }
    }
}
