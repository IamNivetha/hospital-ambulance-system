package com.lifeline.auth_service.permission.service;

import com.lifeline.auth_service.exception.ResourceNotFoundException;
import com.lifeline.auth_service.permission.dto.PermissionResponse;
import com.lifeline.auth_service.permission.entity.Permission;
import com.lifeline.auth_service.permission.repository.PermissionRepository;
import com.lifeline.auth_service.role.entity.Role;
import com.lifeline.auth_service.role.repository.RoleRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class PermissionService {

    private final PermissionRepository permissionRepository;
    private final RoleRepository roleRepository;

    public List<PermissionResponse> getAll() {
        return permissionRepository.findAll().stream().map(this::toResponse).collect(Collectors.toList());
    }

    public void grantToRole(Long roleId, String permissionName) {
        Role role = roleRepository.findById(roleId)
                .orElseThrow(() -> new ResourceNotFoundException("Role not found: " + roleId));
        Permission permission = permissionRepository.findByPermissionName(permissionName)
                .orElseThrow(() -> new ResourceNotFoundException("Permission not found: " + permissionName));
        role.getPermissions().add(permission);
        roleRepository.save(role);
    }

    public void revokeFromRole(Long roleId, String permissionName) {
        Role role = roleRepository.findById(roleId)
                .orElseThrow(() -> new ResourceNotFoundException("Role not found: " + roleId));
        role.getPermissions().removeIf(p -> p.getPermissionName().equalsIgnoreCase(permissionName));
        roleRepository.save(role);
    }

    private PermissionResponse toResponse(Permission permission) {
        return PermissionResponse.builder()
                .permissionId(permission.getPermissionId())
                .permissionName(permission.getPermissionName())
                .description(permission.getDescription())
                .build();
    }
}
