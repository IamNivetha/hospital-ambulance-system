package com.lifeline.lifeline_service.organization.repository;

import com.lifeline.lifeline_service.organization.entity.OrganizationBankDetail;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface OrganizationBankDetailRepository extends JpaRepository<OrganizationBankDetail, String> {

    List<OrganizationBankDetail> findByOrganizationId(String organizationId);

    @Modifying
    @Query("UPDATE OrganizationBankDetail bd SET bd.isPrimary = false WHERE bd.organizationId = :organizationId")
    int clearPrimaryStatusForOrganization(String organizationId);
}
