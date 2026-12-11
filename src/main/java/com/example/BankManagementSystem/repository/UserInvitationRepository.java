
package com.example.BankManagementSystem.repository;

import com.example.BankManagementSystem.entity.UserInvitation;
import com.example.BankManagementSystem.enums.InvitationStatus;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface UserInvitationRepository
        extends JpaRepository<UserInvitation, Long> {

    Optional<UserInvitation> findByInvitationTokenHash(String tokenHash);

    boolean existsByInvitationTokenHash(String tokenHash);

    List<UserInvitation> findByStaffIdAndStatus(
            Long staffId,
            InvitationStatus status
    );

    List<UserInvitation> findByCustomerIdAndStatus(
            Long customerId,
            InvitationStatus status
    );


}
