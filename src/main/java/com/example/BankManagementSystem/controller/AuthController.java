
package com.example.BankManagementSystem.controller;

import com.example.BankManagementSystem.dto.AcceptInvitationRequestDTO;
import com.example.BankManagementSystem.dto.LoginRequestDTO;
import com.example.BankManagementSystem.dto.LoginResponseDTO;
import com.example.BankManagementSystem.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.example.BankManagementSystem.service.InvitationService;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;
    private final InvitationService invitationService;
    public AuthController(AuthService authService,
                          InvitationService invitationService) {
        this.authService = authService;
        this.invitationService = invitationService;
    }

    // Customer Login
    @PostMapping("/customer/login")
    public ResponseEntity<LoginResponseDTO> customerLogin(
            @Valid @RequestBody LoginRequestDTO request) {

        LoginResponseDTO response =
                authService.customerLogin(request);

        return ResponseEntity.ok(response);
    }

    // Employee Login
    @PostMapping("/staff/login")
    public ResponseEntity<LoginResponseDTO> employeeLogin(
            @Valid @RequestBody LoginRequestDTO request) {

        LoginResponseDTO response =
                authService.employeeLogin(request);

        return ResponseEntity.ok(response);
    }

    @PostMapping("/invitations/accept")
    public ResponseEntity<Map<String, String>> acceptInvitation(
            @Valid @RequestBody AcceptInvitationRequestDTO request) {

        String message = invitationService.acceptInvitation(request);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(Map.of("message", message));
    }
}
