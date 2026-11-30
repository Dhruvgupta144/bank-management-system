
package com.example.BankManagementSystem.controller;

import com.example.BankManagementSystem.dto.CustomerRequestDTO;
import com.example.BankManagementSystem.dto.CustomerResponseDTO;
import com.example.BankManagementSystem.entity.Customer;
import com.example.BankManagementSystem.service.CustomerService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/customers")
public class CustomerController {

    private final CustomerService customerService;

    public CustomerController(CustomerService customerService) {
        this.customerService = customerService;
    }

    @PostMapping
    public ResponseEntity<CustomerResponseDTO> registerCustomer(
            @Valid @RequestBody CustomerRequestDTO dto) {

        CustomerResponseDTO savedCustomer =
                customerService.registerCustomer(dto);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(savedCustomer);
    }

    @GetMapping
    public ResponseEntity<List<CustomerResponseDTO>> getAllCustomers() {

        List<CustomerResponseDTO> customers = customerService.getAllCustomers();

        return ResponseEntity.ok(customers);
    }

    @GetMapping("/{id}")
    public ResponseEntity<CustomerResponseDTO> getCustomer(@PathVariable Long id) {

        CustomerResponseDTO customer = customerService.getCustomer(id);

        return ResponseEntity.ok(customer);
    }

    @PutMapping("/{id}")
    public ResponseEntity<CustomerResponseDTO> updateCustomer(@PathVariable long id,@Valid @RequestBody CustomerRequestDTO dto ){
        CustomerResponseDTO customer=customerService.updateCustomer(id,dto);
        return ResponseEntity.ok(customer);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteCustomer(@PathVariable long id){
        String responseMsg=customerService.deleteCustomer(id);
        return ResponseEntity.ok(responseMsg);
    }

    @DeleteMapping("/hardDelete/{id}")
    public ResponseEntity<String> hardDeleteCustomer(@PathVariable long id){
        String responseMsg=customerService.hardDeleteCustomer(id);
        return ResponseEntity.ok(responseMsg);
    }
}
