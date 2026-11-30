
package com.example.BankManagementSystem.repository;
import java.util.List;
import java.util.Optional;
import com.example.BankManagementSystem.enums.CustomerStatus;
import com.example.BankManagementSystem.entity.Customer;
import org.springframework.data.jpa.repository.JpaRepository;



public interface CustomerRepository extends JpaRepository<Customer, Long> {
    boolean existsByEmail(String email);
    boolean existsByEmailAndIdNot(String email, Long id);
    boolean existsByCustomerNumber(String customerNumber);

    List<Customer> findByStatus(CustomerStatus status);

    Optional<Customer> findByIdAndStatus(Long id, CustomerStatus status);

    Optional<Customer> findTopByOrderByIdDesc();

    Optional<Customer> findByCustomerNumber(String customerNumber);
}
