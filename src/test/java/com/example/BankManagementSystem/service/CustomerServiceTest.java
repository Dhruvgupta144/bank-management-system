package com.example.BankManagementSystem.service;

import com.example.BankManagementSystem.repository.CustomerRepository;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import com.example.BankManagementSystem.dto.CustomerRequestDTO;
import com.example.BankManagementSystem.dto.CustomerResponseDTO;
import com.example.BankManagementSystem.entity.Customer;
import com.example.BankManagementSystem.enums.CustomerStatus;
import com.example.BankManagementSystem.exception.DuplicateResourceException;
import com.example.BankManagementSystem.exception.ResourceNotFoundException;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;



@ExtendWith(MockitoExtension.class)
class CustomerServiceTest {

    @Mock
    private CustomerRepository customerRepository;

    @InjectMocks
    private CustomerService customerService;

    @Test
    void registerCustomer_ShouldReturnCustomer_WhenRegistrationIsSuccessful() {

        // Arrange: Prepare test data
        CustomerRequestDTO dto = new CustomerRequestDTO();

        dto.setFirstName("Rahul");
        dto.setLastName("Sharma");
        dto.setEmail("rahul@gmail.com");
        dto.setPhone("9876543210");
        dto.setDateOfBirth(LocalDate.of(2000, 5, 15));
        dto.setAddress("Bhopal");

        // Mock repository behaviour
        when(customerRepository.existsByEmail(dto.getEmail()))
                .thenReturn(false);

        when(customerRepository.save(any(Customer.class)))
                .thenAnswer(invocation -> {
                    Customer customer = invocation.getArgument(0);
                    customer.setId(1L);
                    customer.setCustomerNumber("CUST1001");
                    return customer;
                });

        // Act: Execute the actual service method
        CustomerResponseDTO response =
                customerService.registerCustomer(dto);

        // Assert: Verify the result
        assertNotNull(response);
        assertEquals("CUST1001", response.getCustomerNumber());
        assertEquals("Rahul", response.getFirstName());
        assertEquals("rahul@gmail.com", response.getEmail());

        // Verify repository interactions
        verify(customerRepository).existsByEmail("rahul@gmail.com");
        verify(customerRepository).save(any(Customer.class));
    }
    @Test
    void registerCustomer_ShouldThrowException_WhenEmailAlreadyExists() {

        // Arrange
        CustomerRequestDTO dto = new CustomerRequestDTO();

        dto.setFirstName("Rahul");
        dto.setLastName("Sharma");
        dto.setEmail("rahul@gmail.com");
        dto.setPhone("9876543210");
        dto.setDateOfBirth(LocalDate.of(2000, 5, 15));
        dto.setAddress("Bhopal");

        when(customerRepository.existsByEmail(dto.getEmail()))
                .thenReturn(true);

        // Act and Assert
        assertThrows(
                DuplicateResourceException.class,
                () -> customerService.registerCustomer(dto)
        );

        // Verify customer was not saved
        verify(customerRepository, never()).save(any(Customer.class));
    }

    private CustomerRequestDTO createCustomerDTO() {
        CustomerRequestDTO dto = new CustomerRequestDTO();

        dto.setFirstName("Rahul");
        dto.setLastName("Sharma");
        dto.setEmail("rahul@gmail.com");
        dto.setPhone("9876543210");
        dto.setDateOfBirth(LocalDate.of(2000, 5, 15));
        dto.setAddress("Bhopal");

        return dto;
    }

    private Customer createCustomer() {
        Customer customer = new Customer();

        customer.setId(1L);
        customer.setCustomerNumber("CUST1001");
        customer.setFirstName("Rahul");
        customer.setLastName("Sharma");
        customer.setEmail("rahul@gmail.com");
        customer.setPhone("9876543210");
        customer.setDateOfBirth(LocalDate.of(2000, 5, 15));
        customer.setAddress("Bhopal");
        customer.setStatus(CustomerStatus.ACTIVE);

        return customer;
    }

    @Test
    void getAllCustomers_ShouldReturnActiveCustomers() {

        Customer customer = createCustomer();

        when(customerRepository.findByStatus(CustomerStatus.ACTIVE))
                .thenReturn(List.of(customer));

        List<CustomerResponseDTO> response =
                customerService.getAllCustomers();

        assertEquals(1, response.size());
        assertEquals("Rahul", response.get(0).getFirstName());
        assertEquals("CUST1001", response.get(0).getCustomerNumber());
    }

    @Test
    void getAllCustomers_ShouldReturnEmptyList() {

        when(customerRepository.findByStatus(CustomerStatus.ACTIVE))
                .thenReturn(List.of());

        List<CustomerResponseDTO> response =
                customerService.getAllCustomers();

        assertNotNull(response);
        assertTrue(response.isEmpty());
    }

