# Transaction Management Module

## 1. Module Overview

The Transaction Management module is responsible for handling financial transactions within the Bank Management System.

It allows customers to deposit money, withdraw money, and transfer funds between bank accounts. It also maintains transaction records and provides APIs to retrieve transaction details and account transaction history.

The module ensures that financial operations follow defined banking business rules, including account status validation and sufficient balance verification.

Every transaction is assigned a unique transaction reference, which helps identify and track individual financial operations.

The module supports three types of transactions:

- DEPOSIT
- WITHDRAWAL
- TRANSFER

Each transaction is associated with a primary bank account. For fund transfers, the transaction also maintains a relationship with the related receiver account.

The module is developed using Java, Spring Boot, Spring Data JPA, Hibernate, and MySQL.

---

## 2. Objectives

The main objectives of this module are:

- Implement deposit functionality.
- Implement withdrawal functionality.
- Implement fund transfers between bank accounts.
- Maintain accurate account balances after financial operations.
- Generate unique transaction reference numbers.
- Maintain transaction records in the database.
- Retrieve individual transactions using transaction references.
- Retrieve complete transaction history for an account.
- Retrieve transactions based on transaction type.
- Retrieve transactions based on transaction status.
- Maintain relationships between transactions and bank accounts.
- Identify credit and debit transactions in account history.
- Validate account status before performing financial operations.
- Prevent withdrawals and transfers when sufficient balance is unavailable.
- Enforce transaction-related business rules.
- Maintain transaction timestamps and historical records.

---

## 3. Scope of the Module

### Included Features

The initial version of the Transaction Management module includes:

1. Deposit money into a bank account.
2. Withdraw money from a bank account.
3. Transfer money between two bank accounts.
4. Generate unique transaction references.
5. Retrieve a transaction using its reference number.
6. Retrieve all transactions associated with an account.
7. Retrieve transactions by transaction type.
8. Retrieve transactions by transaction status.
9. Identify transaction direction as CREDIT or DEBIT in account transaction history.
10. Validate account status before processing transactions.
11. Validate sufficient account balance before withdrawal and transfer operations.
12. Maintain transaction records with timestamps.

### Excluded Features

The following features are outside the current implementation scope:

- UPI payment integration.
- ATM transaction integration.
- External bank transfers.
- Payment gateway integration.
- Loan and EMI transactions.
- Interest calculation.
- Credit and debit card transactions.
- International money transfers.
- Scheduled and recurring payments.
- Real-time SMS and email transaction notifications.
- Automated bank reconciliation.
- Refund and reversal management.

These features may be considered for future versions.

---

## 4. Transaction Types

The system supports three transaction types.

| Transaction Type | Description |
|---|---|
| DEPOSIT | Adds money to a bank account. |
| WITHDRAWAL | Deducts money from a bank account. |
| TRANSFER | Moves money from one bank account to another. |

### 4.1 Deposit

A deposit operation increases the balance of an existing bank account.

Example:

```text
Initial Balance: 10,000.00
Deposit Amount:   5,000.00
--------------------------
Final Balance:   15,000.00
```

The system creates a transaction record containing the account number, transaction reference, amount, description, transaction type, status, and timestamp.

### 4.2 Withdrawal

A withdrawal operation deducts money from an existing bank account.

Example:

```text
Initial Balance: 10,000.00
Withdrawal:       2,000.00
--------------------------
Final Balance:    8,000.00
```

Before processing a withdrawal, the system checks:

- Whether the account exists.
- Whether the account is ACTIVE.
- Whether sufficient balance is available.

If the available balance is insufficient, the operation is rejected.

### 4.3 Transfer

A transfer operation moves money between two different bank accounts.

Example:

```text
Sender Account Balance:   10,000.00
Receiver Account Balance:  5,000.00
Transfer Amount:           2,000.00

After Transfer:

Sender Account Balance:    8,000.00
Receiver Account Balance:  7,000.00
```

The system validates both accounts before performing the transfer.

The sender account is stored as the primary account, while the receiver account is stored as the related account in the transaction record.

---

## 5. Transaction Status Management

The system supports three transaction statuses:

| Status | Description |
|---|---|
| PENDING | Transaction is awaiting completion. |
| SUCCESS | Transaction has been completed successfully. |
| FAILED | Transaction has failed. |

### Status Assignment

In the current implementation:

- Successful deposits receive SUCCESS status.
- Successful withdrawals receive SUCCESS status.
- Successful transfers receive SUCCESS status.

