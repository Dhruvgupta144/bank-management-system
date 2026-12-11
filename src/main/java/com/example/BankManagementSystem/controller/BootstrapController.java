
package com.example.BankManagementSystem.controller;

import com.example.BankManagementSystem.dto.FirstAdminBootstrapRequestDTO;
import com.example.BankManagementSystem.service.BootstrapService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/bootstrap")
public class BootstrapController {

    private final BootstrapService bootstrapService;

    public BootstrapController(BootstrapService bootstrapService) {
        this.bootstrapService = bootstrapService;
    }

    @PostMapping("/first-admin")
    public ResponseEntity<Map<String, String>> createFirstAdmin(
            @Valid @RequestBody FirstAdminBootstrapRequestDTO request) {

        String message = bootstrapService.createFirstAdmin(request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(Map.of("message", message));
    }
}
