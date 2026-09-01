package com.lifeline.lifeline_service.driver.service;

import com.lifeline.lifeline_service.ambulance.entity.Ambulance;
import com.lifeline.lifeline_service.ambulance.repository.AmbulanceRepository;
import com.lifeline.lifeline_service.common.exception.ResourceNotFoundException;
import com.lifeline.lifeline_service.driver.dto.*;
import com.lifeline.lifeline_service.driver.entity.AmbulanceDriverHistory;
import com.lifeline.lifeline_service.driver.entity.Driver;
import com.lifeline.lifeline_service.driver.entity.DriverOfflineLog;
import com.lifeline.lifeline_service.driver.entity.DriverShiftHistory;
import com.lifeline.lifeline_service.driver.enums.AssignmentStatus;
import com.lifeline.lifeline_service.driver.enums.DriverRegistrationStatus;
import com.lifeline.lifeline_service.driver.enums.DriverStatus;
import com.lifeline.lifeline_service.driver.enums.ShiftStatus;
import com.lifeline.lifeline_service.driver.mapper.ShiftMapper;
import com.lifeline.lifeline_service.driver.repository.AmbulanceDriverHistoryRepository;
import com.lifeline.lifeline_service.driver.repository.DriverOfflineLogRepository;
import com.lifeline.lifeline_service.driver.repository.DriverRepository;
import com.lifeline.lifeline_service.driver.repository.DriverShiftHistoryRepository;
import com.lifeline.lifeline_service.exception.BadRequestException;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class DriverShiftService {

    private final DriverRepository driverRepository;
    private final AmbulanceRepository ambulanceRepository;
    private final AmbulanceDriverHistoryRepository driverHistoryRepository;
    private final DriverShiftHistoryRepository shiftHistoryRepository;
    private final DriverOfflineLogRepository offlineLogRepository;
    private final ShiftMapper mapper;

    @Transactional
    public AmbulanceAssignmentResponse assignAmbulance(Long userId, AmbulanceAssignmentRequest request) {
        Driver driver = getApprovedDriver(userId);

        Ambulance ambulance = ambulanceRepository.findById(request.getAmbulanceId())
                .orElseThrow(() -> new ResourceNotFoundException("Ambulance not found: " + request.getAmbulanceId()));

        if (!ambulance.getOrganizationId().equals(driver.getOrganizationId())) {
            throw new AccessDeniedException("This vehicle belongs to another organization");
        }

        // Check if ambulance already has an active assignment
        Optional<AmbulanceDriverHistory> activeAmbAssign = driverHistoryRepository
                .findByAmbulanceIdAndAssignmentStatus(ambulance.getAmbulanceId(), AssignmentStatus.ACTIVE);

        if (activeAmbAssign.isPresent()) {
            AmbulanceDriverHistory existing = activeAmbAssign.get();
            if (existing.getDriverId().equals(driver.getDriverId())) {
                return mapper.toResponse(existing);
            }
            throw new BadRequestException("This ambulance is already actively assigned to another driver");
        }

        // Release current active vehicle assignment for this driver (if any)
        driverHistoryRepository.findByDriverIdAndAssignmentStatus(driver.getDriverId(), AssignmentStatus.ACTIVE)
                .ifPresent(existing -> {
                    existing.setReleasedAt(LocalDateTime.now());
                    existing.setAssignmentStatus(AssignmentStatus.RELEASED);
                    existing.setReleaseReason("Swapped to a new vehicle");
                    driverHistoryRepository.save(existing);
                });

        AmbulanceDriverHistory assignment = AmbulanceDriverHistory.builder()
                .driverId(driver.getDriverId())
                .ambulanceId(ambulance.getAmbulanceId())
                .assignmentStatus(AssignmentStatus.ACTIVE)
                .build();

        return mapper.toResponse(driverHistoryRepository.save(assignment));
    }

    @Transactional
    public void releaseAmbulance(Long userId, AmbulanceReleaseRequest request) {
        Driver driver = getApprovedDriver(userId);

        AmbulanceDriverHistory activeAssign = driverHistoryRepository
                .findByDriverIdAndAssignmentStatus(driver.getDriverId(), AssignmentStatus.ACTIVE)
                .orElseThrow(() -> new BadRequestException("No active vehicle assignment found for current driver"));

        activeAssign.setReleasedAt(LocalDateTime.now());
        activeAssign.setAssignmentStatus(AssignmentStatus.RELEASED);
        activeAssign.setReleaseReason(request.getReleaseReason() != null ? request.getReleaseReason() : "Released manually");
        driverHistoryRepository.save(activeAssign);
    }

    @Transactional
    public ShiftResponse startShift(Long userId, ShiftStartRequest request) {
        Driver driver = getApprovedDriver(userId);

        // Verify no active shift exists
        if (shiftHistoryRepository.findByDriverIdAndShiftStatus(driver.getDriverId(), ShiftStatus.ACTIVE).isPresent()) {
            throw new BadRequestException("An active shift is already in progress for this driver");
        }

        // Check if there is an active vehicle assignment to bind automatically
        String ambulanceId = driverHistoryRepository
                .findByDriverIdAndAssignmentStatus(driver.getDriverId(), AssignmentStatus.ACTIVE)
                .map(AmbulanceDriverHistory::getAmbulanceId)
                .orElse(null);

        DriverShiftHistory shift = DriverShiftHistory.builder()
                .driverId(driver.getDriverId())
                .ambulanceId(ambulanceId)
                .shiftDate(LocalDate.now())
                .shiftStartTime(LocalDateTime.now())
                .shiftType(request.getShiftType())
                .shiftStatus(ShiftStatus.ACTIVE)
                .build();

        // Also toggle driver status to ONLINE when starting shift
        driver.setStatus(DriverStatus.ONLINE);
        driverRepository.save(driver);

        return mapper.toResponse(shiftHistoryRepository.save(shift));
    }

    @Transactional
    public ShiftResponse completeShift(Long userId) {
        Driver driver = getApprovedDriver(userId);

        DriverShiftHistory shift = shiftHistoryRepository
                .findByDriverIdAndShiftStatus(driver.getDriverId(), ShiftStatus.ACTIVE)
                .orElseThrow(() -> new BadRequestException("No active shift found to complete"));

        LocalDateTime endTime = LocalDateTime.now();
        shift.setShiftEndTime(endTime);
        shift.setShiftStatus(ShiftStatus.COMPLETED);

        // Compute total hours
        double durationMinutes = Duration.between(shift.getShiftStartTime(), endTime).toMinutes();
        BigDecimal totalHours = BigDecimal.valueOf(durationMinutes / 60.0).setScale(2, RoundingMode.HALF_UP);
        shift.setTotalHours(totalHours);

        // Toggle driver status to OFFLINE when shift ends
        driver.setStatus(DriverStatus.OFFLINE);
        driverRepository.save(driver);

        return mapper.toResponse(shiftHistoryRepository.save(shift));
    }

    @Transactional
    public ShiftResponse cancelShift(Long userId) {
        Driver driver = getApprovedDriver(userId);

        DriverShiftHistory shift = shiftHistoryRepository
                .findByDriverIdAndShiftStatus(driver.getDriverId(), ShiftStatus.ACTIVE)
                .orElseThrow(() -> new BadRequestException("No active shift found to cancel"));

        shift.setShiftEndTime(LocalDateTime.now());
        shift.setShiftStatus(ShiftStatus.CANCELLED);
        shift.setTotalHours(BigDecimal.ZERO);

        driver.setStatus(DriverStatus.OFFLINE);
        driverRepository.save(driver);

        return mapper.toResponse(shiftHistoryRepository.save(shift));
    }

    @Transactional
    public DriverOfflineResponse goOffline(Long userId, DriverOfflineRequest request) {
        Driver driver = getApprovedDriver(userId);

        // Check if there is already an unclosed offline log
        DriverOfflineLog log = offlineLogRepository
                .findByDriverIdAndCameOnlineAtIsNull(driver.getDriverId())
                .orElseGet(() -> {
                    DriverOfflineLog newLog = DriverOfflineLog.builder()
                            .driverId(driver.getDriverId())
                            .reason(request.getReason())
                            .reasonDetail(request.getReasonDetail())
                            .build();
                    return offlineLogRepository.save(newLog);
                });

        driver.setStatus(DriverStatus.OFFLINE);
        driverRepository.save(driver);

        return mapper.toResponse(log);
    }

    @Transactional
    public void goOnline(Long userId) {
        Driver driver = getApprovedDriver(userId);

        driver.setStatus(DriverStatus.ONLINE);
        driverRepository.save(driver);

        // Close any active offline log
        offlineLogRepository.findByDriverIdAndCameOnlineAtIsNull(driver.getDriverId())
                .ifPresent(log -> {
                    log.setCameOnlineAt(LocalDateTime.now());
                    offlineLogRepository.save(log);
                });
    }

    private Driver getApprovedDriver(Long userId) {
        Driver driver = driverRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Driver profile not found for current user"));

        if (driver.getRegistrationStatus() != DriverRegistrationStatus.APPROVED) {
            throw new BadRequestException("Your driver profile must be approved by your organization administrator first");
        }

        return driver;
    }
}
