package com.lifeline.auth_service.identity.repository;

import com.lifeline.auth_service.identity.entity.IdentityType;
import com.lifeline.auth_service.identity.entity.UserIdentityVerification;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UserIdentityVerificationRepository extends JpaRepository<UserIdentityVerification, Long> {
    Optional<UserIdentityVerification> findByUserIdAndIdentityType(Long userId, IdentityType identityType);
}
