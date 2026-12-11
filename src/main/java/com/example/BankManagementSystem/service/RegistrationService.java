package com.example.BankManagementSystem.service;

import com.example.BankManagementSystem.dto.CustomerRegistrationRequestDTO;
import com.example.BankManagementSystem.dto.StaffRegistrationRequestDTO;
import com.example.BankManagementSystem.dto.RegistrationResponseDTO;

public interface RegistrationService {

    // Customer login registration
    RegistrationResponseDTO registerCustomer(
            CustomerRegistrationRequestDTO request
    );

    // Staff profile creation
    RegistrationResponseDTO createStaff(
            StaffRegistrationRequestDTO request
    );
}