
package com.mycompany.bankingsystem;



/**
 *
 * @author compu magic
 */
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Customer {

    // Attributes
    private final String customerId;
    private final String name;
    private final String email;

    private final List<Account> accounts;

    // Constructor
    public Customer(String customerId, String name, String email) {

        if (customerId == null || customerId.trim().isEmpty()) {
            throw new IllegalArgumentException("Invalid customer ID.");
        }

        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Name cannot be empty.");
        }

        if (email == null || email.trim().isEmpty()) {
            throw new IllegalArgumentException("Email cannot be empty.");
        }

        this.customerId = customerId;
        this.name = name.trim();
        this.email = email.trim();

        accounts = new ArrayList<>();
    }

    // Add account to customer
    public void addAccount(Account account) {

        if (account == null) {
            throw new IllegalArgumentException("Account cannot be null.");
        }

        accounts.add(account);
    }

    // Getters
    public String getCustomerId() {
        return customerId;
    }

    public String getName() {
        return name;
    }

    public String getEmail() {
        return email;
    }

    public List<Account> getAccounts() {

        return Collections.unmodifiableList(accounts);
    }

    // Display customer information
    @Override
    public String toString() {

        return "Customer ID: " + customerId
                + " | Name: " + name
                + " | Email: " + email
                + " | Number of accounts: " + accounts.size();
    }

    
}
