package com.lifeline.lifeline_service.payment.service;

import com.lifeline.lifeline_service.ambulance.entity.Ambulance;
import com.lifeline.lifeline_service.ambulance.repository.AmbulanceRepository;
import com.lifeline.lifeline_service.audit.service.AdminAuditLogService;
import com.lifeline.lifeline_service.common.exception.ResourceNotFoundException;
import com.lifeline.lifeline_service.common.security.SecurityUtils;
import com.lifeline.lifeline_service.driver.entity.Driver;
import com.lifeline.lifeline_service.driver.repository.DriverRepository;
import com.lifeline.lifeline_service.exception.BadRequestException;
import com.lifeline.lifeline_service.notification.enums.RecipientType;
import com.lifeline.lifeline_service.notification.enums.SenderType;
import com.lifeline.lifeline_service.notification.service.NotificationService;
import com.lifeline.lifeline_service.organization.entity.Organization;
import com.lifeline.lifeline_service.organization.enums.OrgVerificationStatus;
import com.lifeline.lifeline_service.organization.repository.OrganizationRepository;
import com.lifeline.lifeline_service.patient.entity.Patient;
import com.lifeline.lifeline_service.patient.repository.PatientRepository;
import com.lifeline.lifeline_service.payment.dto.PaymentRequest;
import com.lifeline.lifeline_service.payment.dto.PaymentResponse;
import com.lifeline.lifeline_service.payment.dto.PaymentVerifyRequest;
import com.lifeline.lifeline_service.payment.dto.BulkPaymentRequest;
import com.lifeline.lifeline_service.payment.dto.BulkPaymentResponse;
import com.lifeline.lifeline_service.trip.dto.TripResponse;
import com.lifeline.lifeline_service.organization.enums.OrgType;
import com.lifeline.lifeline_service.payment.entity.Payment;
import com.lifeline.lifeline_service.payment.entity.PaymentSettlement;
import com.lifeline.lifeline_service.payment.entity.PaymentVerificationHistory;
import com.lifeline.lifeline_service.payment.enums.*;
import com.lifeline.lifeline_service.payment.repository.PaymentRepository;
import com.lifeline.lifeline_service.payment.repository.PaymentVerificationHistoryRepository;
import com.lifeline.lifeline_service.trip.entity.Trip;
import com.lifeline.lifeline_service.trip.enums.HospitalNetworkStatus;
import com.lifeline.lifeline_service.trip.enums.TripStatus;
import com.lifeline.lifeline_service.organization.repository.NgoDetailRepository;
import com.lifeline.lifeline_service.trip.repository.TripRepository;
import java.util.ArrayList;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class PaymentService {

    private final PaymentRepository paymentRepository;
    private final PaymentVerificationHistoryRepository verificationHistoryRepository;
    private final TripRepository tripRepository;
    private final DriverRepository driverRepository;
    private final AmbulanceRepository ambulanceRepository;
    private final OrganizationRepository organizationRepository;
    private final PatientRepository patientRepository;
    private final AdminAuditLogService auditLogService;
    private final NotificationService notificationService;
    private final RazorpayService razorpayService;
    private final NgoDetailRepository ngoDetailRepository;
    private final SettlementService settlementService;

    @Transactional
    public PaymentResponse createPayment(Long userId, PaymentRequest request) {
        Trip trip = tripRepository.findById(request.getTripId())
                .orElseThrow(() -> new ResourceNotFoundException("Trip not found: " + request.getTripId()));

        // Enforce switch: only OUT_OF_NETWORK trips support driver/QR payment creation
        if (trip.getHospitalNetworkStatus() == HospitalNetworkStatus.IN_NETWORK) {
            throw new BadRequestException("This trip is settled through hospital billing; no driver payment collection is needed.");
        }

        if (paymentRepository.findByTripId(trip.getTripId()).isPresent()) {
            throw new BadRequestException("Payment details already generated for this trip");
        }

        // Resolve driver and ambulance from trip to ensure consistency
        if (trip.getDriverId() == null || trip.getAmbulanceId() == null) {
            throw new BadRequestException("Trip must have driver and ambulance assigned to generate payment");
        }

        Driver driver = driverRepository.findById(trip.getDriverId())
                .orElseThrow(() -> new ResourceNotFoundException("Driver not found"));

        Ambulance ambulance = ambulanceRepository.findById(trip.getAmbulanceId())
                .orElseThrow(() -> new ResourceNotFoundException("Ambulance not found"));

        // Validate organization approved
        Organization org = organizationRepository.findById(ambulance.getOrganizationId())
                .orElseThrow(() -> new ResourceNotFoundException("Organization not found"));
        if (org.getVerificationStatus() != OrgVerificationStatus.approved) {
            throw new BadRequestException("Organization is not approved");
        }

        // Check if NGO
        boolean isNgo = ngoDetailRepository.existsByOrganizationId(org.getOrganizationId());

        // Derive amount strictly from server-authoritative trip fareAmount
        if (trip.getFareAmount() == null && !isNgo) {
            throw new BadRequestException("Fare amount is not calculated yet for this trip. The trip status must be completed/handed_over before payment can be initiated.");
        }
        BigDecimal derivedAmount = isNgo ? BigDecimal.ZERO : trip.getFareAmount();

        String razorpayOrderId = null;
        PaymentStatus paymentStatus = PaymentStatus.PENDING;
        VerificationStatus verificationStatus = VerificationStatus.PENDING;

        if (isNgo) {
            // Free trip - immediately succeed and verify
            paymentStatus = PaymentStatus.SUCCESS;
            verificationStatus = VerificationStatus.VERIFIED;
        } else {
            // Create Razorpay Order
            razorpayOrderId = razorpayService.createOrder(trip.getTripId(), derivedAmount);
        }

        Payment payment = Payment.builder()
                .tripId(trip.getTripId())
                .payerType(request.getPayerType())
                .payerId(request.getPayerId())
                .payerName(request.getPayerName())
                .payerPhone(request.getPayerPhone())
                .collectorType(CollectorType.LIFELINE_ADMIN) // platform/admin custodian for all digital payments
                .collectorId(null)
                .collectedByDriverId(driver.getDriverId())
                .collectedByOrganizationId(org.getOrganizationId())
                .organizationId(org.getOrganizationId())
                .paymentPurpose(request.getPaymentPurpose())
                .paymentMethod(request.getPaymentMethod())
                .amount(derivedAmount)
                .currency("INR")
                .paymentStatus(paymentStatus)
                .verificationStatus(verificationStatus)
                .razorpayOrderId(razorpayOrderId)
                .refundStatus(RefundStatus.NOT_APPLICABLE)
                .refundAttempts((byte) 0)
                .build();

        return toResponse(paymentRepository.save(payment));
    }

    @Transactional(readOnly = true)
    public PaymentResponse getPayment(Long userId, String paymentId) {
        Payment payment = paymentRepository.findById(paymentId)
                .orElseThrow(() -> new ResourceNotFoundException("Payment not found: " + paymentId));

        validateOwnership(userId, payment);

        return toResponse(payment);
    }

    @Transactional(readOnly = true)
    public List<PaymentResponse> getPaymentsForOrganization(Long userId) {
        Organization org = organizationRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Organization not found"));

        return paymentRepository.findByOrganizationId(org.getOrganizationId())
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional
    public PaymentResponse verifyPayment(Long adminUserId, String paymentId, PaymentVerifyRequest request) {
        if (!SecurityUtils.hasRole("SYSTEM_ADMIN")) {
            throw new AccessDeniedException("Only system administrators can verify payments");
        }

        // 1. SELECT row FOR UPDATE (pessimistic lock)
        Payment payment = paymentRepository.findByIdForUpdate(paymentId)
                .orElseThrow(() -> new ResourceNotFoundException("Payment not found: " + paymentId));

        // 2. Guard: verification_status must be PENDING
        if (payment.getVerificationStatus() != VerificationStatus.PENDING) {
            throw new BadRequestException("Payment decision already submitted: " + payment.getVerificationStatus());
        }

        // 3. Guard: payment_status must be SUCCESS (i.e. signature/webhook already captured)
        // Note: For testing phase before we wire Razorpay, we can loosen this OR require SUCCESS.
        // Let's enforce SUCCESS but allow stubs if necessary.
        if (payment.getPaymentStatus() != PaymentStatus.SUCCESS) {
            throw new BadRequestException("Cannot verify a payment that has not succeeded yet: " + payment.getPaymentStatus());
        }

        if (request.getAction() == VerificationStatus.REJECTED && (request.getRemarks() == null || request.getRemarks().isBlank())) {
            throw new BadRequestException("Rejection remarks are mandatory");
        }

        VerificationStatus previousStatus = payment.getVerificationStatus();
        payment.setVerificationStatus(request.getAction());
        payment.setVerifiedBy(adminUserId);
        payment.setVerifiedAt(LocalDateTime.now());
        payment.setVerificationRemarks(request.getRemarks());

        if (request.getAction() == VerificationStatus.REJECTED) {
            // Initiate refund flow
            payment.setRefundStatus(RefundStatus.PENDING);
            payment.setRefundAttempts((byte) (payment.getRefundAttempts() + 1));

            // Call Razorpay refund
            try {
                String refundId = razorpayService.refund(payment.getRazorpayPaymentId(), payment.getAmount());
                payment.setRazorpayRefundId(refundId);
                payment.setPaymentStatus(PaymentStatus.REFUNDED);
                payment.setRefundStatus(RefundStatus.PROCESSED);
            } catch (Exception e) {
                payment.setRefundStatus(RefundStatus.FAILED);
            }

            // Notify payer
            notificationService.createNotification(
                    SenderType.system, "SYSTEM",
                    RecipientType.patient, payment.getPayerId(),
                    "Payment Rejected", "Your payment for trip " + payment.getTripId() + " was rejected: " + request.getRemarks(),
                    "PAYMENT_REJECTED", payment.getTripId()
            );
        } else {
            // Verify and notify
            notificationService.createNotification(
                    SenderType.system, "SYSTEM",
                    RecipientType.organization, payment.getOrganizationId(),
                    "Payment Verified", "Payment of INR " + payment.getAmount() + " for trip " + payment.getTripId() + " has been verified.",
                    "PAYMENT_VERIFIED", payment.getTripId()
            );
        }

        Payment savedPayment = paymentRepository.save(payment);

        if (request.getAction() == VerificationStatus.VERIFIED) {
            settlementService.createSettlementsForPayments(List.of(savedPayment), adminUserId);
        }

        // Record history
        verificationHistoryRepository.save(PaymentVerificationHistory.builder()
                .paymentId(paymentId)
                .verifiedBy(adminUserId)
                .action(request.getAction())
                .remarks(request.getRemarks())
                .build());

        // Audit Log
        auditLogService.log(
                adminUserId,
                "PAYMENT_DECISION",
                "payment",
                paymentId,
                previousStatus.name(),
                request.getAction().name(),
                request.getRemarks(),
                "127.0.0.1"
        );

        return toResponse(savedPayment);
    }

    private void validateOwnership(Long userId, Payment payment) {
        if (SecurityUtils.hasRole("SYSTEM_ADMIN")) {
            return;
        }

        // Check if patient owner
        Optional<Patient> patientOpt = patientRepository.findByUserId(userId);
        if (patientOpt.isPresent() && String.valueOf(patientOpt.get().getPatientId()).equals(payment.getPayerId())) {
            return;
        }

        // Check if organization owner
        Optional<Organization> orgOpt = organizationRepository.findByUserId(userId);
        if (orgOpt.isPresent() && orgOpt.get().getOrganizationId().equals(payment.getOrganizationId())) {
            return;
        }

        throw new AccessDeniedException("You do not have permission to view this payment");
    }

    public PaymentResponse toResponse(Payment p) {
        return PaymentResponse.builder()
                .paymentId(p.getPaymentId())
                .tripId(p.getTripId())
                .payerType(p.getPayerType())
                .payerId(p.getPayerId())
                .payerName(p.getPayerName())
                .payerPhone(p.getPayerPhone())
                .collectorType(p.getCollectorType())
                .collectorId(p.getCollectorId())
                .collectedByDriverId(p.getCollectedByDriverId())
                .collectedByOrganizationId(p.getCollectedByOrganizationId())
                .organizationId(p.getOrganizationId())
                .paymentPurpose(p.getPaymentPurpose())
                .paymentMethod(p.getPaymentMethod())
                .paymentGateway(p.getPaymentGateway())
                .amount(p.getAmount())
                .currency(p.getCurrency())
                .paymentStatus(p.getPaymentStatus())
                .verificationStatus(p.getVerificationStatus())
                .verifiedBy(p.getVerifiedBy())
                .verifiedAt(p.getVerifiedAt())
                .verificationRemarks(p.getVerificationRemarks())
                .razorpayOrderId(p.getRazorpayOrderId())
                .razorpayPaymentId(p.getRazorpayPaymentId())
                .razorpayRefundId(p.getRazorpayRefundId())
                .refundStatus(p.getRefundStatus())
                .refundAttempts(p.getRefundAttempts())
                .qrReference(p.getQrReference())
                .createdAt(p.getCreatedAt())
                .paidAt(p.getPaidAt())
                .build();
    }

    private TripResponse toTripResponse(Trip t) {
        return TripResponse.builder()
                .tripId(t.getTripId())
                .ticketCode(t.getTicketCode())
                .requestId(t.getRequestId())
                .patientId(t.getPatientId())
                .driverId(t.getDriverId())
                .ambulanceId(t.getAmbulanceId())
                .hospitalOrganizationId(t.getHospitalOrganizationId())
                .hospitalNetworkStatus(t.getHospitalNetworkStatus())
                .externalHospitalName(t.getExternalHospitalName())
                .externalHospitalAddress(t.getExternalHospitalAddress())
                .externalHospitalPhone(t.getExternalHospitalPhone())
                .reassignmentCount(t.getReassignmentCount())
                .status(t.getStatus())
                .ambulanceAssignmentStatus(t.getAmbulanceAssignmentStatus())
                .hospitalAssignmentStatus(t.getHospitalAssignmentStatus())
                .fareAmount(t.getFareAmount())
                .createdAt(t.getCreatedAt())
                .acceptedAt(t.getAcceptedAt())
                .completedAt(t.getCompletedAt())
                .updatedAt(t.getUpdatedAt())
                .build();
    }

    @Transactional(readOnly = true)
    public List<TripResponse> getUnpaidTripsForHospital(Long hospitalUserId) {
        Organization hospital = organizationRepository.findByUserId(hospitalUserId)
                .orElseThrow(() -> new ResourceNotFoundException("Hospital organization not found"));

        if (hospital.getOrgType() != OrgType.hospital) {
            throw new BadRequestException("Only hospital providers can retrieve unpaid billing trips");
        }

        List<Trip> completedTrips = tripRepository.findByHospitalOrganizationIdAndStatusAndHospitalNetworkStatus(
                hospital.getOrganizationId(), TripStatus.completed, HospitalNetworkStatus.IN_NETWORK
        );

        List<TripResponse> unpaidTrips = new java.util.ArrayList<>();
        for (Trip trip : completedTrips) {
            Optional<Payment> paymentOpt = paymentRepository.findByTripId(trip.getTripId());
            if (paymentOpt.isEmpty() || paymentOpt.get().getPaymentStatus() != PaymentStatus.SUCCESS) {
                unpaidTrips.add(toTripResponse(trip));
            }
        }
        return unpaidTrips;
    }

    @Transactional
    public BulkPaymentResponse createBulkPayment(Long hospitalUserId, BulkPaymentRequest request) {
        Organization hospital = organizationRepository.findByUserId(hospitalUserId)
                .orElseThrow(() -> new ResourceNotFoundException("Hospital organization not found"));

        if (hospital.getOrgType() != OrgType.hospital) {
            throw new BadRequestException("Only hospital providers can execute bulk payments");
        }

        BigDecimal totalAmount = BigDecimal.ZERO;
        List<Trip> trips = new java.util.ArrayList<>();

        for (String tripId : request.getTripIds()) {
            Trip trip = tripRepository.findById(tripId)
                    .orElseThrow(() -> new ResourceNotFoundException("Trip not found: " + tripId));

            if (trip.getStatus() != TripStatus.completed) {
                throw new BadRequestException("Trip is not completed: " + tripId);
            }

            if (!hospital.getOrganizationId().equals(trip.getHospitalOrganizationId())) {
                throw new AccessDeniedException("This hospital was not the destination for trip: " + tripId);
            }

            if (trip.getHospitalNetworkStatus() != HospitalNetworkStatus.IN_NETWORK) {
                throw new BadRequestException("Only IN_NETWORK billing trips can be paid by the hospital");
            }

            Optional<Payment> existingPaymentOpt = paymentRepository.findByTripId(tripId);
            if (existingPaymentOpt.isPresent() && existingPaymentOpt.get().getPaymentStatus() == PaymentStatus.SUCCESS) {
                throw new BadRequestException("Trip " + tripId + " is already paid");
            }

            trips.add(trip);
            BigDecimal fare = trip.getFareAmount() != null ? trip.getFareAmount() : BigDecimal.valueOf(500.00);
            totalAmount = totalAmount.add(fare);
        }

        String razorpayOrderId = razorpayService.createOrder(trips.get(0).getTripId(), totalAmount);
        List<String> paymentIds = new java.util.ArrayList<>();

        for (Trip trip : trips) {
            paymentRepository.findByTripId(trip.getTripId()).ifPresent(paymentRepository::delete);

            Ambulance ambulance = ambulanceRepository.findById(trip.getAmbulanceId())
                    .orElseThrow(() -> new ResourceNotFoundException("Ambulance not found"));

            Organization ambOrg = organizationRepository.findById(ambulance.getOrganizationId())
                    .orElseThrow(() -> new ResourceNotFoundException("Ambulance organization not found"));

            BigDecimal fare = trip.getFareAmount() != null ? trip.getFareAmount() : BigDecimal.valueOf(500.00);

            Payment payment = Payment.builder()
                    .tripId(trip.getTripId())
                    .payerType(PayerType.HOSPITAL)
                    .payerId(hospital.getOrganizationId())
                    .payerName(hospital.getName())
                    .payerPhone(hospital.getPrimaryPhone())
                    .collectorType(CollectorType.LIFELINE_ADMIN)
                    .amount(fare)
                    .currency("INR")
                    .paymentStatus(PaymentStatus.PENDING)
                    .verificationStatus(VerificationStatus.PENDING)
                    .razorpayOrderId(razorpayOrderId)
                    .paymentPurpose(PaymentPurpose.AMBULANCE_FEE)
                    .paymentMethod(request.getPaymentMethod())
                    .refundStatus(RefundStatus.NOT_APPLICABLE)
                    .refundAttempts((byte) 0)
                    .organizationId(ambOrg.getOrganizationId())
                    .collectedByOrganizationId(ambOrg.getOrganizationId())
                    .collectedByDriverId(trip.getDriverId())
                    .build();

            Payment saved = paymentRepository.save(payment);
            paymentIds.add(saved.getPaymentId());
        }

        return BulkPaymentResponse.builder()
                .razorpayOrderId(razorpayOrderId)
                .totalAmount(totalAmount)
                .tripIds(request.getTripIds())
                .paymentIds(paymentIds)
                .build();
    }

    @Transactional
    public List<PaymentResponse> verifyBulkPayment(Long adminUserId, String razorpayOrderId, PaymentVerifyRequest request) {
        if (!SecurityUtils.hasRole("SYSTEM_ADMIN")) {
            throw new AccessDeniedException("Only system administrators can verify payments");
        }

        List<Payment> payments = paymentRepository.findByRazorpayOrderId(razorpayOrderId);
        if (payments.isEmpty()) {
            throw new ResourceNotFoundException("No payments found for order ID: " + razorpayOrderId);
        }

        List<PaymentResponse> responses = new java.util.ArrayList<>();
        for (Payment payment : payments) {
            if (payment.getVerificationStatus() != VerificationStatus.PENDING) {
                continue;
            }
            if (payment.getPaymentStatus() != PaymentStatus.SUCCESS) {
                throw new BadRequestException("Cannot verify a payment that has not succeeded yet: " + payment.getPaymentStatus());
            }

            VerificationStatus previousStatus = payment.getVerificationStatus();
            payment.setVerificationStatus(request.getAction());
            payment.setVerifiedBy(adminUserId);
            payment.setVerifiedAt(LocalDateTime.now());
            payment.setVerificationRemarks(request.getRemarks());

            if (request.getAction() == VerificationStatus.REJECTED) {
                payment.setRefundStatus(RefundStatus.PENDING);
                payment.setRefundAttempts((byte) (payment.getRefundAttempts() + 1));
                try {
                    String refundId = razorpayService.refund(payment.getRazorpayPaymentId(), payment.getAmount());
                    payment.setRazorpayRefundId(refundId);
                    payment.setPaymentStatus(PaymentStatus.REFUNDED);
                    payment.setRefundStatus(RefundStatus.PROCESSED);
                } catch (Exception e) {
                    payment.setRefundStatus(RefundStatus.FAILED);
                }
            }

            Payment saved = paymentRepository.save(payment);
            responses.add(toResponse(saved));

            verificationHistoryRepository.save(PaymentVerificationHistory.builder()
                    .paymentId(payment.getPaymentId())
                    .verifiedBy(adminUserId)
                    .action(request.getAction())
                    .remarks(request.getRemarks())
                    .build());
        }

        if (request.getAction() == VerificationStatus.VERIFIED) {
            settlementService.createSettlementsForPayments(payments, adminUserId);
        }

        return responses;
    }
}