PENDING and FAILED are defined in the transaction status enum for transaction status representation and future processing requirements.

The current synchronous transaction operations do not implement a separate pending or failed transaction processing workflow.

---

## 6. Database Design

### 6.1 Transactions Table

The `transactions` table stores financial transaction records.

| Column | Data Type | Constraints | Description |
|---|---|---|---|
| id | BIGINT | Primary Key, Auto Increment | Internal transaction identifier |
| transaction_reference | VARCHAR(30) | NOT NULL, UNIQUE | Unique transaction reference |
| account_id | BIGINT | NOT NULL, Foreign Key | Primary account associated with the transaction |
| related_account_id | BIGINT | NULL, Foreign Key | Related account, used for transfers |
| transaction_type | VARCHAR(20) | NOT NULL | DEPOSIT, WITHDRAWAL, or TRANSFER |
| amount | DECIMAL(15,2) | NOT NULL | Transaction amount |
| description | VARCHAR(255) | NULL | Transaction description |
| status | VARCHAR(20) | NOT NULL | Transaction status |
| created_at | TIMESTAMP | NOT NULL | Transaction creation timestamp |
| updated_at | TIMESTAMP | NOT NULL | Last transaction record update timestamp |

### 6.2 Database Relationships

The relationship between accounts and transactions is:

```text
                  ACCOUNTS
                     |
          ┌──────────┴──────────┐
          |                     |
          | 1                   | 1
          |                     |
          | Many                | Many
          ▼                     ▼
     TRANSACTIONS          TRANSACTIONS
      (account_id)      (related_account_id)
```

The transaction entity maintains two relationships with the Account entity:

**Primary Account Relationship**

- Uses `account_id`.
- Represents the primary account involved in the transaction.
- For deposits and withdrawals, it represents the account receiving or providing money.
- For transfers, it represents the sender account.

**Related Account Relationship**

- Uses `related_account_id`.
- Represents the second account involved in a transaction.
- Used only for fund transfers.
- Remains NULL for deposits and withdrawals.

Both relationships use `@ManyToOne` with lazy fetching.

### 6.3 Transaction Reference Generation

Every transaction receives a unique transaction reference.

The reference follows this format:

```text
TXN + 12 Uppercase Alphanumeric Characters
```

Examples:

```text
TXN8A4F21C9D730
TXN1B7E92A4F615
TXN5C8D31A7B920
```

The reference is generated using Java UUID.

The generated reference is stored in the `transaction_reference` column, which has a unique database constraint.

The transaction reference is used to retrieve individual transactions.

### 6.4 Database Constraints

The transactions table maintains the following constraints:

- Unique transaction references.
- Required primary account relationship.
- Optional related account relationship.
- Required transaction type.
- Required transaction amount.
- Required transaction status.
- Appropriate decimal precision for financial amounts.
- Valid account foreign key relationships.

---

## 7. Major Business Rules

The Transaction Management module follows these business rules:

### General Rules

1. Every transaction must be associated with an existing bank account.
2. Every transaction must have a unique transaction reference.
3. Transaction amounts must be greater than zero.
4. Transaction amounts must use BigDecimal for financial calculations.
5. Only ACTIVE accounts can perform financial transactions.
6. Transaction records must be maintained in the database.
7. Transaction records must contain creation and update timestamps.
8. Transaction type and status must use their respective enums.

### Deposit Rules

9. Deposits are allowed only for existing ACTIVE accounts.
10. A deposit increases the account balance by the deposited amount.
11. Every successful deposit creates a transaction record.
12. A deposit transaction must have DEPOSIT type.
13. A successful deposit receives SUCCESS status.
14. Deposits are not allowed for INACTIVE or CLOSED accounts.

### Withdrawal Rules

15. Withdrawals are allowed only for existing ACTIVE accounts.
16. The withdrawal amount must not exceed the available account balance.
17. A withdrawal decreases the account balance by the withdrawal amount.
18. Every successful withdrawal creates a transaction record.
19. A withdrawal transaction must have WITHDRAWAL type.
20. A successful withdrawal receives SUCCESS status.
21. Withdrawals are not allowed for INACTIVE or CLOSED accounts.

### Transfer Rules

22. The sender and receiver accounts must be different.
23. Both accounts must exist.
24. Both accounts must have ACTIVE status.
25. The sender must have sufficient balance.
26. The transfer amount is deducted from the sender account.
27. The same amount is credited to the receiver account.
28. A transfer must maintain the sender and receiver account relationships.
29. Every successful transfer creates a transaction record.
30. A transfer transaction must have TRANSFER type.
31. A successful transfer receives SUCCESS status.

