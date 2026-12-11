
package com.example.BankManagementSystem.controller;

import com.example.BankManagementSystem.dto.CustomerRegistrationRequestDTO;
import com.example.BankManagementSystem.dto.RegistrationResponseDTO;
import com.example.BankManagementSystem.dto.StaffRegistrationRequestDTO;
import com.example.BankManagementSystem.service.RegistrationService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class RegistrationController {

    private final RegistrationService registrationService;

    public RegistrationController(
            RegistrationService registrationService) {
        this.registrationService = registrationService;
    }

    @PostMapping("/customer/register")
    public ResponseEntity<RegistrationResponseDTO> registerCustomer(
            @Valid @RequestBody CustomerRegistrationRequestDTO request) {

        RegistrationResponseDTO response =
                registrationService.registerCustomer(request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    @PostMapping("/staff/register")
    public ResponseEntity<RegistrationResponseDTO> createStaff(
            @Valid @RequestBody StaffRegistrationRequestDTO request) {

        RegistrationResponseDTO response =
                registrationService.createStaff(request);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
}
