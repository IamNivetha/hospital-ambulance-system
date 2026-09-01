package com.lifeline.auth_service.role.controller;

import com.lifeline.auth_service.role.dto.AssignRoleRequest;
import com.lifeline.auth_service.role.dto.RoleResponse;
import com.lifeline.auth_service.role.service.RoleService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class RoleController {

    private final RoleService roleService;

    @GetMapping("/roles")
    public ResponseEntity<List<RoleResponse>> getAllRoles() {
        return ResponseEntity.ok(roleService.getAll());
    }

    @PostMapping("/users/{userId}/roles")
    public ResponseEntity<RoleResponse> assignRole(@PathVariable Long userId, @Valid @RequestBody AssignRoleRequest request) {
        return ResponseEntity.ok(roleService.assignRoleToUser(userId, request.getRoleName()));
    }

    @DeleteMapping("/users/{userId}/roles/{roleName}")
    public ResponseEntity<Void> removeRole(@PathVariable Long userId, @PathVariable String roleName) {
        roleService.removeRoleFromUser(userId, roleName);
        return ResponseEntity.noContent().build();
    }
}