    @Test
    void getCustomer_ShouldReturnCustomer_WhenIdExists() {

        Customer customer = createCustomer();

        when(customerRepository.findByIdAndStatus(
                1L, CustomerStatus.ACTIVE))
                .thenReturn(Optional.of(customer));

        CustomerResponseDTO response =
                customerService.getCustomer(1L);

        assertNotNull(response);
        assertEquals("Rahul", response.getFirstName());
        assertEquals("CUST1001", response.getCustomerNumber());
    }

    @Test
    void getCustomer_ShouldThrowException_WhenIdDoesNotExist() {

        when(customerRepository.findByIdAndStatus(
                99L, CustomerStatus.ACTIVE))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> customerService.getCustomer(99L)
        );
    }

    @Test
    void getCustomer_ShouldThrowException_WhenCustomerIsInactive() {

        when(customerRepository.findByIdAndStatus(
                1L, CustomerStatus.ACTIVE))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> customerService.getCustomer(1L)
        );
    }

    @Test
    void updateCustomer_ShouldUpdateDetails_WhenRequestIsValid() {

        Customer existingCustomer = createCustomer();
        CustomerRequestDTO dto = createCustomerDTO();

        dto.setFirstName("Amit");
        dto.setEmail("amit@gmail.com");

        when(customerRepository.findByIdAndStatus(
                1L, CustomerStatus.ACTIVE))
                .thenReturn(Optional.of(existingCustomer));

        when(customerRepository.existsByEmailAndIdNot(
                "amit@gmail.com", 1L))
                .thenReturn(false);

        when(customerRepository.save(any(Customer.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        CustomerResponseDTO response =
                customerService.updateCustomer(1L, dto);

        assertEquals("Amit", response.getFirstName());
        assertEquals("amit@gmail.com", response.getEmail());

        // Customer number must not change during update
        assertEquals("CUST1001", response.getCustomerNumber());

        verify(customerRepository).save(existingCustomer);
    }

    @Test
    void updateCustomer_ShouldThrowException_WhenEmailAlreadyUsed() {

        CustomerRequestDTO dto = createCustomerDTO();

        when(customerRepository.findByIdAndStatus(
                1L, CustomerStatus.ACTIVE))
                .thenReturn(Optional.of(createCustomer()));

        when(customerRepository.existsByEmailAndIdNot(
                dto.getEmail(), 1L))
                .thenReturn(true);

        assertThrows(
                DuplicateResourceException.class,
                () -> customerService.updateCustomer(1L, dto)
        );

        verify(customerRepository, never()).save(any(Customer.class));
    }

    @Test
    void updateCustomer_ShouldThrowException_WhenCustomerDoesNotExist() {

        when(customerRepository.findByIdAndStatus(
                99L, CustomerStatus.ACTIVE))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> customerService.updateCustomer(99L, createCustomerDTO())
        );
    }

    @Test
    void deactivateCustomer_ShouldChangeStatusToInactive() {

        Customer customer = createCustomer();

        when(customerRepository.findByIdAndStatus(
                1L, CustomerStatus.ACTIVE))
                .thenReturn(Optional.of(customer));

        when(customerRepository.save(any(Customer.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        String response = customerService.deleteCustomer(1L);

        assertEquals("Customer deactivated successfully!", response);
        assertEquals(CustomerStatus.INACTIVE, customer.getStatus());

        verify(customerRepository).save(customer);
    }

    @Test
    void deactivateCustomer_ShouldThrowException_WhenCustomerDoesNotExist() {

        when(customerRepository.findByIdAndStatus(
                99L, CustomerStatus.ACTIVE))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> customerService.deleteCustomer(99L)
        );
    }

    @Test
    void deactivateCustomer_ShouldThrowException_WhenAlreadyInactive() {

        when(customerRepository.findByIdAndStatus(
                1L, CustomerStatus.ACTIVE))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> customerService.deleteCustomer(1L)
        );
    }

    @Test
    void hardDeleteCustomer_ShouldDeleteCustomer_WhenIdExists() {

        Customer customer = createCustomer();

        when(customerRepository.findById(1L))
                .thenReturn(Optional.of(customer));

        String response = customerService.hardDeleteCustomer(1L);

        assertEquals(
                "Customer permanently deleted successfully!",
                response
        );

        verify(customerRepository).delete(customer);
    }

    @Test
    void hardDeleteCustomer_ShouldThrowException_WhenCustomerDoesNotExist() {

        when(customerRepository.findById(99L))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> customerService.hardDeleteCustomer(99L)
        );

        verify(customerRepository, never()).delete(any(Customer.class));
    }
}