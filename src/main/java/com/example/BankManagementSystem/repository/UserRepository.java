
package com.example.BankManagementSystem.repository;

import com.example.BankManagementSystem.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    // Find user using username OR email
    Optional<User> findByUsernameOrEmail(String username, String email);

    // Check whether username already exists
    boolean existsByUsername(String username);

    // Check whether email already exists
    boolean existsByEmail(String email);

    boolean existsByCustomerId(Long customerId);

    boolean existsByStaffId(Long staffId);

    boolean existsByRoles_RoleName(String roleName);
}
