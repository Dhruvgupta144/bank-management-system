
package com.example.BankManagementSystem.service;

import com.example.BankManagementSystem.entity.Customer;
import com.example.BankManagementSystem.enums.CustomerStatus;
import com.example.BankManagementSystem.exception.ResourceNotFoundException;
import com.example.BankManagementSystem.exception.DuplicateResourceException;
import com.example.BankManagementSystem.repository.CustomerRepository;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Optional;

import org.springframework.transaction.annotation.Transactional;

import com.example.BankManagementSystem.dto.CustomerRequestDTO;
import com.example.BankManagementSystem.dto.CustomerResponseDTO;
import com.example.BankManagementSystem.dto.CustomerMapper;


@Service
@Transactional
public class CustomerService {

    private final CustomerRepository customerRepository;

    public CustomerService(CustomerRepository customerRepository) {
        this.customerRepository = customerRepository;
    }

    public CustomerResponseDTO registerCustomer(CustomerRequestDTO dto) {

        // 1. Convert DTO into Customer entity
        Customer customer = CustomerMapper.toEntity(dto);

        // 2. Check duplicate email
        if (customerRepository.existsByEmail(customer.getEmail())) {
            throw new DuplicateResourceException("Email already registered!");
        }

        // 3. Generate customer number
        // Use your existing customer number generation logic here.
        customer.setCustomerNumber(generateCustomerNumber());

        // 4. Save customer
        Customer savedCustomer = customerRepository.save(customer);

        // 5. Convert saved entity into Response DTO
        return CustomerMapper.toResponseDTO(savedCustomer);
    }

    @Transactional(readOnly = true)
    public List<CustomerResponseDTO> getAllCustomers() {

        // 1. Retrieve active customers from database
        List<Customer> customers =
                customerRepository.findByStatus(CustomerStatus.ACTIVE);

        // 2. Convert Entity list into DTO list
        return customers.stream()
                .map(CustomerMapper::toResponseDTO)
                .toList();
    }

    @Transactional(readOnly = true)
    public CustomerResponseDTO getCustomer(Long id) {
        Customer customer = customerRepository.findByIdAndStatus(id, CustomerStatus.ACTIVE)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Active customer not found: " + id)
                );
        // 2. Convert Entity into Response DTO
        return CustomerMapper.toResponseDTO(customer);
    }

    public CustomerResponseDTO updateCustomer(Long id, CustomerRequestDTO dto) {

        // 1. Find existing customer
        Customer existingCustomer = customerRepository
                .findByIdAndStatus(id, CustomerStatus.ACTIVE)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Active customer not found: " + id)
                );

        // 2. Check email uniqueness
        if (customerRepository.existsByEmailAndIdNot(
                dto.getEmail(), id)) {

            throw new DuplicateResourceException(
                    "Email already registered!"
            );
        }

        // 3. Update permitted fields
        existingCustomer.setFirstName(dto.getFirstName());
        existingCustomer.setLastName(dto.getLastName());
        existingCustomer.setEmail(dto.getEmail());
        existingCustomer.setPhone(dto.getPhone());
        existingCustomer.setAddress(dto.getAddress());
        existingCustomer.setDateOfBirth(dto.getDateOfBirth());

        // 4. Save updated customer
        Customer customer = customerRepository.save(existingCustomer);
        return CustomerMapper.toResponseDTO(customer);
    }

    public String deleteCustomer(Long id) {

        // 1. Find active customer
        Customer customer = customerRepository
                .findByIdAndStatus(id, CustomerStatus.ACTIVE)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Active customer not found: " + id
                        )
                );

        // 2. Change status
        customer.setStatus(CustomerStatus.INACTIVE);

        // 3. Save changes
        customerRepository.save(customer);

        // 4. Return success message
        return "Customer deactivated successfully!";
    }

    public String hardDeleteCustomer(Long id) {

        // 1. Find existing customer
        Customer existingCustomer = customerRepository
                .findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("customer not found: " + id)
                );


        // 2. delete customer permanently
        customerRepository.delete(existingCustomer);

        // 3. Return success message
        return "Customer permanently deleted successfully!";
    }

    private String generateCustomerNumber() {

        Optional<Customer> lastCustomer =
                customerRepository.findTopByOrderByIdDesc();

        long nextNumber = lastCustomer
                .map(customer -> customer.getId() + 1000)
                .orElse(1001L);

        return "CUST" + nextNumber;
    }

}
