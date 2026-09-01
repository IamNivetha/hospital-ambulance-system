package com.lifeline.auth_service.user.repository;

import com.lifeline.auth_service.user.entity.AppUser;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface AppUserRepository extends JpaRepository<AppUser, Long> {
    Optional<AppUser> findByLoginIdentifier(String loginIdentifier);
    Optional<AppUser> findByPublicId(String publicId);
    Optional<AppUser> findByPhone(String phone);
    Optional<AppUser> findByEmail(String email);
    boolean existsByLoginIdentifier(String loginIdentifier);
    boolean existsByPhone(String phone);
    boolean existsByEmail(String email);
}
