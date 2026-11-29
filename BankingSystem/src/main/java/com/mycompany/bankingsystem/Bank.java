 
package com.mycompany.bankingsystem;

/**
 *
 * @author mostafa ahmed
 * 
 */

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class Bank {

    // Collections
    private final Map<String, Customer> customers;
    private final Map<String, Account> accounts;

    // Counters for automatic ID generation
    private long nextCustomerNumber;
    private long nextAccountNumber;

    // Constructor
    public Bank() {

        customers = new LinkedHashMap<>();

        accounts = new LinkedHashMap<>();

        nextCustomerNumber = 1;
        nextAccountNumber = 1;
    }

    // Create new customer
    public Customer createCustomer(String name, String email) {

        String customerId = String.format(
                "C%05d",
                nextCustomerNumber++
        );

        Customer customer = new Customer(
                customerId,
                name,
                email
        );

        customers.put(customerId, customer);

        return customer;
    }

    // Open new account
    public Account openAccount(
            String customerId,
            enum_AccountType type,
            BigDecimal initialDeposit) {

        Customer customer = getCustomer(customerId);

        if (type == null) {
            throw new IllegalArgumentException("Account type is required.");
        }

        if (initialDeposit == null || initialDeposit.signum() < 0) {
            throw new IllegalArgumentException("Invalid initial deposit.");
        }

        String accountNumber = String.format(
                "A%06d",
                nextAccountNumber++
        );

        Account account;

        // Create account according to its type
        if (type == enum_AccountType.CHECKING) {

            account = new Account_Checking(
                    accountNumber,
                    customer,
                    BigDecimal.ZERO
            );

        } else {

            account = new Account_Savings(
                    accountNumber,
                    customer,
                    BigDecimal.ZERO
            );
        }

        // Store account in HashMap
        accounts.put(accountNumber, account);

        // Add account to customer's account list
        customer.addAccount(account);

        // Make initial deposit if provided
        if (initialDeposit.compareTo(BigDecimal.ZERO) > 0) {

            account.deposit(initialDeposit);
        }

        return account;
    }

    // Find customer
    public Customer getCustomer(String customerId) {

        Customer customer = customers.get(customerId);

        if (customer == null) {
            throw new IllegalArgumentException(
                    "Customer not found: " + customerId
            );
        }

        return customer;
    }

    // Find account
    public Account getAccount(String accountNumber) {

        Account account = accounts.get(accountNumber);

        if (account == null) {
            throw new IllegalArgumentException(
                    "Account not found: " + accountNumber
            );
        }

        return account;
    }

    // Deposit money
    public void deposit(String accountNumber, BigDecimal amount) {

        Account account = getAccount(accountNumber);

        account.deposit(amount);
    }

    // Withdraw money
    public void withdraw(String accountNumber, BigDecimal amount) {

        Account account = getAccount(accountNumber);

        account.withdraw(amount);
    }

    // Get all customers
    public List<Customer> getAllCustomers() {

        return Collections.unmodifiableList(
                new ArrayList<>(customers.values())
        );
    }

    // Get all accounts
    public List<Account> getAllAccounts() {

        return Collections.unmodifiableList(
                new ArrayList<>(accounts.values())
        );
    }
}
