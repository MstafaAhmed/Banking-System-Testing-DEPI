package com.mycompany.bankingsystem;

/**
 *
 * @author mostafa ahmed
 * 
 */

import java.math.BigDecimal;
import java.math.RoundingMode;


//applyMonthlyInterest
public class Account_Savings extends Account {
 
    // Default interest rate = 2%
    private static final BigDecimal DEFAULT_INTEREST_RATE =
            new BigDecimal("0.02");

    private final BigDecimal interestRate;

    // Constructor
    public Account_Savings(
            String accountNumber,
            Customer owner,
            BigDecimal openingBalance) {

        this(
                accountNumber,
                owner,
                openingBalance,
                DEFAULT_INTEREST_RATE
        );
    }

    // Constructor with custom interest rate
    public Account_Savings(
            String accountNumber,
            Customer owner,
            BigDecimal openingBalance,
            BigDecimal interestRate) {

        super(accountNumber, owner, openingBalance);

        if (interestRate == null || interestRate.signum() < 0) {
            throw new IllegalArgumentException(
                    "Interest rate cannot be negative."
            );
        }

        this.interestRate = interestRate;
    }

    // Return account type
    @Override
    public enum_AccountType getAccountType() {

        return enum_AccountType.SAVINGS;
    }

    // Get interest rate
    public BigDecimal getInterestRate() {

        return interestRate;
    }

    // Calculate interest
    @Override
    public BigDecimal calculateInterest() {

        return getBalance()
                .multiply(interestRate)
                .setScale(2, RoundingMode.HALF_UP);
    }

    
}
