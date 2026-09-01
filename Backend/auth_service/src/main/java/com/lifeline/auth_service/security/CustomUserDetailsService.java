package com.lifeline.auth_service.security;

import com.lifeline.auth_service.user.entity.AppUser;
import com.lifeline.auth_service.user.repository.AppUserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CustomUserDetailsService implements UserDetailsService {

    private final AppUserRepository appUserRepository;

    @Override
    public UserDetails loadUserByUsername(String loginIdentifier) throws UsernameNotFoundException {
        AppUser appUser = appUserRepository.findByLoginIdentifier(loginIdentifier)
                .orElseThrow(() -> new UsernameNotFoundException("No user found with identifier: " + loginIdentifier));

        List<GrantedAuthority> authorities = appUser.getRoles().stream()
                .map(role -> new SimpleGrantedAuthority("ROLE_" + role.getRoleName()))
                .collect(Collectors.toList());

        return new User(
                appUser.getLoginIdentifier(),
                appUser.getPasswordHash(),
                appUser.getAccountStatus() == com.lifeline.auth_service.user.entity.AccountStatus.ACTIVE,
                true,
                true,
                appUser.getAccountStatus() != com.lifeline.auth_service.user.entity.AccountStatus.LOCKED,
                authorities
        );
    }
}