### Transaction History Rules

32. An account's transaction history must include transactions where it acts as the primary account.
33. An account's transaction history must also include transfers where it acts as the related account.
34. Transactions must be retrieved in descending order of creation time.
35. Transaction history must identify whether a transaction represents a credit or debit for the requested account.

---

## 8. Transaction Direction Management

The system supports transaction direction to help identify how a transaction affects an individual account.

Two transaction directions are supported:

| Direction | Description |
|---|---|
| CREDIT | Money is added to the account. |
| DEBIT | Money is deducted from the account. |

### Direction Mapping

| Transaction Type | Account Role | Direction |
|---|---|---|
| DEPOSIT | Account receiving deposit | CREDIT |
| WITHDRAWAL | Account providing money | DEBIT |
| TRANSFER | Sender account | DEBIT |
| TRANSFER | Receiver account | CREDIT |

### Example

Suppose account `ACC000000001` transfers ₹2,000 to `ACC000000002`.

For the sender:

```json
{
    "transactionType": "TRANSFER",
    "amount": 2000,
    "transactionDirection": "DEBIT"
}
```

For the receiver:

```json
{
    "transactionType": "TRANSFER",
    "amount": 2000,
    "transactionDirection": "CREDIT"
}
```

The `TransactionMapper` contains a `toHistoryResponseDTO()` method that determines transaction direction according to the requested account number.

This ensures that the same transfer can be represented differently in the transaction histories of the sender and receiver.

---

## 9. Architecture and Implementation

The Transaction Management module follows a layered architecture.

### 9.1 Controller Layer

Class: `TransactionController`

Responsibilities:

- Exposes REST endpoints.
- Accepts HTTP requests.
- Receives request DTOs.
- Performs request validation using `@Valid`.
- Calls appropriate service methods.
- Returns HTTP responses.

### 9.2 Service Layer

Class: `TransactionService`

Responsibilities:

- Implements transaction business logic.
- Validates account existence.
- Validates account status.
- Checks sufficient account balance.
- Updates account balances.
- Generates transaction references.
- Creates transaction records.
- Retrieves transaction history.
- Applies transaction type and status filters.

The deposit, withdrawal, and transfer operations use Spring's `@Transactional` annotation.

### 9.3 Repository Layer

Class: `TransactionRepository`

Responsibilities:

- Saves transaction records.
- Retrieves transactions by transaction reference.
- Retrieves transactions associated with an account.
- Retrieves transactions by transaction type.
- Retrieves transactions by transaction status.
- Retrieves transactions involving either the primary or related account.

The repository uses Spring Data JPA and custom JPQL queries where required.

### 9.4 Entity Layer

Class: `Transaction`

Responsibilities:

- Represents the transactions database table.
- Maintains transaction information.
- Maintains relationships with bank accounts.
- Stores transaction type and status.
- Maintains creation and update timestamps.

### 9.5 DTO Layer

The module uses separate request DTOs for different financial operations.

| DTO | Responsibility |
|---|---|
| DepositRequestDTO | Receives deposit information |
| WithdrawalRequestDTO | Receives withdrawal information |
| TransferRequestDTO | Receives sender, receiver, and transfer information |
| TransactionResponseDTO | Returns transaction details |

Separate request DTOs make the intention of each API clear and allow operation-specific validation.

### 9.6 Mapper Layer

Class: `TransactionMapper`

Responsibilities:

- Converts deposit requests into transaction entities.
- Converts withdrawal requests into transaction entities.
- Converts transfer requests into transaction entities.
- Converts transaction entities into response DTOs.
- Determines CREDIT and DEBIT direction for account transaction history.

---

## 10. API Design

The Transaction Management module exposes REST APIs under:

```text
/api/transactions
```

### 10.1 Deposit Money

| Property | Value |
|---|---|
| HTTP Method | POST |
| Endpoint | `/api/transactions/deposit` |
| Description | Deposits money into an existing account. |
| Success Response | 201 Created |

Request body:

```json
{
    "accountNumber": "ACC000000001",
    "amount": 5000,
    "description": "Monthly savings deposit"
}
```

The system validates the account, checks its status, updates the balance, creates a transaction record, and returns the transaction response.

### 10.2 Withdraw Money

| Property | Value |
|---|---|
| HTTP Method | POST |
| Endpoint | `/api/transactions/withdrawal` |
| Description | Withdraws money from an existing account. |
| Success Response | 201 Created |

