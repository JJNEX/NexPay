
package com.nexpay.auth_service.user.controller;

import java.util.List;
import java.util.UUID;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.parameters.P;
import org.springframework.web.bind.annotation.*;

import com.nexpay.auth_service.user.dto.UpdateProfileRequest;
import com.nexpay.auth_service.user.dto.UserResponse;
import com.nexpay.auth_service.user.service.InterfaceUserService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/users")
@RequiredArgsConstructor
public class UserController {

    private final InterfaceUserService userService;

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<UserResponse>> findAll() {
        return ResponseEntity.ok(userService.findAll());
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN') or principal.userId == #id")
    public ResponseEntity<UserResponse> findById(
            @PathVariable @P("id") UUID id) {

        return ResponseEntity.ok(userService.findById(id));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN') or principal.userId == #id")
    public ResponseEntity<UserResponse> update(
            @PathVariable @P("id") UUID id,
            @Valid @RequestBody UpdateProfileRequest request) {

        return ResponseEntity.ok(userService.update(id, request));
    }

    @PatchMapping("/{id}/activate")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<UserResponse> activate(
            @PathVariable UUID id) {

        return ResponseEntity.ok(userService.activate(id));
    }

    @PatchMapping("/{id}/deactivate")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<UserResponse> deactivate(
            @PathVariable UUID id) {

        return ResponseEntity.ok(userService.deactivate(id));
    }
}
