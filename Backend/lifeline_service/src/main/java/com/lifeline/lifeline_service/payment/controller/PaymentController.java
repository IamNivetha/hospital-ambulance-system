package com.lifeline.lifeline_service.payment.controller;

import com.lifeline.lifeline_service.common.security.SecurityUtils;
import com.lifeline.lifeline_service.payment.dto.PaymentRequest;
import com.lifeline.lifeline_service.payment.dto.PaymentResponse;
import com.lifeline.lifeline_service.payment.dto.PaymentVerifyRequest;
import com.lifeline.lifeline_service.payment.dto.BulkPaymentRequest;
import com.lifeline.lifeline_service.payment.dto.BulkPaymentResponse;
import com.lifeline.lifeline_service.trip.dto.TripResponse;
import com.lifeline.lifeline_service.payment.service.PaymentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
public class PaymentController {

    private final PaymentService paymentService;

    @PostMapping("/api/payments")
    public ResponseEntity<PaymentResponse> createPayment(
            @Valid @RequestBody PaymentRequest request
    ) {
        Long userId = SecurityUtils.currentUserId();
        PaymentResponse response = paymentService.createPayment(userId, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/api/payments/{paymentId}")
    public ResponseEntity<PaymentResponse> getPayment(
            @PathVariable String paymentId
    ) {
        Long userId = SecurityUtils.currentUserId();
        PaymentResponse response = paymentService.getPayment(userId, paymentId);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/api/organizations/me/payments")
    public ResponseEntity<List<PaymentResponse>> getMyPayments() {
        Long userId = SecurityUtils.currentUserId();
        List<PaymentResponse> response = paymentService.getPaymentsForOrganization(userId);
        return ResponseEntity.ok(response);
    }

    @PutMapping("/api/admin/payments/{paymentId}/verify")
    @PreAuthorize("hasRole('SYSTEM_ADMIN')")
    public ResponseEntity<PaymentResponse> verifyPayment(
            @PathVariable String paymentId,
            @Valid @RequestBody PaymentVerifyRequest request
    ) {
        Long adminUserId = SecurityUtils.currentUserId();
        PaymentResponse response = paymentService.verifyPayment(adminUserId, paymentId, request);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/api/hospitals/me/unpaid-trips")
    public ResponseEntity<List<TripResponse>> getUnpaidTrips() {
        Long hospitalUserId = SecurityUtils.currentUserId();
        List<TripResponse> response = paymentService.getUnpaidTripsForHospital(hospitalUserId);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/api/hospitals/payments/bulk")
    public ResponseEntity<BulkPaymentResponse> createBulkPayment(
            @Valid @RequestBody BulkPaymentRequest request
    ) {
        Long hospitalUserId = SecurityUtils.currentUserId();
        BulkPaymentResponse response = paymentService.createBulkPayment(hospitalUserId, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PutMapping("/api/admin/payments/bulk/{razorpayOrderId}/verify")
    @PreAuthorize("hasRole('SYSTEM_ADMIN')")
    public ResponseEntity<List<PaymentResponse>> verifyBulkPayment(
            @PathVariable String razorpayOrderId,
            @Valid @RequestBody PaymentVerifyRequest request
    ) {
        Long adminUserId = SecurityUtils.currentUserId();
        List<PaymentResponse> response = paymentService.verifyBulkPayment(adminUserId, razorpayOrderId, request);
        return ResponseEntity.ok(response);
    }
}
