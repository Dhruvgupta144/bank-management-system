
package com.example.BankManagementSystem.service;

import com.example.BankManagementSystem.dto.FirstAdminBootstrapRequestDTO;
import com.example.BankManagementSystem.entity.Role;
import com.example.BankManagementSystem.entity.Staff;
import com.example.BankManagementSystem.entity.User;
import com.example.BankManagementSystem.entity.SystemBootstrap;
import com.example.BankManagementSystem.repository.RoleRepository;
import com.example.BankManagementSystem.repository.StaffRepository;
import com.example.BankManagementSystem.repository.UserRepository;
import com.example.BankManagementSystem.repository.SystemBootstrapRepository;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.Set;

@Service
public class BootstrapService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final StaffRepository staffRepository;
    private final SystemBootstrapRepository systemBootstrapRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${app.security.bootstrap-secret}")
    private String bootstrapSecret;

    public BootstrapService(
            UserRepository userRepository,
            RoleRepository roleRepository,
            StaffRepository staffRepository,
            SystemBootstrapRepository systemBootstrapRepository,
            PasswordEncoder passwordEncoder) {

        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.staffRepository = staffRepository;
        this.systemBootstrapRepository = systemBootstrapRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public String createFirstAdmin(
            FirstAdminBootstrapRequestDTO request) {

        // 1. Lock the bootstrap record
        SystemBootstrap bootstrap = systemBootstrapRepository
                .findByIdForUpdate(1L)
                .orElseThrow(() ->
                        new IllegalStateException(
                                "Bootstrap record not found"));

        // 2. Check whether bootstrap is already completed
        if (bootstrap.isBootstrapCompleted()) {
            throw new IllegalStateException(
                    "System bootstrap has already been completed");
        }

        // 3. Additional Admin existence check
        if (userRepository.existsByRoles_RoleName("ADMIN")) {
            throw new IllegalStateException(
                    "An Admin account already exists");
        }

        // 4. Verify bootstrap secret
        boolean secretMatches = MessageDigest.isEqual(
                bootstrapSecret.getBytes(StandardCharsets.UTF_8),
                request.getBootstrapSecret().getBytes(StandardCharsets.UTF_8)
        );

        if (!secretMatches) {
            throw new IllegalArgumentException(
                    "Invalid bootstrap secret");
        }

        // 5. Check duplicate username and email
        if (userRepository.existsByUsername(request.getUsername())) {
            throw new IllegalArgumentException(
                    "Username already exists");
        }

        if (userRepository.existsByEmail(request.getEmail())) {
            throw new IllegalArgumentException(
                    "Email already exists");
        }

        if (staffRepository.existsByStaffNumber(
                request.getStaffNumber())) {
            throw new IllegalArgumentException(
                    "Staff number already exists");
        }

        if (staffRepository.existsByEmail(request.getEmail())) {
            throw new IllegalArgumentException(
                    "Staff email already exists");
        }

        // 6. Find ADMIN role
        Role adminRole = roleRepository.findByRoleName("ADMIN")
                .orElseThrow(() ->
                        new IllegalStateException(
                                "ADMIN role not found"));

        // 7. Create Staff profile
        Staff staff = new Staff();

        staff.setStaffNumber(request.getStaffNumber());
        staff.setFirstName(request.getFirstName());
        staff.setLastName(request.getLastName());
        staff.setEmail(request.getEmail());
        staff.setPhone(request.getPhone());
        staff.setDesignation(request.getDesignation());
        staff.setDepartment(request.getDepartment());
        staff.setStatus("ACTIVE");

        Staff savedStaff = staffRepository.save(staff);

        // 8. Create User account
        User user = new User();

        user.setUsername(request.getUsername());
        user.setEmail(request.getEmail());
        user.setPasswordHash(
                passwordEncoder.encode(request.getPassword()));

        user.setStaffId(savedStaff.getId());
        user.setCustomerId(null);
        user.setStatus("ACTIVE");

        user.setRoles(Set.of(adminRole));

        userRepository.save(user);

        // 9. Mark bootstrap as completed
        bootstrap.setBootstrapCompleted(true);
        systemBootstrapRepository.save(bootstrap);

        return "First Admin and Staff profile created successfully";
    }
}
