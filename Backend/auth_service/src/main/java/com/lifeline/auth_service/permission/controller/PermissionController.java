package com.lifeline.auth_service.permission.controller;

import com.lifeline.auth_service.permission.dto.PermissionResponse;
import com.lifeline.auth_service.permission.service.PermissionService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class PermissionController {

    private final PermissionService permissionService;

    @GetMapping("/permissions")
    public ResponseEntity<List<PermissionResponse>> getAll() {
        return ResponseEntity.ok(permissionService.getAll());
    }

    @PostMapping("/roles/{roleId}/permissions/{permissionName}")
    public ResponseEntity<Void> grant(@PathVariable Long roleId, @PathVariable String permissionName) {
        permissionService.grantToRole(roleId, permissionName);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/roles/{roleId}/permissions/{permissionName}")
    public ResponseEntity<Void> revoke(@PathVariable Long roleId, @PathVariable String permissionName) {
        permissionService.revokeFromRole(roleId, permissionName);
        return ResponseEntity.noContent().build();
    }
}
