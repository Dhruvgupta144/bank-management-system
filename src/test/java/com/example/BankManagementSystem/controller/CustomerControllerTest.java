package com.example.BankManagementSystem.controller;

import com.example.BankManagementSystem.dto.CustomerRequestDTO;
import com.example.BankManagementSystem.dto.CustomerResponseDTO;
import com.example.BankManagementSystem.entity.Customer;
import com.example.BankManagementSystem.exception.DuplicateResourceException;
import com.example.BankManagementSystem.exception.ResourceNotFoundException;
import com.example.BankManagementSystem.service.CustomerService;

import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(CustomerController.class)
class CustomerControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private CustomerService customerService;


    // Helper method: Create sample response
    private CustomerResponseDTO createResponse() {

        CustomerResponseDTO response = new CustomerResponseDTO();

        response.setCustomerNumber("CUST1001");
        response.setFirstName("Rahul");
        response.setLastName("Sharma");
        response.setEmail("rahul@gmail.com");
        response.setPhone("9876543210");
        response.setDateOfBirth(LocalDate.of(2000, 5, 15));
        response.setAddress("Bhopal");

        return response;
    }


    // Helper method: Valid customer JSON
    private String validCustomerJson() {

        return """
                {
                    "firstName": "Rahul",
                    "lastName": "Sharma",
                    "email": "rahul@gmail.com",
                    "phone": "9876543210",
                    "dateOfBirth": "2000-05-15",
                    "address": "Bhopal"
                }
                """;
    }


    // 1. Test application context
    @Test
    void contextLoads() {

        assert mockMvc != null;
    }


    // 2. Register customer successfully
    @Test
    void registerCustomer_ShouldReturn201_WhenRequestIsValid()
            throws Exception {

        CustomerResponseDTO response = createResponse();

        when(customerService.registerCustomer(any(CustomerRequestDTO.class)))
                .thenReturn(response);

        mockMvc.perform(post("/api/customers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(validCustomerJson()))

                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.customerNumber").value("CUST1001"))
                .andExpect(jsonPath("$.firstName").value("Rahul"))
                .andExpect(jsonPath("$.email").value("rahul@gmail.com"));

        verify(customerService).registerCustomer(any(CustomerRequestDTO.class));
    }


    // 3. Register customer with invalid data
    @Test
    void registerCustomer_ShouldReturn400_WhenRequestIsInvalid()
            throws Exception {

        String invalidJson = """
                {
                    "firstName": "",
                    "lastName": "Sharma",
                    "email": "invalid-email",
                    "phone": "123",
                    "dateOfBirth": "2000-05-15",
                    "address": "Bhopal"
                }
                """;

        mockMvc.perform(post("/api/customers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidJson))

                .andExpect(status().isBadRequest());

        verifyNoInteractions(customerService);
    }


    // 4. Get all customers successfully
    @Test
    void getAllCustomers_ShouldReturnCustomers()
            throws Exception {

        when(customerService.getAllCustomers())
                .thenReturn(List.of(createResponse()));

        mockMvc.perform(get("/api/customers"))

                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].firstName").value("Rahul"))
                .andExpect(jsonPath("$[0].email").value("rahul@gmail.com"));
    }


    // 5. Get all customers when list is empty
    @Test
    void getAllCustomers_ShouldReturnEmptyList()
            throws Exception {

        when(customerService.getAllCustomers())
                .thenReturn(List.of());

        mockMvc.perform(get("/api/customers"))

                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isEmpty());
    }


    // 6. Get customer by ID successfully
    @Test
    void getCustomer_ShouldReturnCustomer_WhenIdExists()
            throws Exception {

        when(customerService.getCustomer(1L))
                .thenReturn(createResponse());

        mockMvc.perform(get("/api/customers/1"))

                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.customerNumber").value("CUST1001"))
                .andExpect(jsonPath("$.firstName").value("Rahul"));
    }


    // 7. Get customer with invalid ID
    @Test
    void getCustomer_ShouldReturn404_WhenIdDoesNotExist()
            throws Exception {

        when(customerService.getCustomer(99L))
                .thenThrow(new ResourceNotFoundException("Customer not found"));

        mockMvc.perform(get("/api/customers/99"))

                .andExpect(status().isNotFound());
    }


    // 8. Update customer successfully
    @Test
    void updateCustomer_ShouldReturn200_WhenRequestIsValid()
            throws Exception {

        CustomerResponseDTO response = createResponse();
        response.setFirstName("Amit");
        response.setEmail("amit@gmail.com");

        when(customerService.updateCustomer(
                eq(1L), any(CustomerRequestDTO.class)))
                .thenReturn(response);

        mockMvc.perform(put("/api/customers/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(validCustomerJson()))

                .andExpect(status().isOk())
                .andExpect(jsonPath("$.firstName").value("Amit"))
                .andExpect(jsonPath("$.email").value("amit@gmail.com"))
                .andExpect(jsonPath("$.customerNumber").value("CUST1001"));
    }


    // 9. Update customer with duplicate email
    @Test
    void updateCustomer_ShouldReturn409_WhenEmailAlreadyExists()
            throws Exception {

        when(customerService.updateCustomer(
                eq(1L), any(CustomerRequestDTO.class)))
                .thenThrow(new DuplicateResourceException("Email already registered!"));

        mockMvc.perform(put("/api/customers/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(validCustomerJson()))

                .andExpect(status().isConflict());
    }


    // 10. Update nonexistent customer
    @Test
    void updateCustomer_ShouldReturn404_WhenCustomerDoesNotExist()
            throws Exception {

        when(customerService.updateCustomer(
                eq(99L), any(CustomerRequestDTO.class)))
                .thenThrow(new ResourceNotFoundException("Customer not found"));

        mockMvc.perform(put("/api/customers/99")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(validCustomerJson()))

                .andExpect(status().isNotFound());
    }


    // 11. Update customer with invalid data
    @Test
    void updateCustomer_ShouldReturn400_WhenRequestIsInvalid()
            throws Exception {

        String invalidJson = """
                {
                    "firstName": "",
                    "lastName": "Sharma",
                    "email": "wrong-email",
                    "phone": "123",
                    "dateOfBirth": "2000-05-15",
                    "address": "Bhopal"
                }
                """;

        mockMvc.perform(put("/api/customers/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidJson))

                .andExpect(status().isBadRequest());

        verifyNoInteractions(customerService);
    }


    // 12. Deactivate customer successfully
    @Test
    void deleteCustomer_ShouldReturn200_WhenSuccessful()
            throws Exception {

        when(customerService.deleteCustomer(1L))
                .thenReturn("Customer deactivated successfully!");

        mockMvc.perform(delete("/api/customers/1"))

                .andExpect(status().isOk())
                .andExpect(content().string(
                        "Customer deactivated successfully!"));
    }


    // 13. Deactivate nonexistent or already inactive customer
    @Test
    void deactivateCustomer_ShouldReturn404_WhenCustomerIsNotActive()
            throws Exception {

        when(customerService.deleteCustomer(99L))
                .thenThrow(new ResourceNotFoundException("Active customer not found"));

        mockMvc.perform(delete("/api/customers/deactivate/99"))

                .andExpect(status().isNotFound());
    }


    // 14. Hard delete customer successfully
    @Test
    void hardDeleteCustomer_ShouldReturn200_WhenSuccessful()
            throws Exception {

        when(customerService.hardDeleteCustomer(1L))
                .thenReturn("Customer permanently deleted successfully!");

        mockMvc.perform(delete("/api/customers/hardDelete/1"))

                .andExpect(status().isOk())
                .andExpect(content().string(
                        "Customer permanently deleted successfully!"));
    }


    // 15. Hard delete nonexistent customer
    @Test
    void hardDeleteCustomer_ShouldReturn404_WhenCustomerDoesNotExist()
            throws Exception {

        when(customerService.hardDeleteCustomer(99L))
                .thenThrow(new ResourceNotFoundException("Customer not found"));

        mockMvc.perform(delete("/api/customers/hardDelete/99"))

                .andExpect(status().isNotFound());
    }

}