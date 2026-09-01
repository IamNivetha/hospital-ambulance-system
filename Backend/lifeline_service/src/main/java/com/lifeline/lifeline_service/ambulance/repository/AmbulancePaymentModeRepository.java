package com.lifeline.lifeline_service.ambulance.repository;

import com.lifeline.lifeline_service.ambulance.entity.AmbulancePaymentMode;
import com.lifeline.lifeline_service.ambulance.enums.PaymentMode;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface AmbulancePaymentModeRepository extends JpaRepository<AmbulancePaymentMode, Long> {

    List<AmbulancePaymentMode> findByOrganizationId(String organizationId);

    Optional<AmbulancePaymentMode> findByOrganizationIdAndPaymentModeId(
            String organizationId,
            Long paymentModeId
    );

    boolean existsByOrganizationIdAndPaymentMode(
            String organizationId,
            PaymentMode paymentMode
    );
}
