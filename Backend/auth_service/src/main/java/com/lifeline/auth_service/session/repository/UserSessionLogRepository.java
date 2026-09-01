package com.lifeline.auth_service.session.repository;

import com.lifeline.auth_service.session.entity.UserSessionLog;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface UserSessionLogRepository extends JpaRepository<UserSessionLog, String> {
    List<UserSessionLog> findByUserIdOrderByLoginTimeDesc(Long userId);
}
