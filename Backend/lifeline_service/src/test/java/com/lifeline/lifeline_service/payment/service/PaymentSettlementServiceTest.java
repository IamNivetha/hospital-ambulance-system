package com.lifeline.lifeline_service.payment.service;

import com.lifeline.lifeline_service.ambulance.entity.Ambulance;
import com.lifeline.lifeline_service.ambulance.repository.AmbulanceRepository;
import com.lifeline.lifeline_service.audit.service.AdminAuditLogService;
import com.lifeline.lifeline_service.driver.entity.Driver;
import com.lifeline.lifeline_service.driver.repository.DriverRepository;
import com.lifeline.lifeline_service.exception.BadRequestException;
import com.lifeline.lifeline_service.notification.service.NotificationService;
import com.lifeline.lifeline_service.organization.entity.Organization;
import com.lifeline.lifeline_service.organization.entity.OrganizationBankDetail;
import com.lifeline.lifeline_service.organization.enums.BankAccountType;
import com.lifeline.lifeline_service.organization.enums.BankVerificationStatus;
import com.lifeline.lifeline_service.organization.enums.OrgType;
import com.lifeline.lifeline_service.organization.enums.OrgVerificationStatus;
import com.lifeline.lifeline_service.organization.repository.NgoDetailRepository;
import com.lifeline.lifeline_service.organization.repository.OrganizationBankDetailRepository;
import com.lifeline.lifeline_service.organization.repository.OrganizationRepository;
import com.lifeline.lifeline_service.patient.repository.PatientRepository;
import com.lifeline.lifeline_service.payment.dto.BulkPaymentRequest;
import com.lifeline.lifeline_service.payment.dto.BulkPaymentResponse;
import com.lifeline.lifeline_service.payment.dto.PaymentVerifyRequest;
import com.lifeline.lifeline_service.payment.entity.Payment;
import com.lifeline.lifeline_service.payment.entity.PaymentSettlement;
import com.lifeline.lifeline_service.payment.enums.PaymentMethod;
import com.lifeline.lifeline_service.payment.enums.PaymentStatus;
import com.lifeline.lifeline_service.payment.enums.VerificationStatus;
import com.lifeline.lifeline_service.payment.repository.PaymentRepository;
import com.lifeline.lifeline_service.payment.repository.PaymentSettlementRepository;
import com.lifeline.lifeline_service.payment.repository.PaymentVerificationHistoryRepository;
import com.lifeline.lifeline_service.payment.repository.SettlementHistoryRepository;
import com.lifeline.lifeline_service.payment.repository.SettlementPaymentRepository;
import com.lifeline.lifeline_service.trip.entity.Trip;
import com.lifeline.lifeline_service.trip.enums.HospitalNetworkStatus;
import com.lifeline.lifeline_service.trip.enums.TripStatus;
import com.lifeline.lifeline_service.trip.repository.TripRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.access.AccessDeniedException;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

class PaymentSettlementServiceTest {

    private PaymentService paymentService;
    private SettlementService settlementService;

    @Mock private PaymentRepository paymentRepository;
    @Mock private PaymentVerificationHistoryRepository verificationHistoryRepository;
    @Mock private TripRepository tripRepository;
    @Mock private DriverRepository driverRepository;
    @Mock private AmbulanceRepository ambulanceRepository;
    @Mock private OrganizationRepository organizationRepository;
    @Mock private PatientRepository patientRepository;
    @Mock private AdminAuditLogService auditLogService;
    @Mock private NotificationService notificationService;
    @Mock private RazorpayService razorpayService;
    @Mock private NgoDetailRepository ngoDetailRepository;

    @Mock private PaymentSettlementRepository settlementRepository;
    @Mock private SettlementHistoryRepository historyRepository;
    @Mock private SettlementPaymentRepository settlementPaymentRepository;
    @Mock private OrganizationBankDetailRepository bankDetailRepository;

