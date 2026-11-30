package com.example.BankManagementSystem.service;

import com.example.BankManagementSystem.dto.*;
import com.example.BankManagementSystem.entity.Account;
import com.example.BankManagementSystem.entity.Transaction;
import com.example.BankManagementSystem.enums.AccountStatus;
import com.example.BankManagementSystem.enums.TransactionStatus;
import com.example.BankManagementSystem.enums.TransactionType;
import com.example.BankManagementSystem.exception.BusinessRuleException;
import com.example.BankManagementSystem.exception.ResourceNotFoundException;
import com.example.BankManagementSystem.repository.AccountRepository;
import com.example.BankManagementSystem.repository.TransactionRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TransactionServiceTest {

    @Mock
    private TransactionRepository transactionRepository;

    @Mock
    private AccountRepository accountRepository;

    @InjectMocks
    private TransactionService transactionService;

    private Account account;
    private Account receiver;

    @BeforeEach
    void setUp() {
        account = createAccount("ACC000000001", "15000.00");
        receiver = createAccount("ACC000000002", "10000.00");
    }

    private Account createAccount(String accountNumber, String balance) {
        Account value = new Account();
        value.setAccountNumber(accountNumber);
        value.setBalance(new BigDecimal(balance));
        value.setStatus(AccountStatus.ACTIVE);
        return value;
    }

    private DepositRequestDTO depositDTO(String accountNumber, String amount) {
        DepositRequestDTO dto = new DepositRequestDTO();
        dto.setAccountNumber(accountNumber);
        dto.setAmount(new BigDecimal(amount));
        dto.setDescription("Test deposit");
        return dto;
    }

    private WithdrawalRequestDTO withdrawalDTO(String accountNumber, String amount) {
        WithdrawalRequestDTO dto = new WithdrawalRequestDTO();
        dto.setAccountNumber(accountNumber);
        dto.setAmount(new BigDecimal(amount));
        dto.setDescription("Test withdrawal");
        return dto;
    }

    private TransferRequestDTO transferDTO(String sender, String receiver, String amount) {
        TransferRequestDTO dto = new TransferRequestDTO();
        dto.setSenderAccountNumber(sender);
        dto.setReceiverAccountNumber(receiver);
        dto.setAmount(new BigDecimal(amount));
        dto.setDescription("Test transfer");
        return dto;
    }

    // Deposit

    @Test
    void depositMoney_ShouldIncreaseBalanceAndSaveTransaction() {
        when(accountRepository.findByAccountNumber("ACC000000001"))
                .thenReturn(Optional.of(account));
        when(transactionRepository.save(any(Transaction.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        TransactionResponseDTO response =
                transactionService.depositMoney(depositDTO("ACC000000001", "5000.00"));

        assertNotNull(response);
        assertEquals("ACC000000001", response.getAccountNumber());
        assertEquals(TransactionType.DEPOSIT, response.getTransactionType());
        assertEquals(TransactionStatus.SUCCESS, response.getStatus());
        assertEquals(new BigDecimal("20000.00"), account.getBalance());
        assertTrue(response.getTransactionReference().startsWith("TXN"));

        verify(transactionRepository).save(any(Transaction.class));
    }

    @Test
    void depositMoney_ShouldThrowException_WhenAccountDoesNotExist() {
        when(accountRepository.findByAccountNumber("ACC000000009"))
                .thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                () -> transactionService.depositMoney(
                        depositDTO("ACC000000009", "500.00")));

        verify(transactionRepository, never()).save(any(Transaction.class));
    }

    @Test
    void depositMoney_ShouldThrowException_WhenAccountIsInactive() {
        account.setStatus(AccountStatus.INACTIVE);
        when(accountRepository.findByAccountNumber("ACC000000001"))
                .thenReturn(Optional.of(account));

        assertThrows(BusinessRuleException.class,
                () -> transactionService.depositMoney(
                        depositDTO("ACC000000001", "500.00")));

        verify(transactionRepository, never()).save(any(Transaction.class));
    }

    // Withdrawal

    @Test
    void withdrawalMoney_ShouldDecreaseBalanceAndSaveTransaction() {
        when(accountRepository.findByAccountNumber("ACC000000001"))
                .thenReturn(Optional.of(account));
        when(transactionRepository.save(any(Transaction.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        TransactionResponseDTO response =
                transactionService.withdrawalMoney(
                        withdrawalDTO("ACC000000001", "2000.00"));

        assertNotNull(response);
        assertEquals(TransactionType.WITHDRAWAL, response.getTransactionType());
        assertEquals(TransactionStatus.SUCCESS, response.getStatus());
        assertEquals(new BigDecimal("13000.00"), account.getBalance());

        verify(transactionRepository).save(any(Transaction.class));
    }

    @Test
    void withdrawalMoney_ShouldThrowException_WhenBalanceIsInsufficient() {
        when(accountRepository.findByAccountNumber("ACC000000001"))
                .thenReturn(Optional.of(account));

        assertThrows(BusinessRuleException.class,
                () -> transactionService.withdrawalMoney(
                        withdrawalDTO("ACC000000001", "20000.00")));

        assertEquals(new BigDecimal("15000.00"), account.getBalance());
        verify(transactionRepository, never()).save(any(Transaction.class));
    }

    @Test
    void withdrawalMoney_ShouldThrowException_WhenAccountDoesNotExist() {
        when(accountRepository.findByAccountNumber("ACC000000009"))
                .thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                () -> transactionService.withdrawalMoney(
                        withdrawalDTO("ACC000000009", "100.00")));

        verify(transactionRepository, never()).save(any(Transaction.class));
    }

    // Transfer

    @Test
    void transferMoney_ShouldUpdateBothBalancesAndSaveTransaction() {
        when(accountRepository.findByAccountNumber("ACC000000001"))
                .thenReturn(Optional.of(account));
        when(accountRepository.findByAccountNumber("ACC000000002"))
                .thenReturn(Optional.of(receiver));
        when(transactionRepository.save(any(Transaction.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        TransactionResponseDTO response =
                transactionService.transferMoney(
                        transferDTO("ACC000000001", "ACC000000002", "1500.00"));

        assertNotNull(response);
        assertEquals(TransactionType.TRANSFER, response.getTransactionType());
        assertEquals(TransactionStatus.SUCCESS, response.getStatus());
        assertEquals("ACC000000001", response.getAccountNumber());
        assertEquals("ACC000000002", response.getRelatedAccountNumber());
        assertEquals(new BigDecimal("13500.00"), account.getBalance());
        assertEquals(new BigDecimal("11500.00"), receiver.getBalance());

        verify(transactionRepository).save(any(Transaction.class));
    }

    @Test
    void transferMoney_ShouldThrowException_WhenSenderAndReceiverAreSame() {
        assertThrows(BusinessRuleException.class,
                () -> transactionService.transferMoney(
                        transferDTO("ACC000000001", "ACC000000001", "500.00")));

        verifyNoInteractions(accountRepository, transactionRepository);
    }

    @Test
    void transferMoney_ShouldThrowException_WhenSenderHasInsufficientBalance() {
        when(accountRepository.findByAccountNumber("ACC000000001"))
                .thenReturn(Optional.of(account));
        when(accountRepository.findByAccountNumber("ACC000000002"))
                .thenReturn(Optional.of(receiver));

        assertThrows(BusinessRuleException.class,
                () -> transactionService.transferMoney(
                        transferDTO("ACC000000001", "ACC000000002", "20000.00")));

        assertEquals(new BigDecimal("15000.00"), account.getBalance());
        assertEquals(new BigDecimal("10000.00"), receiver.getBalance());
        verify(transactionRepository, never()).save(any(Transaction.class));
    }

    @Test
    void transferMoney_ShouldThrowException_WhenReceiverDoesNotExist() {
        when(accountRepository.findByAccountNumber("ACC000000001"))
                .thenReturn(Optional.of(account));
        when(accountRepository.findByAccountNumber("ACC000000009"))
                .thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                () -> transactionService.transferMoney(
                        transferDTO("ACC000000001", "ACC000000009", "500.00")));

        assertEquals(new BigDecimal("15000.00"), account.getBalance());
        verify(transactionRepository, never()).save(any(Transaction.class));
    }

    // Retrieval

    @Test
    void getTransactionByReference_ShouldReturnTransaction_WhenFound() {
        Transaction transaction = createTransaction(account, null, TransactionType.DEPOSIT);
        transaction.setTransactionReference("TXN123456789ABC");
        when(transactionRepository.findByTransactionReference("TXN123456789ABC"))
                .thenReturn(Optional.of(transaction));

        TransactionResponseDTO response =
                transactionService.getTransactionByReference("TXN123456789ABC");

        assertEquals("TXN123456789ABC", response.getTransactionReference());
        assertEquals(TransactionType.DEPOSIT, response.getTransactionType());
    }

    @Test
    void getTransactionByReference_ShouldThrowException_WhenNotFound() {
        when(transactionRepository.findByTransactionReference("UNKNOWN"))
                .thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                () -> transactionService.getTransactionByReference("UNKNOWN"));
    }

    @Test
    void getAccountTransactions_ShouldReturnHistoryForAccount() {
        Transaction deposit = createTransaction(account, null, TransactionType.DEPOSIT);
        Transaction incomingTransfer =
                createTransaction(receiver, account, TransactionType.TRANSFER);

        when(accountRepository.findByAccountNumber("ACC000000001"))
                .thenReturn(Optional.of(account));
        when(transactionRepository.findAllTransactionsByAccountNumber("ACC000000001"))
                .thenReturn(List.of(deposit, incomingTransfer));

        List<TransactionResponseDTO> response =
                transactionService.getAccountTransactions("ACC000000001");

        assertEquals(2, response.size());
        assertEquals("CREDIT", response.get(0).getTransactionDirection());
        assertEquals("CREDIT", response.get(1).getTransactionDirection());
    }

    @Test
    void getTransactionsByType_ShouldReturnMatchingTransactions() {
        Transaction deposit = createTransaction(account, null, TransactionType.DEPOSIT);
        when(accountRepository.findByAccountNumber("ACC000000001"))
                .thenReturn(Optional.of(account));
        when(transactionRepository.findTransactionsByAccountNumberAndType(
                "ACC000000001", TransactionType.DEPOSIT))
                .thenReturn(List.of(deposit));

        List<TransactionResponseDTO> response =
                transactionService.getTransactionsByType(
                        "ACC000000001", TransactionType.DEPOSIT);

        assertEquals(1, response.size());
        assertEquals(TransactionType.DEPOSIT, response.get(0).getTransactionType());
    }

    @Test
    void getTransactionsByStatus_ShouldReturnMatchingTransactions() {
        Transaction transaction = createTransaction(account, null, TransactionType.DEPOSIT);
        when(accountRepository.findByAccountNumber("ACC000000001"))
                .thenReturn(Optional.of(account));
        when(transactionRepository.findTransactionsByAccountNumberAndStatus(
                "ACC000000001", TransactionStatus.SUCCESS))
                .thenReturn(List.of(transaction));

        List<TransactionResponseDTO> response =
                transactionService.getTransactionsByStatus(
                        "ACC000000001", TransactionStatus.SUCCESS);

        assertEquals(1, response.size());
        assertEquals(TransactionStatus.SUCCESS, response.get(0).getStatus());
    }

    private Transaction createTransaction(
            Account primary, Account related, TransactionType type) {
        Transaction transaction = new Transaction();
        transaction.setTransactionReference("TXN123456789ABC");
        transaction.setAccount(primary);
        transaction.setRelatedAccount(related);
        transaction.setTransactionType(type);
        transaction.setAmount(new BigDecimal("500.00"));
        transaction.setDescription("Test transaction");
        transaction.setStatus(TransactionStatus.SUCCESS);
        return transaction;
    }
}
