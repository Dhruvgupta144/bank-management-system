
package com.example.BankManagementSystem.service;

import com.example.BankManagementSystem.dto.LoginRequestDTO;
import com.example.BankManagementSystem.dto.LoginResponseDTO;
import com.example.BankManagementSystem.entity.Role;
import com.example.BankManagementSystem.entity.User;
import com.example.BankManagementSystem.repository.UserRepository;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

import java.util.Set;
import java.util.stream.Collectors;

@Service
public class AuthServiceImpl implements AuthService {

    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final UserRepository userRepository;

    public AuthServiceImpl(
            AuthenticationManager authenticationManager,
            JwtService jwtService,
            UserRepository userRepository) {

        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
        this.userRepository = userRepository;
    }

    @Override
    public LoginResponseDTO customerLogin(LoginRequestDTO request) {

        User user = authenticateUser(request);

        boolean isCustomer = user.getRoles().stream()
                .anyMatch(role ->
                        role.getRoleName().equals("CUSTOMER"));

        if (!isCustomer) {
            throw new IllegalArgumentException(
                    "Customer access is not allowed for this user");
        }

        return createLoginResponse(user);
    }

    @Override
    public LoginResponseDTO employeeLogin(LoginRequestDTO request) {

        User user = authenticateUser(request);

        boolean isEmployee = user.getRoles().stream()
                .anyMatch(role ->
                        Set.of("EMPLOYEE", "MANAGER", "ADMIN")
                                .contains(role.getRoleName()));

        if (!isEmployee) {
            throw new IllegalArgumentException(
                    "Employee access is not allowed for this user");
        }

        return createLoginResponse(user);
    }

    private User authenticateUser(LoginRequestDTO request) {

        Authentication authentication =
                authenticationManager.authenticate(
                        new UsernamePasswordAuthenticationToken(
                                request.getLogin(),
                                request.getPassword()
                        )
                );

        String username = authentication.getName();

        return userRepository.findByUsernameOrEmail(username, username)
                .orElseThrow(() ->
                        new IllegalArgumentException("User not found"));
    }

    private LoginResponseDTO createLoginResponse(User user) {

        String token = jwtService.generateToken(user.getUsername());

        Set<String> roles = user.getRoles().stream()
                .map(Role::getRoleName)
                .collect(Collectors.toSet());

        return new LoginResponseDTO(
                "Login successful",
                token,
                "Bearer",
                user.getUsername(),
                user.getEmail(),
                roles
        );
    }
}
