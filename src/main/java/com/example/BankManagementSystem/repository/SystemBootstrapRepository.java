
package com.example.BankManagementSystem.repository;

import com.example.BankManagementSystem.entity.SystemBootstrap;

import jakarta.persistence.LockModeType;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface SystemBootstrapRepository
        extends JpaRepository<SystemBootstrap, Long> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT s FROM SystemBootstrap s WHERE s.id = :id")
    Optional<SystemBootstrap> findByIdForUpdate(@Param("id") Long id);
}
