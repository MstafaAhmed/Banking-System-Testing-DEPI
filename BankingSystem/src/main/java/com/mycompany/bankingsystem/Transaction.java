
package com.mycompany.bankingsystem;

/**
 *
 * @author mostafa ahmed
 * 
 */
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.concurrent.atomic.AtomicLong;

public class Transaction {

    // Automatically generate transaction IDs
    private static final AtomicLong NEXT_ID = new AtomicLong(1);

    private static final DateTimeFormatter DATE_FORMAT =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    // Attributes
    private final String transactionId;
    private final String accountNumber;
    private final BigDecimal amount;

    private final enum_TransactionType type;
    private final enum_TransactionStatus status;

    private final LocalDateTime timestamp;
    private final String description;

    // Constructor
    public Transaction(
            String accountNumber,
            BigDecimal amount,
            enum_TransactionType type,
            enum_TransactionStatus status,
            String description) {

        if (accountNumber == null || accountNumber.trim().isEmpty()) {
            throw new IllegalArgumentException("Invalid account number.");
        }

        if (amount == null || amount.signum() <= 0) {
            throw new IllegalArgumentException("Invalid amount.");
        }

        if (type == null || status == null) {
            throw new IllegalArgumentException("Invalid transaction details.");
        }

        this.transactionId = String.format(
                "T%06d",
                NEXT_ID.getAndIncrement()
        );

        this.accountNumber = accountNumber;

        this.amount = amount.setScale(
                2,
                java.math.RoundingMode.HALF_UP
        );

        this.type = type;
        this.status = status;

        this.timestamp = LocalDateTime.now();

        this.description = description == null ? "" : description;
    }

    // Getters
    public String getTransactionId() {
        return transactionId;
    }

    public String getAccountNumber() {
        return accountNumber;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public enum_TransactionType getType() {
        return type;
    }

    public enum_TransactionStatus getStatus() {
        return status;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public String getDescription() {
        return description;
    }

    // Display transaction information
    @Override
    public String toString() {

        return "Transaction ID: " + transactionId
                + " | Date: " + timestamp.format(DATE_FORMAT)
                + " | Type: " + type
                + " | Amount: " + amount.toPlainString()
                + " | Status: " + status
                + " | Description: " + description;
    }
}