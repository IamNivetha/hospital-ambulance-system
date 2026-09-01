package com.lifeline.auth_service.login_attempt.repository;

import com.lifeline.auth_service.login_attempt.entity.LoginAttempt;
import com.lifeline.auth_service.login_attempt.entity.LoginAttemptStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;

public interface LoginAttemptRepository extends JpaRepository<LoginAttempt, Long> {

    List<LoginAttempt> findByIdentifierOrderByCreatedAtDesc(String identifier);

    long countByIdentifierAndStatusAndCreatedAtAfter(
            String identifier, LoginAttemptStatus status, LocalDateTime after);
}