Request body:

```json
{
    "accountNumber": "ACC000000001",
    "amount": 2000,
    "description": "Cash withdrawal"
}
```

The system validates the account status and available balance before deducting the withdrawal amount.

### 10.3 Transfer Money

| Property | Value |
|---|---|
| HTTP Method | POST |
| Endpoint | `/api/transactions/transfer` |
| Description | Transfers money between two bank accounts. |
| Success Response | 201 Created |

Request body:

```json
{
    "senderAccountNumber": "ACC000000001",
    "receiverAccountNumber": "ACC000000002",
    "amount": 1500,
    "description": "Transfer to another account"
}
```

The system validates both accounts, checks their status, verifies the sender's available balance, updates both balances, and creates a transfer transaction record.

### 10.4 Retrieve Transaction by Reference

| Property | Value |
|---|---|
| HTTP Method | GET |
| Endpoint | `/api/transactions/{reference}` |
| Description | Retrieves an individual transaction using its unique reference. |
| Success Response | 200 OK |

Example:

```http
GET /api/transactions/TXN8A4F21C9D730
```

No request body is required.

If the transaction reference does not exist, the system throws a ResourceNotFoundException.

### 10.5 Retrieve Account Transaction History

| Property | Value |
|---|---|
| HTTP Method | GET |
| Endpoint | `/api/transactions/account/{accountNumber}` |
| Description | Retrieves all transactions associated with an account. |
| Success Response | 200 OK |

Example:

```http
GET /api/transactions/account/ACC000000001
```

The transaction history includes:

- Deposits made into the account.
- Withdrawals made from the account.
- Transfers sent from the account.
- Transfers received by the account.

Transactions are ordered by creation time in descending order.

The response also identifies transaction direction as CREDIT or DEBIT.

### 10.6 Retrieve Transactions by Type

| Property | Value |
|---|---|
| HTTP Method | GET |
| Endpoint | `/api/transactions/account/{accountNumber}/type/{type}` |
| Description | Retrieves transactions associated with an account based on transaction type. |
| Success Response | 200 OK |

Examples:

Retrieve deposit transactions:

```http
GET /api/transactions/account/ACC000000001/type/DEPOSIT
```

Retrieve withdrawal transactions:

```http
GET /api/transactions/account/ACC000000001/type/WITHDRAWAL
```

Retrieve transfer transactions:

```http
GET /api/transactions/account/ACC000000001/type/TRANSFER
```

Supported transaction types:

- DEPOSIT
- WITHDRAWAL
- TRANSFER

### 10.7 Retrieve Transactions by Status

| Property | Value |
|---|---|
| HTTP Method | GET |
| Endpoint | `/api/transactions/account/{accountNumber}/status/{status}` |
| Description | Retrieves transactions associated with an account based on transaction status. |
| Success Response | 200 OK |

Examples:

Retrieve successful transactions:

```http
GET /api/transactions/account/ACC000000001/status/SUCCESS
```

Retrieve pending transactions:

```http
GET /api/transactions/account/ACC000000001/status/PENDING
```

Retrieve failed transactions:

```http
GET /api/transactions/account/ACC000000001/status/FAILED
```

Supported transaction statuses:

- SUCCESS
- PENDING
- FAILED

---

## 11. Request Validation

The module uses Jakarta Bean Validation to validate incoming request data.

### DepositRequestDTO

| Field | Validation |
|---|---|
| accountNumber | Required, must follow the ACC plus 9 digits format |
| amount | Required, must be greater than zero |
| description | Optional |

### WithdrawalRequestDTO

| Field | Validation |
|---|---|
| accountNumber | Required, must follow the ACC plus 9 digits format |
| amount | Required, must be greater than zero |
| description | Optional |

### TransferRequestDTO

| Field | Validation |
|---|---|
| senderAccountNumber | Required, must follow the ACC plus 9 digits format |
| receiverAccountNumber | Required, must follow the ACC plus 9 digits format |
| amount | Required, must be greater than zero |
| description | Optional |

### Validation Annotations Used

- `@NotBlank`
- `@NotNull`
- `@DecimalMin`
- `@Pattern`
- `@Valid`

Financial amounts are represented using `BigDecimal` to avoid floating-point precision problems.

---

## 12. Exception Handling

The module uses centralized exception handling through `GlobalExceptionHandler`.

The following exceptions are handled:

