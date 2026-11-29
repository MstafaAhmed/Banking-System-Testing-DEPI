package com.mycompany.bankingsystem;

/**
 *
 * @author mostafa ahmed
 * 
 */
import java.math.BigDecimal;

public class Account_Checking extends Account{

    // Constructor
    public Account_Checking(
            String accountNumber,
            Customer owner,
            BigDecimal openingBalance) {

        super(accountNumber, owner, openingBalance);
    }

    // Return account type
    @Override
    public enum_AccountType getAccountType() {

        return enum_AccountType.CHECKING;
    }

    // Checking accounts do not earn interest
    @Override
    public BigDecimal calculateInterest() {

        return BigDecimal.ZERO.setScale(2);
    }
}
