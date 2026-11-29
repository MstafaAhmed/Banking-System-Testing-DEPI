package com.mycompany.bankingsystem;

import java.math.BigDecimal;
import java.util.List;
import java.util.Scanner;


public class BankingSystem {

    private final Bank bank;
    private final Scanner scanner;

    // Constructor
    public BankingSystem() {

        bank = new Bank();

        scanner = new Scanner(System.in);
    }

    // Main method
    public static void main(String[] args) {

        BankingSystem system = new BankingSystem();

        system.start();
    }

    // Start application
    public void start() {

        System.out.println("Welcome to the Banking System!");

        boolean running = true;

        while (running) {

            displayMenu();

            System.out.print("Choose an option: ");

            String choice = scanner.nextLine().trim();

            try {

                switch (choice) {

                    case "1":
                        createCustomer();
                        break;

                    case "2":
                        openAccount(enum_AccountType.CHECKING);
                        break;

                    case "3":
                        openAccount(enum_AccountType.SAVINGS);
                        break;

                    case "4":
                        deposit();
                        break;

                    case "5":
                        withdraw();
                        break;

                    case "6":
                        checkBalance();
                        break;

                    case "7":
                        showTransactionHistory();
                        break;

                    case "8":
                        showCustomerInformation();
                        break;

                    case "9":
                        showAllAccounts();
                        break;

                    case "0":
                        running = false;

                        System.out.println(
                                "Thank you for using the Banking System."
                        );

                        break;

                    default:
                        System.out.println("Invalid option. Try again.");
                }

            } catch (IllegalArgumentException | IllegalStateException ex) {

                System.out.println("Error: " + ex.getMessage());
            }

            System.out.println();
        }

        scanner.close();
    }

    // Display main menu
    private void displayMenu() {

        System.out.println("====================================");
        System.out.println("           BANKING SYSTEM");
        System.out.println("====================================");

        System.out.println("1. Create New Customer");
        System.out.println("2. Open Checking Account");
        System.out.println("3. Open Savings Account");
        System.out.println("4. Deposit Money");
        System.out.println("5. Withdraw Money");
        System.out.println("6. Check Account Balance");
        System.out.println("7. View Transaction History");
        System.out.println("8. Display Customer Information");
        System.out.println("9. Display All Accounts");
        System.out.println("0. Exit");

        System.out.println("====================================");
    }

    // Create customer
    private void createCustomer() {

        System.out.print("Enter customer name: ");

        String name = scanner.nextLine();

        System.out.print("Enter customer email: ");

        String email = scanner.nextLine();

        Customer customer = bank.createCustomer(name, email);

        System.out.println("Customer created successfully!");

        System.out.println(
                "Customer ID: " + customer.getCustomerId()
        );
    }

    // Open account
    private void openAccount(enum_AccountType type) {

        System.out.print("Enter customer ID: ");

        String customerId = scanner.nextLine().trim();

        BigDecimal openingDeposit = readAmount(
                "Enter initial deposit (enter 0 if none): ",
                true
        );

        Account account = bank.openAccount(
                customerId,
                type,
                openingDeposit
        );

        System.out.println(type + " account opened successfully!");

        System.out.println(
                "Account Number: " + account.getAccountNumber()
        );

        System.out.println(
                "Current Balance: " + account.getBalance().toPlainString()
        );
    }

    // Deposit
    private void deposit() {

        System.out.print("Enter account number: ");

        String accountNumber = scanner.nextLine().trim();

        BigDecimal amount = readAmount(
                "Enter deposit amount: ",
                false
        );

        bank.deposit(accountNumber, amount);

        System.out.println("Deposit completed successfully!");

        System.out.println(
                "New Balance: "
                + bank.getAccount(accountNumber)
                        .getBalance().toPlainString()
        );
    }

    // Withdraw
    private void withdraw() {

        System.out.print("Enter account number: ");

        String accountNumber = scanner.nextLine().trim();

        BigDecimal amount = readAmount(
                "Enter withdrawal amount: ",
                false
        );

        bank.withdraw(accountNumber, amount);

        System.out.println("Withdrawal completed successfully!");

        System.out.println(
                "New Balance: "
                + bank.getAccount(accountNumber)
                        .getBalance().toPlainString()
        );
    }

    // Check balance
    private void checkBalance() {

        System.out.print("Enter account number: ");

        String accountNumber = scanner.nextLine().trim();

        Account account = bank.getAccount(accountNumber);

        System.out.println("Account Type: " + account.getAccountType());

        System.out.println("Account Status: " + account.getStatus());

        System.out.println(
                "Account Balance: " + account.getBalance().toPlainString()
        );

        if (account.getAccountType() == enum_AccountType.SAVINGS) {

            System.out.println(
                    "Estimated Interest: "
                    + account.calculateInterest().toPlainString()
            );
        }
    }

    // Display transaction history
    private void showTransactionHistory() {

        System.out.print("Enter account number: ");

        String accountNumber = scanner.nextLine().trim();

        Account account = bank.getAccount(accountNumber);

        List<Transaction> history = account.getTransactionHistory();

        System.out.println(
                "Transaction History for Account: "
                + account.getAccountNumber()
        );

        if (history.isEmpty()) {

            System.out.println("No transactions found.");

            return;
        }

        for (Transaction transaction : history) {

            System.out.println(transaction);
        }
    }

    // Display customer information
    private void showCustomerInformation() {

        System.out.print("Enter customer ID: ");

        String customerId = scanner.nextLine().trim();

        Customer customer = bank.getCustomer(customerId);

        System.out.println(customer);

        if (customer.getAccounts().isEmpty()) {

            System.out.println("This customer has no accounts.");

            return;
        }

        for (Account account : customer.getAccounts()) {

            System.out.println(account);
        }
    }

    // Display all accounts
    private void showAllAccounts() {

        List<Account> allAccounts = bank.getAllAccounts();

        if (allAccounts.isEmpty()) {

            System.out.println("No accounts have been opened.");

            return;
        }

        for (Account account : allAccounts) {

            System.out.println(account);
        }
    }

    // Read and validate monetary amount
    private BigDecimal readAmount(String prompt, boolean allowZero) {

        while (true) {

            System.out.print(prompt);

            String input = scanner.nextLine().trim();

            try {

                BigDecimal amount = new BigDecimal(input);

                if (amount.signum() < 0
                        || (!allowZero && amount.signum() == 0)) {

                    System.out.println(
                            allowZero
                            ? "Amount cannot be negative."
                            : "Amount must be greater than zero."
                    );

                    continue;
                }

                return amount;

            } catch (NumberFormatException ex) {

                System.out.println(
                        "Please enter a valid number, e.g. 250 or 250.50."
                );
            }
        }
    }
}