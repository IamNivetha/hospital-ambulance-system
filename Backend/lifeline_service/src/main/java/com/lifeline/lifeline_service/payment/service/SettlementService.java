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
import com.lifeline.lifeline_service.organization.enums.BankVerificationStatus;
import com.lifeline.lifeline_service.organization.enums.OrgType;
import com.lifeline.lifeline_service.organization.enums.OrgVerificationStatus;
import com.lifeline.lifeline_service.organization.repository.OrganizationBankDetailRepository;
import com.lifeline.lifeline_service.organization.repository.OrganizationRepository;
import com.lifeline.lifeline_service.payment.dto.SettlementRequest;
import com.lifeline.lifeline_service.payment.dto.SettlementResponse;
import com.lifeline.lifeline_service.payment.entity.Payment;
import com.lifeline.lifeline_service.payment.entity.PaymentSettlement;
import com.lifeline.lifeline_service.payment.entity.SettlementHistory;
import com.lifeline.lifeline_service.payment.entity.SettlementPayment;
import com.lifeline.lifeline_service.payment.enums.PaymentStatus;
import com.lifeline.lifeline_service.payment.enums.SettlementStatus;
import com.lifeline.lifeline_service.payment.repository.PaymentRepository;
import com.lifeline.lifeline_service.payment.repository.PaymentSettlementRepository;
import com.lifeline.lifeline_service.payment.repository.SettlementHistoryRepository;
import com.lifeline.lifeline_service.payment.repository.SettlementPaymentRepository;
import com.lifeline.lifeline_service.trip.entity.Trip;
import com.lifeline.lifeline_service.trip.enums.TripStatus;
import com.lifeline.lifeline_service.trip.repository.TripRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class SettlementService {

    private final PaymentSettlementRepository settlementRepository;
    private final SettlementHistoryRepository historyRepository;
    private final SettlementPaymentRepository settlementPaymentRepository;
    private final PaymentRepository paymentRepository;
    private final TripRepository tripRepository;
    private final DriverRepository driverRepository;
    private final AmbulanceRepository ambulanceRepository;
    private final OrganizationRepository organizationRepository;
    private final OrganizationBankDetailRepository bankDetailRepository;
    private final AdminAuditLogService auditLogService;
    private final NotificationService notificationService;

    @Transactional
    public List<SettlementResponse> createSettlements(Long hospitalUserId, SettlementRequest request) {
        Organization hospital = organizationRepository.findByUserId(hospitalUserId)
                .orElseThrow(() -> new ResourceNotFoundException("Hospital organization not found"));

        if (hospital.getOrgType() != OrgType.hospital) {
            throw new BadRequestException("Only hospital providers can initiate settlements");
        }

        // Load and validate trips
        List<Trip> trips = new ArrayList<>();
        for (String tripId : request.getTripIds()) {
            Trip trip = tripRepository.findById(tripId)
                    .orElseThrow(() -> new ResourceNotFoundException("Trip not found: " + tripId));

            if (trip.getStatus() != TripStatus.completed) {
                throw new BadRequestException("Trip is not completed: " + tripId);
            }

            // Verify hospital matches destination
            if (!hospital.getOrganizationId().equals(trip.getHospitalOrganizationId())) {
                throw new AccessDeniedException("This hospital was not the destination for trip: " + tripId);
            }

            // Verify driver/ambulance assigned and approved
            if (trip.getDriverId() == null || trip.getAmbulanceId() == null) {
                throw new BadRequestException("Trip " + tripId + " is missing driver/ambulance data");
            }

            Driver driver = driverRepository.findById(trip.getDriverId())
                    .orElseThrow(() -> new ResourceNotFoundException("Driver not found for trip: " + tripId));

            Ambulance ambulance = ambulanceRepository.findById(trip.getAmbulanceId())
                    .orElseThrow(() -> new ResourceNotFoundException("Ambulance not found for trip: " + tripId));

            // Verify driver/ambulance belong to the same organization
            if (!driver.getOrganizationId().equals(ambulance.getOrganizationId())) {
                throw new BadRequestException("Driver and Ambulance must belong to the same organization for trip: " + tripId);
            }

            Organization receivingOrg = organizationRepository.findById(ambulance.getOrganizationId())
                    .orElseThrow(() -> new ResourceNotFoundException("Receiving ambulance provider organization not found"));

            if (receivingOrg.getVerificationStatus() != OrgVerificationStatus.approved) {
                throw new BadRequestException("Ambulance provider organization is not approved: " + receivingOrg.getOrganizationId());
            }

            // Verify receiving org has verified primary bank details
            var bankDetails = bankDetailRepository.findByOrganizationId(receivingOrg.getOrganizationId());
            boolean hasVerifiedPrimary = bankDetails.stream()
                    .anyMatch(bd -> bd.isPrimary() && bd.getBankVerificationStatus() == BankVerificationStatus.VERIFIED);
            if (!hasVerifiedPrimary) {
                throw new BadRequestException("Receiving organization " + receivingOrg.getName() + " does not have a verified primary bank payout account.");
            }

            // Verify payment exists for trip and is not already settled
            Payment payment = paymentRepository.findByTripId(tripId)
                    .orElseThrow(() -> new ResourceNotFoundException("Payment details not found for trip: " + tripId));

            if (settlementPaymentRepository.existsByPaymentId(payment.getPaymentId())) {
                throw new BadRequestException("Trip " + tripId + " has already been settled");
            }

            trips.add(trip);
        }

        // Group trips by receiving organization
        Map<String, List<Trip>> tripsByOrg = trips.stream()
                .collect(Collectors.groupingBy(t -> {
                    Ambulance amb = ambulanceRepository.findById(t.getAmbulanceId()).orElseThrow();
                    return amb.getOrganizationId();
                }));

        List<SettlementResponse> createdSettlements = new ArrayList<>();

        for (Map.Entry<String, List<Trip>> entry : tripsByOrg.entrySet()) {
            String receivingOrgId = entry.getKey();
            List<Trip> orgTrips = entry.getValue();

            BigDecimal grossAmount = BigDecimal.ZERO;
            for (Trip t : orgTrips) {
                BigDecimal fare = t.getFareAmount() != null ? t.getFareAmount() : BigDecimal.valueOf(500.00);
                grossAmount = grossAmount.add(fare);
            }

            BigDecimal platformFee = BigDecimal.ZERO; // default 0 platform fee
            BigDecimal settlementAmount = grossAmount.subtract(platformFee);

            String reference = "SET-" + System.currentTimeMillis() + "-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();

            PaymentSettlement settlement = PaymentSettlement.builder()
                    .settlementReference(reference)
                    .organizationId(receivingOrgId)
                    .paymentCount(orgTrips.size())
                    .grossAmount(grossAmount)
                    .platformFee(platformFee)
                    .settlementAmount(settlementAmount)
                    .settlementStatus(SettlementStatus.PENDING)
                    .settlementPeriodStart(LocalDateTime.now())
                    .settlementPeriodEnd(LocalDateTime.now())
                    .build();

            PaymentSettlement savedSettlement = settlementRepository.save(settlement);

            // Save settlement payments and link them
            for (Trip t : orgTrips) {
                Payment payment = paymentRepository.findByTripId(t.getTripId()).orElseThrow();
                SettlementPayment settlementPayment = SettlementPayment.builder()
                        .settlementId(savedSettlement.getSettlementId())
                        .paymentId(payment.getPaymentId())
                        .amount(t.getFareAmount() != null ? t.getFareAmount() : BigDecimal.valueOf(500.00))
                        .build();
                settlementPaymentRepository.save(settlementPayment);
            }

            // Save history
            historyRepository.save(SettlementHistory.builder()
                    .settlementId(savedSettlement.getSettlementId())
                    .newStatus(SettlementStatus.PENDING.name())
                    .changedBy(hospitalUserId)
                    .remarks("Settlement submitted by hospital")
                    .build());

            notificationService.createNotification(
                    SenderType.organization, hospital.getOrganizationId(),
                    RecipientType.organization, receivingOrgId,
                    "Settlement Submitted", "Settlement of INR " + settlementAmount + " has been submitted by " + hospital.getName() + ".",
                    "SETTLEMENT_SUBMITTED", null
            );

            createdSettlements.add(toResponse(savedSettlement));
        }

        return createdSettlements;
    }

    @Transactional
    public List<PaymentSettlement> createSettlementsForPayments(List<Payment> verifiedPayments, Long performedByUserId) {
        // Group by organizationId
        Map<String, List<Payment>> paymentsByOrg = verifiedPayments.stream()
                .collect(Collectors.groupingBy(Payment::getOrganizationId));

        List<PaymentSettlement> created = new ArrayList<>();

        for (Map.Entry<String, List<Payment>> entry : paymentsByOrg.entrySet()) {
            String orgId = entry.getKey();
            List<Payment> orgPayments = entry.getValue();

            BigDecimal grossAmount = BigDecimal.ZERO;
            for (Payment p : orgPayments) {
                grossAmount = grossAmount.add(p.getAmount());
            }

            BigDecimal platformFee = BigDecimal.ZERO;
            BigDecimal settlementAmount = grossAmount.subtract(platformFee);

            String reference = "SET-" + System.currentTimeMillis() + "-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();

            // Verify receiving org has verified primary bank details
            var bankDetails = bankDetailRepository.findByOrganizationId(orgId);
            boolean hasVerifiedPrimary = bankDetails.stream()
                    .anyMatch(bd -> bd.isPrimary() && bd.getBankVerificationStatus() == BankVerificationStatus.VERIFIED);
            if (!hasVerifiedPrimary) {
                throw new BadRequestException("Ambulance organization " + orgId + " does not have a verified primary bank payout account.");
            }

            PaymentSettlement settlement = PaymentSettlement.builder()
                    .settlementReference(reference)
                    .organizationId(orgId)
                    .paymentCount(orgPayments.size())
                    .grossAmount(grossAmount)
                    .platformFee(platformFee)
                    .settlementAmount(settlementAmount)
                    .settlementStatus(SettlementStatus.PENDING)
                    .settlementPeriodStart(LocalDateTime.now())
                    .settlementPeriodEnd(LocalDateTime.now())
                    .build();

            PaymentSettlement saved = settlementRepository.save(settlement);

            for (Payment p : orgPayments) {
                SettlementPayment sp = SettlementPayment.builder()
                        .settlementId(saved.getSettlementId())
                        .paymentId(p.getPaymentId())
                        .amount(p.getAmount())
                        .build();
                settlementPaymentRepository.save(sp);
            }

            // Save history
            historyRepository.save(SettlementHistory.builder()
                    .settlementId(saved.getSettlementId())
                    .newStatus(SettlementStatus.PENDING.name())
                    .changedBy(performedByUserId)
                    .remarks("Settlement generated automatically from verified payments")
                    .build());

            created.add(saved);
        }

        return created;
    }

    @Transactional
    public SettlementResponse verifySettlement(Long adminUserId, String settlementId, boolean verify) {
        if (!SecurityUtils.hasRole("SYSTEM_ADMIN")) {
            throw new AccessDeniedException("Only system administrators can verify settlements");
        }

        PaymentSettlement settlement = settlementRepository.findById(settlementId)
                .orElseThrow(() -> new ResourceNotFoundException("Settlement not found: " + settlementId));

        if (settlement.getSettlementStatus() != SettlementStatus.PENDING) {
            throw new BadRequestException("Settlement is not in PENDING status");
        }

        SettlementStatus oldStatus = settlement.getSettlementStatus();
        SettlementStatus newStatus = verify ? SettlementStatus.VERIFIED : SettlementStatus.CANCELLED;

        settlement.setSettlementStatus(newStatus);
        settlement.setVerifiedBy(adminUserId);
        settlement.setVerifiedAt(LocalDateTime.now());
        if (!verify) {
            settlement.setFailureReason("Rejected by administrator");
        }

        PaymentSettlement saved = settlementRepository.save(settlement);

        historyRepository.save(SettlementHistory.builder()
                .settlementId(settlementId)
                .oldStatus(oldStatus.name())
                .newStatus(newStatus.name())
                .changedBy(adminUserId)
                .remarks(verify ? "Verified by administrator" : "Rejected by administrator")
                .build());

        notificationService.createNotification(
                SenderType.system, "SYSTEM",
                RecipientType.organization, settlement.getOrganizationId(),
                verify ? "Settlement Verified" : "Settlement Rejected",
                verify ? "Settlement " + settlement.getSettlementReference() + " verified." : "Settlement " + settlement.getSettlementReference() + " rejected.",
                verify ? "SETTLEMENT_VERIFIED" : "SETTLEMENT_REJECTED", null
        );

        auditLogService.log(
                adminUserId,
                "SETTLEMENT_VERIFY",
                "settlement",
                settlementId,
                oldStatus.name(),
                newStatus.name(),
                verify ? "Verified" : "Rejected",
                "127.0.0.1"
        );

        return toResponse(saved);
    }

    @Transactional
    public SettlementResponse processSettlement(Long adminUserId, String settlementId) {
        if (!SecurityUtils.hasRole("SYSTEM_ADMIN")) {
            throw new AccessDeniedException("Only system administrators can process settlements");
        }

        PaymentSettlement settlement = settlementRepository.findById(settlementId)
                .orElseThrow(() -> new ResourceNotFoundException("Settlement not found: " + settlementId));

        if (settlement.getSettlementStatus() != SettlementStatus.VERIFIED) {
            throw new BadRequestException("Settlement must be VERIFIED first");
        }

        SettlementStatus oldStatus = settlement.getSettlementStatus();
        settlement.setSettlementStatus(SettlementStatus.PROCESSING);
        settlement.setProcessingAt(LocalDateTime.now());

        PaymentSettlement saved = settlementRepository.save(settlement);

        historyRepository.save(SettlementHistory.builder()
                .settlementId(settlementId)
                .oldStatus(oldStatus.name())
                .newStatus(SettlementStatus.PROCESSING.name())
                .changedBy(adminUserId)
                .remarks("Payout initiated")
                .build());

        return toResponse(saved);
    }

    @Transactional
    public SettlementResponse markAsPaid(Long adminUserId, String settlementId, String transferId) {
        if (!SecurityUtils.hasRole("SYSTEM_ADMIN")) {
            throw new AccessDeniedException("Only system administrators can finalize settlements");
        }

        PaymentSettlement settlement = settlementRepository.findById(settlementId)
                .orElseThrow(() -> new ResourceNotFoundException("Settlement not found: " + settlementId));

        if (settlement.getSettlementStatus() != SettlementStatus.PROCESSING) {
            throw new BadRequestException("Settlement must be in PROCESSING status");
        }

        SettlementStatus oldStatus = settlement.getSettlementStatus();
        settlement.setSettlementStatus(SettlementStatus.SETTLED);
        settlement.setSettledAt(LocalDateTime.now());
        settlement.setRazorpayTransferId(transferId);

        PaymentSettlement saved = settlementRepository.save(settlement);

        historyRepository.save(SettlementHistory.builder()
                .settlementId(settlementId)
                .oldStatus(oldStatus.name())
                .newStatus(SettlementStatus.SETTLED.name())
                .changedBy(adminUserId)
                .remarks("Payout confirmed paid. Transfer ID: " + transferId)
                .build());

        notificationService.createNotification(
                SenderType.system, "SYSTEM",
                RecipientType.organization, settlement.getOrganizationId(),
                "Settlement Paid", "Payout of INR " + settlement.getSettlementAmount() + " completed successfully.",
                "SETTLEMENT_SETTLED", null
        );

        return toResponse(saved);
    }

    @Transactional(readOnly = true)
    public List<SettlementResponse> getOrganizationSettlements(Long userId) {
        Organization org = organizationRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Organization not found"));

        return settlementRepository.findByOrganizationIdOrderByCreatedAtDesc(org.getOrganizationId())
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<SettlementResponse> getSettlementsForAdmin() {
        if (!SecurityUtils.hasRole("SYSTEM_ADMIN")) {
            throw new AccessDeniedException("Only system administrators can view all settlements");
        }

        return settlementRepository.findAll()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    private SettlementResponse toResponse(PaymentSettlement s) {
        return SettlementResponse.builder()
                .settlementId(s.getSettlementId())
                .settlementReference(s.getSettlementReference())
                .organizationId(s.getOrganizationId())
                .paymentCount(s.getPaymentCount())
                .grossAmount(s.getGrossAmount())
                .platformFee(s.getPlatformFee())
                .settlementAmount(s.getSettlementAmount())
                .settlementStatus(s.getSettlementStatus())
                .verifiedBy(s.getVerifiedBy())
                .verifiedAt(s.getVerifiedAt())
                .processingAt(s.getProcessingAt())
                .razorpayTransferId(s.getRazorpayTransferId())
                .settledAt(s.getSettledAt())
                .failureReason(s.getFailureReason())
                .createdAt(s.getCreatedAt())
                .updatedAt(s.getUpdatedAt())
                .settlementPeriodStart(s.getSettlementPeriodStart())
                .settlementPeriodEnd(s.getSettlementPeriodEnd())
                .build();
    }
}
