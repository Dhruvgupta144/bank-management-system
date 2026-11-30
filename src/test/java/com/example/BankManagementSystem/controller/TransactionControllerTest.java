package com.example.BankManagementSystem.controller;

import com.example.BankManagementSystem.dto.TransactionResponseDTO;
import com.example.BankManagementSystem.enums.TransactionStatus;
import com.example.BankManagementSystem.enums.TransactionType;
import com.example.BankManagementSystem.exception.BusinessRuleException;
import com.example.BankManagementSystem.exception.ResourceNotFoundException;
import com.example.BankManagementSystem.service.TransactionService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(TransactionController.class)
class TransactionControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private TransactionService transactionService;

    private TransactionResponseDTO createResponse(TransactionType type) {
        TransactionResponseDTO dto = new TransactionResponseDTO();
        dto.setTransactionReference("TXN123456789ABC");
        dto.setAccountNumber("ACC000000001");
        dto.setRelatedAccountNumber(
                type == TransactionType.TRANSFER ? "ACC000000002" : null);
        dto.setTransactionType(type);
        dto.setAmount(new BigDecimal("500.00"));
        dto.setDescription("Test transaction");
        dto.setStatus(TransactionStatus.SUCCESS);
        return dto;
    }

    @Test
    void deposit_ShouldReturn201_WhenRequestIsValid() throws Exception {
        when(transactionService.depositMoney(any()))
                .thenReturn(createResponse(TransactionType.DEPOSIT));

        mockMvc.perform(post("/api/transactions/deposit")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "accountNumber": "ACC000000001",
                                  "amount": 500,
                                  "description": "Test deposit"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.transactionType").value("DEPOSIT"))
                .andExpect(jsonPath("$.status").value("SUCCESS"));

        verify(transactionService).depositMoney(any());
    }

    @Test
    void deposit_ShouldReturn400_WhenAmountIsZero() throws Exception {
        mockMvc.perform(post("/api/transactions/deposit")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "accountNumber": "ACC000000001",
                                  "amount": 0,
                                  "description": "Invalid deposit"
                                }
                                """))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(transactionService);
    }

    @Test
    void withdrawal_ShouldReturn201_WhenRequestIsValid() throws Exception {
        when(transactionService.withdrawalMoney(any()))
                .thenReturn(createResponse(TransactionType.WITHDRAWAL));

        mockMvc.perform(post("/api/transactions/withdrawal")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "accountNumber": "ACC000000001",
                                  "amount": 200,
                                  "description": "Test withdrawal"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.transactionType").value("WITHDRAWAL"));

        verify(transactionService).withdrawalMoney(any());
    }

    @Test
    void withdrawal_ShouldReturn400_WhenAccountNumberIsInvalid() throws Exception {
        mockMvc.perform(post("/api/transactions/withdrawal")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "accountNumber": "INVALID",
                                  "amount": 200,
                                  "description": "Invalid withdrawal"
                                }
                                """))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(transactionService);
    }

    @Test
    void transfer_ShouldReturn201_WhenRequestIsValid() throws Exception {
        when(transactionService.transferMoney(any()))
                .thenReturn(createResponse(TransactionType.TRANSFER));

        mockMvc.perform(post("/api/transactions/transfer")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "senderAccountNumber": "ACC000000001",
                                  "receiverAccountNumber": "ACC000000002",
                                  "amount": 500,
                                  "description": "Test transfer"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.transactionType").value("TRANSFER"))
                .andExpect(jsonPath("$.relatedAccountNumber").value("ACC000000002"));

        verify(transactionService).transferMoney(any());
    }

    @Test
    void transfer_ShouldReturn400_WhenReceiverAccountIsMissing() throws Exception {
        mockMvc.perform(post("/api/transactions/transfer")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "senderAccountNumber": "ACC000000001",
                                  "receiverAccountNumber": "",
                                  "amount": 500
                                }
                                """))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(transactionService);
    }

    @Test
    void getTransactionByReference_ShouldReturn200_WhenFound() throws Exception {
        when(transactionService.getTransactionByReference("TXN123456789ABC"))
                .thenReturn(createResponse(TransactionType.DEPOSIT));

        mockMvc.perform(get("/api/transactions/TXN123456789ABC"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.transactionReference")
                        .value("TXN123456789ABC"));
    }

    @Test
    void getTransactionByReference_ShouldReturn404_WhenNotFound() throws Exception {
        when(transactionService.getTransactionByReference("UNKNOWN"))
                .thenThrow(new ResourceNotFoundException("Transaction not found"));

        mockMvc.perform(get("/api/transactions/UNKNOWN"))
                .andExpect(status().isNotFound());
    }

    @Test
    void getAccountTransactions_ShouldReturn200WithList() throws Exception {
        when(transactionService.getAccountTransactions("ACC000000001"))
                .thenReturn(List.of(createResponse(TransactionType.DEPOSIT)));

        mockMvc.perform(get("/api/transactions/account/ACC000000001"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].transactionType").value("DEPOSIT"));
    }

    @Test
    void getTransactionsByType_ShouldReturn200() throws Exception {
        when(transactionService.getTransactionsByType(
                "ACC000000001", TransactionType.DEPOSIT))
                .thenReturn(List.of(createResponse(TransactionType.DEPOSIT)));

        mockMvc.perform(get(
                        "/api/transactions/account/ACC000000001/type/DEPOSIT"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].transactionType").value("DEPOSIT"));

        verify(transactionService).getTransactionsByType(
                "ACC000000001", TransactionType.DEPOSIT);
    }

    @Test
    void getTransactionsByType_ShouldReturn400_WhenTypeIsInvalid() throws Exception {
        mockMvc.perform(get(
                        "/api/transactions/account/ACC000000001/type/UNKNOWN"))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(transactionService);
    }

    @Test
    void getTransactionsByStatus_ShouldReturn200() throws Exception {
        when(transactionService.getTransactionsByStatus(
                "ACC000000001", TransactionStatus.SUCCESS))
                .thenReturn(List.of(createResponse(TransactionType.DEPOSIT)));

        mockMvc.perform(get(
                        "/api/transactions/account/ACC000000001/status/SUCCESS"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].status").value("SUCCESS"));

        verify(transactionService).getTransactionsByStatus(
                "ACC000000001", TransactionStatus.SUCCESS);
    }

    @Test
    void getTransactionsByStatus_ShouldReturn400_WhenStatusIsInvalid() throws Exception {
        mockMvc.perform(get(
                        "/api/transactions/account/ACC000000001/status/UNKNOWN"))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(transactionService);
    }
}