| Exception | HTTP Status | Description |
|---|---|---|
| ResourceNotFoundException | 404 Not Found | Account or transaction does not exist. |
| BusinessRuleException | 409 Conflict | A financial operation violates a business rule. |
| MethodArgumentNotValidException | 400 Bad Request | Request validation fails. |
| DataIntegrityViolationException | 409 Conflict | A database constraint is violated. |

### Example Error Scenarios

- Account not found.
- Transaction reference not found.
- Deposit attempted on an inactive account.
- Withdrawal attempted on a closed account.
- Insufficient account balance.
- Transfer between the same account.
- Transfer involving an inactive account.
- Invalid transaction amount.
- Invalid account number format.
- Invalid transaction type or status.

The centralized exception handler provides consistent error responses to API clients.

---

## 13. Testing

The Transaction Management module has been tested using manual API testing and automated testing.

### 13.1 Manual API Testing

All seven transaction endpoints were tested manually using Postman.

The testing covered:

- Deposit operations.
- Withdrawal operations.
- Transfer operations.
- Transaction retrieval by reference.
- Account transaction history.
- Transaction type filtering.
- Transaction status filtering.

The account balances and transaction responses were verified after performing financial operations.

### 13.2 Service Layer Testing

The `TransactionServiceTest` class uses:

- JUnit 5
- Mockito

The service layer tests cover:

- Successful deposit operations.
- Successful withdrawal operations.
- Successful fund transfers.
- Account balance calculations.
- Transaction reference generation.
- Transaction type and status assignment.
- Account existence validation.
- Account status validation.
- Insufficient balance scenarios.
- Same-account transfer validation.
- Transaction retrieval.
- Account transaction history.
- Transaction filtering.

**Test result: All 15 Transaction Service test cases passed.**

### 13.3 Controller Layer Testing

The `TransactionControllerTest` class uses:

- JUnit 5
- Mockito
- MockMvc

The controller tests cover:

- Deposit endpoint.
- Withdrawal endpoint.
- Transfer endpoint.
- Transaction retrieval by reference.
- Account transaction history.
- Transaction type filtering.
- Transaction status filtering.
- HTTP response status codes.
- Request and response handling.
- Request validation.

**Test result: All 13 Transaction Controller test cases passed.**

### 13.4 Overall Testing Result

| Testing Layer | Framework | Test Cases | Result |
|---|---|---:|---|
| Service Layer | JUnit 5 + Mockito | 15 | PASSED |
| Controller Layer | JUnit 5 + MockMvc | 13 | PASSED |
| Manual API Testing | Postman | 7 endpoints | PASSED |

**Total automated test cases: 28**

All 28 automated test cases passed during project testing.

---

## 14. Security Considerations

The current module is developed before the complete authentication and authorization implementation.

In the planned security implementation:

- Only authenticated users should perform financial transactions.
- Customers should only access their own accounts.
- Customers must not be allowed to transfer money from another customer's account.
- Transaction history should only be accessible to authorized users.
- Sensitive transaction information must not be exposed unnecessarily.
- Financial operations should be protected using role-based access control.
- Transaction APIs should validate the identity and ownership of the requesting user.

When Spring Security and JWT authentication are implemented, account ownership should be verified using the authenticated user's identity rather than trusting account numbers supplied by the client.

---

## 15. Future Enhancements

The following features may be added in future versions:

- Transaction pagination and sorting.
- Account statement generation.
- Transaction search by date range.
- Advanced transaction filtering.
- Transaction receipts in PDF format.
- Transaction reversal and refund functionality.
- Real-time email and SMS notifications.
- UPI and payment gateway integration.
- Scheduled transactions.
- Recurring payments.
- External bank transfers.
- Transaction audit logs.
- Improved concurrency control for simultaneous transactions.
- Enhanced transaction status processing.
- Role-based transaction authorization.

---

## 16. Conclusion

The Transaction Management module provides the financial transaction functionality of the Bank Management System.

It supports deposits, withdrawals, and transfers between bank accounts while maintaining transaction records and updating account balances.

The module follows a layered architecture that separates HTTP request handling, business logic, database operations, entity management, and data transfer responsibilities.

It also implements account status validation, sufficient balance verification, unique transaction references, and transaction history retrieval.

The module has been manually tested using Postman and automatically tested using JUnit 5, Mockito, and MockMvc.

With all 28 automated test cases passing, the initial implementation and testing of the Transaction Management module are complete.

This module provides the foundation for upcoming banking features, including authentication, authorization, account statements, notifications, and advanced financial operations.