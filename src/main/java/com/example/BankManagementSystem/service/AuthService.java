
package com.example.BankManagementSystem.service;

import com.example.BankManagementSystem.dto.LoginRequestDTO;
import com.example.BankManagementSystem.dto.LoginResponseDTO;

public interface AuthService {

    LoginResponseDTO customerLogin(LoginRequestDTO request);

    LoginResponseDTO employeeLogin(LoginRequestDTO request);
}
