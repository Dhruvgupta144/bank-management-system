
package com.example.BankManagementSystem.service;

import com.example.BankManagementSystem.entity.Permission;
import com.example.BankManagementSystem.entity.Role;
import com.example.BankManagementSystem.entity.User;
import com.example.BankManagementSystem.repository.UserRepository;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
public class CustomUserDetailsService implements UserDetailsService {

    private final UserRepository userRepository;

    public CustomUserDetailsService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public UserDetails loadUserByUsername(String login) {

        User user = userRepository
                .findByUsernameOrEmail(login, login)
                .orElseThrow(() ->
                        new UsernameNotFoundException(
                                "User not found: " + login
                        )
                );

        List<GrantedAuthority> authorities = new ArrayList<>();

        // Load role and permission authorities
        for (Role role : user.getRoles()) {

            // Role authority: ROLE_ADMIN, ROLE_CUSTOMER, etc.
            authorities.add(
                    new SimpleGrantedAuthority(
                            "ROLE_" + role.getRoleName()
                    )
            );

            // Permission authorities: VIEW_ACCOUNT, DEPOSIT_MONEY, etc.
            for (Permission permission : role.getPermissions()) {

                authorities.add(
                        new SimpleGrantedAuthority(
                                permission.getPermissionName()
                        )
                );
            }
        }

        boolean active = "ACTIVE".equalsIgnoreCase(user.getStatus());

        boolean locked = "LOCKED".equalsIgnoreCase(user.getStatus());

        return org.springframework.security.core.userdetails.User
                .withUsername(user.getUsername())
                .password(user.getPasswordHash())
                .authorities(authorities)
                .disabled(!active && !locked)
                .accountLocked(locked)
                .build();
    }
}
