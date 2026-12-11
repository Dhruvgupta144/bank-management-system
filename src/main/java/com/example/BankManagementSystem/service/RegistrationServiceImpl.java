
package com.example.BankManagementSystem.service;

import com.example.BankManagementSystem.dto.CustomerRegistrationRequestDTO;
import com.example.BankManagementSystem.dto.RegistrationResponseDTO;
import com.example.BankManagementSystem.dto.StaffRegistrationRequestDTO;
import com.example.BankManagementSystem.entity.Customer;
import com.example.BankManagementSystem.entity.Role;
import com.example.BankManagementSystem.entity.User;
import com.example.BankManagementSystem.repository.CustomerRepository;
import com.example.BankManagementSystem.repository.RoleRepository;
import com.example.BankManagementSystem.repository.StaffRepository;
import com.example.BankManagementSystem.repository.UserRepository;
import com.example.BankManagementSystem.service.RegistrationService;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.example.BankManagementSystem.entity.Staff;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.access.AccessDeniedException;

import java.util.HashSet;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class RegistrationServiceImpl implements RegistrationService {

    private final CustomerRepository customerRepository;
    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;
    private final StaffRepository staffRepository;
    private final InvitationService invitationService;

    public RegistrationServiceImpl(
            CustomerRepository customerRepository,
            UserRepository userRepository,
            RoleRepository roleRepository,
            PasswordEncoder passwordEncoder,
            StaffRepository staffRepository,
            InvitationService invitationService) {

        this.customerRepository = customerRepository;
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.passwordEncoder = passwordEncoder;
        this.staffRepository = staffRepository;
        this.invitationService = invitationService;
    }

    @Override
    @Transactional
    public RegistrationResponseDTO registerCustomer(
            CustomerRegistrationRequestDTO request) {

        // 1. Find customer
        Customer customer = customerRepository
                .findByCustomerNumber(request.getCustomerNumber())
                .orElseThrow(() ->
                        new IllegalArgumentException("Customer not found"));

        // 2. Check customer status
        if (!"ACTIVE".equalsIgnoreCase(
                String.valueOf(customer.getStatus()))) {
            throw new IllegalArgumentException(
                    "Inactive customer cannot register");
        }

        // 3. Verify email
        if (!customer.getEmail().equalsIgnoreCase(request.getEmail())) {
            throw new IllegalArgumentException(
                    "Email does not match customer records");
        }

        // 4. Check existing customer login
        if (userRepository.existsByCustomerId(customer.getId())) {
            throw new IllegalArgumentException(
                    "Customer already has a login account");
        }

        // 5. Check username and email uniqueness
        if (userRepository.existsByUsername(request.getUsername())) {
            throw new IllegalArgumentException(
                    "Username is already taken");
        }

        if (userRepository.existsByEmail(request.getEmail())) {
            throw new IllegalArgumentException(
                    "Email is already registered");
        }

        // 6. Find CUSTOMER role
        Role customerRole = roleRepository.findByRoleName("CUSTOMER")
                .orElseThrow(() ->
                        new IllegalStateException(
                                "CUSTOMER role not found in database"));

        // 7. Create user
        User user = new User();

        user.setUsername(request.getUsername());
        user.setEmail(customer.getEmail());

        // Never store a plain-text password
        user.setPasswordHash(
                passwordEncoder.encode(request.getPassword()));

        user.setCustomerId(customer.getId());
        user.setStatus("ACTIVE");

        // 8. Assign role automatically
        user.setRoles(new HashSet<>());
        user.getRoles().add(customerRole);

        // 9. Save user
        userRepository.save(user);

        return new RegistrationResponseDTO(
                "Customer registration successful",
                user.getUsername(),
                customer.getCustomerNumber()
        );
    }



    @Override
    @Transactional
    public RegistrationResponseDTO createStaff(
            StaffRegistrationRequestDTO request) {

        // 1. Validate which role the logged-in user can assign
        String approvedRole = getAllowedStaffRole(request.getStaffRole());

        // 2. Check duplicate staff number
        if (staffRepository.existsByStaffNumber(request.getStaffNumber())) {
            throw new IllegalArgumentException(
                    "Staff number already exists"
            );
        }

        // 3. Check duplicate email
        if (staffRepository.existsByEmail(request.getEmail())) {
            throw new IllegalArgumentException(
                    "Staff email already exists"
            );
        }

        // 4. Create staff profile
        Staff staff = new Staff();

        staff.setStaffNumber(request.getStaffNumber());
        staff.setFirstName(request.getFirstName());
        staff.setLastName(request.getLastName());
        staff.setEmail(request.getEmail());
        staff.setPhone(request.getPhone());
        staff.setDesignation(request.getDesignation());
        staff.setDepartment(request.getDepartment());
        staff.setStatus("ACTIVE");

        // 5. Save staff profile
        Staff savedStaff = staffRepository.save(staff);

        // 6. Create invitation for this staff member
        invitationService.createStaffInvitation(
                savedStaff,
                approvedRole
        );

        // 7. Return response
        return new RegistrationResponseDTO(
                "Staff profile created successfully. Invitation created.",
                null,
                savedStaff.getStaffNumber()
        );
    }



    private String getAllowedStaffRole(String requestedRole) {

        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        // Step 1: Check authentication
        if (authentication == null || !authentication.isAuthenticated()) {
            throw new AccessDeniedException("Authentication required");
        }

        // Step 2: Get the logged-in user's authorities
        Set<String> authorities = authentication.getAuthorities()
                .stream()
                .map(GrantedAuthority::getAuthority)
                .collect(Collectors.toSet());

        // Step 3: Check Admin permission
        if (authorities.contains("ROLE_ADMIN")) {

            if (Set.of("ADMIN", "MANAGER", "EMPLOYEE")
                    .contains(requestedRole)) {
                return requestedRole;
            }
        }

        // Step 4: Check Manager permission
        if (authorities.contains("ROLE_MANAGER")) {

            if ("EMPLOYEE".equals(requestedRole)) {
                return "EMPLOYEE";
            }
        }

        // Step 5: Reject unauthorized requests
        throw new AccessDeniedException(
                "You are not authorized to create this staff role"
        );
    }


    private void validateCustomerCreationPermission() {

        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null || !authentication.isAuthenticated()) {
            throw new AccessDeniedException("Authentication required");
        }

        boolean allowed = authentication.getAuthorities()
                .stream()
                .map(GrantedAuthority::getAuthority)
                .anyMatch(role -> Set.of(
                        "ROLE_ADMIN",
                        "ROLE_MANAGER",
                        "ROLE_EMPLOYEE"
                ).contains(role));

        if (!allowed) {
            throw new AccessDeniedException(
                    "You are not authorized to create customers"
            );
        }
    }


}
