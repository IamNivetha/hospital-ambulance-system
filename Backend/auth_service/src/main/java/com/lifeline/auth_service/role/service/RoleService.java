package com.lifeline.auth_service.role.service;

import com.lifeline.auth_service.exception.ResourceNotFoundException;
import com.lifeline.auth_service.permission.entity.Permission;
import com.lifeline.auth_service.role.dto.RoleResponse;
import com.lifeline.auth_service.role.entity.Role;
import com.lifeline.auth_service.role.repository.RoleRepository;
import com.lifeline.auth_service.user.entity.AppUser;
import com.lifeline.auth_service.user.repository.AppUserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class RoleService {

    private final RoleRepository roleRepository;
    private final AppUserRepository appUserRepository;

    public List<RoleResponse> getAll() {
        return roleRepository.findAll().stream().map(this::toResponse).collect(Collectors.toList());
    }

    public RoleResponse assignRoleToUser(Long userId, String roleName) {
        AppUser user = appUserRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + userId));
        Role role = roleRepository.findByRoleName(roleName)
                .orElseThrow(() -> new ResourceNotFoundException("Role not found: " + roleName));

        user.getRoles().add(role);
        appUserRepository.save(user);
        return toResponse(role);
    }

    public void removeRoleFromUser(Long userId, String roleName) {
        AppUser user = appUserRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + userId));
        user.getRoles().removeIf(r -> r.getRoleName().equalsIgnoreCase(roleName));
        appUserRepository.save(user);
    }

    private RoleResponse toResponse(Role role) {
        return RoleResponse.builder()
                .roleId(role.getRoleId())
                .roleName(role.getRoleName())
                .permissions(role.getPermissions().stream().map(Permission::getPermissionName).collect(Collectors.toSet()))
                .build();
    }
}
