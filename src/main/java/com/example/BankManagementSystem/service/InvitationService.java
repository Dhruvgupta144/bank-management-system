
package com.example.BankManagementSystem.service;

import com.example.BankManagementSystem.dto.AcceptInvitationRequestDTO;
import com.example.BankManagementSystem.entity.Role;
import com.example.BankManagementSystem.entity.Staff;
import com.example.BankManagementSystem.entity.User;
import com.example.BankManagementSystem.entity.UserInvitation;
import com.example.BankManagementSystem.enums.InvitationStatus;
import com.example.BankManagementSystem.enums.InvitationType;
import com.example.BankManagementSystem.repository.RoleRepository;
import com.example.BankManagementSystem.repository.StaffRepository;
import com.example.BankManagementSystem.repository.UserInvitationRepository;
import com.example.BankManagementSystem.repository.UserRepository;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;

@Service
public class InvitationService {

    private final UserInvitationRepository invitationRepository;
    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final InvitationTokenService tokenService;
    private final EmailService emailService;
    private final PasswordEncoder passwordEncoder;
    private final StaffRepository staffRepository;

    // Constructor Injection
    public InvitationService(
            UserInvitationRepository invitationRepository,
            UserRepository userRepository,
            RoleRepository roleRepository,
            InvitationTokenService tokenService,
            EmailService emailService,
            PasswordEncoder passwordEncoder,
            StaffRepository staffRepository) {

        this.invitationRepository = invitationRepository;
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.tokenService = tokenService;
        this.emailService = emailService;
        this.passwordEncoder = passwordEncoder;
        this.staffRepository = staffRepository;
    }

    // Create Staff Invitation
    @Transactional
    public String createStaffInvitation(
            Staff staff,
            String approvedRole) {

        // 1. Check authentication
        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null
                || !authentication.isAuthenticated()
                || authentication instanceof AnonymousAuthenticationToken) {

            throw new AccessDeniedException(
                    "Authentication required to create invitation"
            );
        }

        // 2. Find inviter
        User inviter = userRepository
                .findByUsernameOrEmail(
                        authentication.getName(),
                        authentication.getName()
                )
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Inviting user not found"
                        )
                );

        // 3. Validate staff profile
        if (staff == null || staff.getId() == null) {
            throw new IllegalArgumentException(
                    "Valid saved staff profile is required"
            );
        }

        // 4. Check existing invitations
        checkExistingStaffInvitation(staff.getId());

        // 5. Find approved role
        Role role = roleRepository
                .findByRoleName(approvedRole)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Role not found: " + approvedRole
                        )
                );

        // 6. Generate original token
        String token = tokenService.generateToken();

        // 7. Hash token
        String tokenHash = tokenService.hashToken(token);

        // 8. Create invitation
        UserInvitation invitation = new UserInvitation();

        invitation.setInvitationTokenHash(tokenHash);
        invitation.setInvitationType(InvitationType.STAFF);
        invitation.setStaffId(staff.getId());
        invitation.setCustomerId(null);
        invitation.setInvitedByUserId(inviter.getId());
        invitation.setRoleId(role.getId());
        invitation.setExpiresAt(LocalDateTime.now().plusHours(24));
        invitation.setStatus(InvitationStatus.PENDING);

        // 9. Save invitation
        invitationRepository.save(invitation);

        // 10. Send email
        emailService.sendStaffInvitation(
                staff.getEmail(),
                staff.getFirstName(),
                token
        );

        return token;
    }

    // Check duplicate and expired invitations
    private void checkExistingStaffInvitation(Long staffId) {

        List<UserInvitation> invitations =
                invitationRepository.findByStaffIdAndStatus(
                        staffId,
                        InvitationStatus.PENDING
                );

        LocalDateTime now = LocalDateTime.now();

        for (UserInvitation invitation : invitations) {

            if (!invitation.getExpiresAt().isAfter(now)) {

                invitation.setStatus(InvitationStatus.EXPIRED);
                invitationRepository.save(invitation);

            } else {

                throw new IllegalStateException(
                        "An active invitation already exists for this staff member"
                );
            }
        }
    }

    // Accept Staff Invitation
    @Transactional
    public String acceptInvitation(AcceptInvitationRequestDTO request) {

        // 1. Hash received token
        String tokenHash = tokenService.hashToken(
                request.getInvitationToken()
        );

        // 2. Find invitation
        UserInvitation invitation = invitationRepository
                .findByInvitationTokenHash(tokenHash)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Invalid invitation token"
                        )
                );

        // 3. Check invitation status
        if (invitation.getStatus() != InvitationStatus.PENDING) {
            throw new IllegalStateException(
                    "Invitation is no longer valid"
            );
        }

        // 4. Check expiry
        if (!invitation.getExpiresAt().isAfter(LocalDateTime.now())) {

            invitation.setStatus(InvitationStatus.EXPIRED);
            invitationRepository.save(invitation);

            return "Invitation has expired. Please request a new invitation.";
        }

        // 5. Check invitation type
        if (invitation.getInvitationType() != InvitationType.STAFF) {
            throw new IllegalArgumentException(
                    "Invalid staff invitation"
            );
        }

        // 6. Check username uniqueness
        if (userRepository.existsByUsername(request.getUsername())) {
            throw new IllegalArgumentException(
                    "Username already exists"
            );
        }

        // 7. Find staff profile
        Long staffId = invitation.getStaffId();

        if (staffId == null || userRepository.existsByStaffId(staffId)) {
            throw new IllegalStateException(
                    "Staff profile already has a user account or is invalid"
            );
        }

        Staff staff = staffRepository.findById(staffId)
                .orElseThrow(() ->
                        new IllegalStateException(
                                "Staff profile not found"
                        )
                );

        // 8. Check email uniqueness
        if (userRepository.existsByEmail(staff.getEmail())) {
            throw new IllegalArgumentException(
                    "Email is already registered"
            );
        }

        // 9. Retrieve approved role
        Role role = roleRepository.findById(invitation.getRoleId())
                .orElseThrow(() ->
                        new IllegalStateException(
                                "Assigned role not found"
                        )
                );

        // 10. Create user account
        User user = new User();

        user.setUsername(request.getUsername());
        user.setEmail(staff.getEmail());

        user.setPasswordHash(
                passwordEncoder.encode(request.getPassword())
        );

        user.setStaffId(staffId);
        user.setCustomerId(null);
        user.setStatus("ACTIVE");
        user.setRoles(Set.of(role));

        userRepository.save(user);

        // 11. Mark invitation as accepted
        invitation.setStatus(InvitationStatus.ACCEPTED);
        invitation.setUsedAt(LocalDateTime.now());

        invitationRepository.save(invitation);

        return "Invitation accepted. Your account has been created successfully.";
    }
}
