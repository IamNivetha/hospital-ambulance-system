package com.lifeline.lifeline_service.organization.repository;

import com.lifeline.lifeline_service.organization.entity.NgoRegistrationRequest;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface NgoRegistrationRequestRepository extends JpaRepository<NgoRegistrationRequest, String> {
}