    private Long hospitalUserId = 101L;
    private String hospitalOrgId = "hospital-1";
    private String ambulanceOrgA = "org-a";
    private String ambulanceOrgB = "org-b";

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);

        settlementService = new SettlementService(
                settlementRepository,
                historyRepository,
                settlementPaymentRepository,
                paymentRepository,
                tripRepository,
                driverRepository,
                ambulanceRepository,
                organizationRepository,
                bankDetailRepository,
                auditLogService,
                notificationService
        );

        paymentService = new PaymentService(
                paymentRepository,
                verificationHistoryRepository,
                tripRepository,
                driverRepository,
                ambulanceRepository,
                organizationRepository,
                patientRepository,
                auditLogService,
                notificationService,
                razorpayService,
                ngoDetailRepository,
                settlementService
        );
    }

    @Test
    void testHospitalBulkPayment_MultipleOrganizations_SettlementSplitSuccessful() {
        // Arrange: Mock Hospital Org
        Organization hospital = new Organization();
        hospital.setOrganizationId(hospitalOrgId);
        hospital.setOrgType(OrgType.hospital);
        hospital.setName("General Hospital");
        when(organizationRepository.findByUserId(hospitalUserId)).thenReturn(Optional.of(hospital));

        // Mock Trip 1 (Ambulance Org A)
        Trip trip1 = new Trip();
        trip1.setTripId("trip-1");
        trip1.setStatus(TripStatus.completed);
        trip1.setHospitalOrganizationId(hospitalOrgId);
        trip1.setHospitalNetworkStatus(HospitalNetworkStatus.IN_NETWORK);
        trip1.setAmbulanceId("amb-a");
        trip1.setDriverId("driver-a");
        trip1.setFareAmount(BigDecimal.valueOf(10000.00));
        when(tripRepository.findById("trip-1")).thenReturn(Optional.of(trip1));

        Ambulance ambA = new Ambulance();
        ambA.setAmbulanceId("amb-a");
        ambA.setOrganizationId(ambulanceOrgA);
        when(ambulanceRepository.findById("amb-a")).thenReturn(Optional.of(ambA));

        Organization orgA = new Organization();
        orgA.setOrganizationId(ambulanceOrgA);
        orgA.setVerificationStatus(OrgVerificationStatus.approved);
        when(organizationRepository.findById(ambulanceOrgA)).thenReturn(Optional.of(orgA));

        // Mock Trip 2 (Ambulance Org B)
        Trip trip2 = new Trip();
        trip2.setTripId("trip-2");
        trip2.setStatus(TripStatus.completed);
        trip2.setHospitalOrganizationId(hospitalOrgId);
        trip2.setHospitalNetworkStatus(HospitalNetworkStatus.IN_NETWORK);
        trip2.setAmbulanceId("amb-b");
        trip2.setDriverId("driver-b");
        trip2.setFareAmount(BigDecimal.valueOf(4500.00));
        when(tripRepository.findById("trip-2")).thenReturn(Optional.of(trip2));

        Ambulance ambB = new Ambulance();
        ambB.setAmbulanceId("amb-b");
        ambB.setOrganizationId(ambulanceOrgB);
        when(ambulanceRepository.findById("amb-b")).thenReturn(Optional.of(ambB));

        Organization orgB = new Organization();
        orgB.setOrganizationId(ambulanceOrgB);
        orgB.setVerificationStatus(OrgVerificationStatus.approved);
        when(organizationRepository.findById(ambulanceOrgB)).thenReturn(Optional.of(orgB));

        // Mock Bank accounts for both orgs
        OrganizationBankDetail bankA = OrganizationBankDetail.builder()
                .organizationId(ambulanceOrgA)
                .isPrimary(true)
                .bankVerificationStatus(BankVerificationStatus.VERIFIED)
                .build();
        when(bankDetailRepository.findByOrganizationId(ambulanceOrgA)).thenReturn(List.of(bankA));

        OrganizationBankDetail bankB = OrganizationBankDetail.builder()
                .organizationId(ambulanceOrgB)
                .isPrimary(true)
                .bankVerificationStatus(BankVerificationStatus.VERIFIED)
                .build();
        when(bankDetailRepository.findByOrganizationId(ambulanceOrgB)).thenReturn(List.of(bankB));

        when(paymentRepository.findByTripId("trip-1")).thenReturn(Optional.empty());
        when(paymentRepository.findByTripId("trip-2")).thenReturn(Optional.empty());

        when(razorpayService.createOrder(any(), any())).thenReturn("order_bulk123");
        when(paymentRepository.save(any(Payment.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // Act: Create Bulk Payment
        BulkPaymentRequest bulkReq = BulkPaymentRequest.builder()
                .tripIds(List.of("trip-1", "trip-2"))
                .paymentMethod(PaymentMethod.RAZORPAY_APP)
                .build();
        BulkPaymentResponse bulkRes = paymentService.createBulkPayment(hospitalUserId, bulkReq);

        // Assert Order Created
        assertNotNull(bulkRes);
        assertEquals("order_bulk123", bulkRes.getRazorpayOrderId());
        assertEquals(BigDecimal.valueOf(14500.00), bulkRes.getTotalAmount());

        // Mock Verification
        Payment p1 = Payment.builder()
                .paymentId("pay-1")
                .tripId("trip-1")
                .amount(BigDecimal.valueOf(10000.00))
                .organizationId(ambulanceOrgA)
                .paymentStatus(PaymentStatus.SUCCESS)
                .verificationStatus(VerificationStatus.PENDING)
                .build();

        Payment p2 = Payment.builder()
                .paymentId("pay-2")
                .tripId("trip-2")
                .amount(BigDecimal.valueOf(4500.00))
                .organizationId(ambulanceOrgB)
                .paymentStatus(PaymentStatus.SUCCESS)
                .verificationStatus(VerificationStatus.PENDING)
                .build();

        when(paymentRepository.findByRazorpayOrderId("order_bulk123")).thenReturn(List.of(p1, p2));
        when(settlementRepository.save(any(PaymentSettlement.class))).thenAnswer(invocation -> {
            PaymentSettlement ps = invocation.getArgument(0);
            ps.setSettlementId("settle-" + ps.getOrganizationId());
            return ps;
        });

        // Mock Security Context for SYSTEM_ADMIN role check
        Jwt jwt = mock(Jwt.class);
        when(jwt.getClaim("userId")).thenReturn(999L);
        when(jwt.getClaimAsStringList("roles")).thenReturn(List.of("SYSTEM_ADMIN"));

        Authentication authentication = mock(Authentication.class);
        when(authentication.getPrincipal()).thenReturn(jwt);

        SecurityContext securityContext = mock(SecurityContext.class);
        when(securityContext.getAuthentication()).thenReturn(authentication);
        SecurityContextHolder.setContext(securityContext);

        try {
            // Act: Admin verifies bulk payment
            paymentService.verifyBulkPayment(999L, "order_bulk123", new PaymentVerifyRequest(VerificationStatus.VERIFIED, "Verified bulk"));
        } finally {
            SecurityContextHolder.clearContext();
        }

        // Assert: Settlements generated split correctly
        verify(settlementRepository, times(2)).save(any(PaymentSettlement.class));
        verify(settlementPaymentRepository, times(2)).save(any());
    }

    @Test
    void testHospitalBulkPayment_DuplicatePaymentRejected() {
        // Arrange
        Organization hospital = new Organization();
        hospital.setOrganizationId(hospitalOrgId);
        hospital.setOrgType(OrgType.hospital);
        when(organizationRepository.findByUserId(hospitalUserId)).thenReturn(Optional.of(hospital));

        Trip trip1 = new Trip();
        trip1.setTripId("trip-1");
        trip1.setStatus(TripStatus.completed);
        trip1.setHospitalOrganizationId(hospitalOrgId);
        trip1.setHospitalNetworkStatus(HospitalNetworkStatus.IN_NETWORK);
        when(tripRepository.findById("trip-1")).thenReturn(Optional.of(trip1));

        // Mark trip as already successfully paid
        Payment existingPayment = Payment.builder()
                .paymentStatus(PaymentStatus.SUCCESS)
                .build();
        when(paymentRepository.findByTripId("trip-1")).thenReturn(Optional.of(existingPayment));

        BulkPaymentRequest bulkReq = BulkPaymentRequest.builder()
                .tripIds(List.of("trip-1"))
                .paymentMethod(PaymentMethod.RAZORPAY_APP)
                .build();

        // Act & Assert: Duplicate payment rejected
        assertThrows(BadRequestException.class, () -> paymentService.createBulkPayment(hospitalUserId, bulkReq));
    }

    @Test
    void testHospitalBulkPayment_InvalidHospitalTrip_ThrowsAccessDenied() {
        // Arrange
        Organization hospital = new Organization();
        hospital.setOrganizationId(hospitalOrgId);
        hospital.setOrgType(OrgType.hospital);
        when(organizationRepository.findByUserId(hospitalUserId)).thenReturn(Optional.of(hospital));

        Trip trip1 = new Trip();
        trip1.setTripId("trip-1");
        trip1.setStatus(TripStatus.completed);
        trip1.setHospitalOrganizationId("different-hospital");
        trip1.setHospitalNetworkStatus(HospitalNetworkStatus.IN_NETWORK);
        when(tripRepository.findById("trip-1")).thenReturn(Optional.of(trip1));

        BulkPaymentRequest bulkReq = BulkPaymentRequest.builder()
                .tripIds(List.of("trip-1"))
                .paymentMethod(PaymentMethod.RAZORPAY_APP)
                .build();

        // Act & Assert: Different destination hospital rejected
        assertThrows(AccessDeniedException.class, () -> paymentService.createBulkPayment(hospitalUserId, bulkReq));
    }

    @Test
    void testSettlement_MissingBankDetails_ThrowsBadRequest() {
        // Arrange
        Payment p1 = Payment.builder()
                .paymentId("pay-1")
                .tripId("trip-1")
                .amount(BigDecimal.valueOf(10000.00))
                .organizationId(ambulanceOrgA)
                .paymentStatus(PaymentStatus.SUCCESS)
                .verificationStatus(VerificationStatus.PENDING)
                .build();

        // Ambulance Org A has NO bank details registered
        when(bankDetailRepository.findByOrganizationId(ambulanceOrgA)).thenReturn(Collections.emptyList());

        // Act & Assert: Missing bank details throws error during verification/settlement trigger
        assertThrows(BadRequestException.class, () -> {
            settlementService.createSettlementsForPayments(List.of(p1), 999L);
        });
    }
}
