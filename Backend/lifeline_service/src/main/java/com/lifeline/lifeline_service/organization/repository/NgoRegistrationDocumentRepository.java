package com.lifeline.lifeline_service.organization.repository;

import com.lifeline.lifeline_service.organization.entity.NgoRegistrationDocument;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface NgoRegistrationDocumentRepository extends JpaRepository<NgoRegistrationDocument, String> {
    List<NgoRegistrationDocument> findByRegistrationRequestId(String registrationRequestId);
}
