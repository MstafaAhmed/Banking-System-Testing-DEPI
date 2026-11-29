
package com.mycompany.bankingsystem;

/**
 *
 * @author mostafa ahmed
 * 
 */

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public abstract class Account {

    // Attributes
    private final String accountNumber;
    private final Customer owner;

    private BigDecimal balance;
    private enum_AccountStatus status;

    private final List<Transaction> transactions;

    // Constructor
    
    public Account(String accountNumber,
                   Customer owner,
                   BigDecimal openingBalance) {

        if (accountNumber == null || accountNumber.trim().isEmpty()) {
            throw new IllegalArgumentException("Account number cannot be empty.");
        }

        if (owner == null) {
            throw new IllegalArgumentException("Account must have an owner.");
        }

        if (openingBalance == null || openingBalance.signum() < 0) {
            throw new IllegalArgumentException("Invalid opening balance.");
        }

        this.accountNumber = accountNumber;
        this.owner = owner;
        this.balance = money(openingBalance);

        this.status = enum_AccountStatus.ACTIVE;

        this.transactions = new ArrayList<>();
    }

    
// Deposit money
    public void deposit(BigDecimal amount) {

        ensureActive();

        BigDecimal validAmount = validateAmount(amount);

        balance = balance.add(validAmount);

        recordTransaction(
                validAmount,
                enum_TransactionType.DEPOSIT,
                enum_TransactionStatus.COMPLETED,
                "Deposit completed"
        );
    }

    // Withdraw money
    public void withdraw(BigDecimal amount) {

        ensureActive();

        BigDecimal validAmount = validateAmount(amount);

        if (balance.compareTo(validAmount) < 0) {

            recordTransaction(
                    validAmount,
                    enum_TransactionType.WITHDRAWAL,
                    enum_TransactionStatus.FAILED,
                    "Insufficient balance"
            );

            throw new IllegalStateException("Insufficient balance!");
        }

        balance = balance.subtract(validAmount);

        recordTransaction(
                validAmount,
                enum_TransactionType.WITHDRAWAL,
                enum_TransactionStatus.COMPLETED,
                "Withdrawal completed"
        );
    }

    // Check whether account is active
    private void ensureActive() {

        if (status != enum_AccountStatus.ACTIVE) {
            throw new IllegalStateException("Account is not active.");
        }
    }

    // Validate transaction amount
    private BigDecimal validateAmount(BigDecimal amount) {

        if (amount == null) {
            throw new IllegalArgumentException("Amount cannot be null.");
        }

        BigDecimal validAmount = money(amount);

        if (validAmount.signum() <= 0) {
            throw new IllegalArgumentException(
                    "Amount must be greater than zero."
            );
        }

        return validAmount;
    }

    // Format monetary values to two decimal places
    protected static BigDecimal money(BigDecimal amount) {

        return amount.setScale(2, RoundingMode.HALF_UP);
    }

    // Record transaction
    private void recordTransaction(
            BigDecimal amount,
            enum_TransactionType type,
            enum_TransactionStatus transactionStatus,
            String description) {

        Transaction transaction = new Transaction( 
                accountNumber,
                amount,
                type,
                transactionStatus,
                description
        );

        transactions.add(transaction);
    }

    // Freeze account
    public void freeze() {

        if (status == enum_AccountStatus.CLOSED) {
            throw new IllegalStateException(
                    "Closed account cannot be frozen."
            );
        }

        status = enum_AccountStatus.FROZEN;
    }

    // Activate account
    public void activate() {

        if (status == enum_AccountStatus.CLOSED) {
            throw new IllegalStateException(
                    "Closed account cannot be activated."
            );
        }

        status = enum_AccountStatus.ACTIVE;
    }

    // Close account
    public void close() {

        status = enum_AccountStatus.CLOSED;
    }

    // Getters
    public String getAccountNumber() {
        return accountNumber;
    }

    public Customer getOwner() {
        return owner;
    }

    public BigDecimal getBalance() {
        return balance;
    }

    public enum_AccountStatus getStatus() {
        return status;
    }

    public List<Transaction> getTransactionHistory() {

        return Collections.unmodifiableList(transactions);
    }
    

    // Abstract methods
    public abstract enum_AccountType getAccountType();

    public abstract BigDecimal calculateInterest();

    // Display account information
    @Override
    public String toString() {

        return "Account Number: " + accountNumber
                + " | Type: " + getAccountType()
                + " | Owner: " + owner.getName()
                + " | Balance: " + balance.toPlainString()
                + " | Status: " + status;
    }
}
