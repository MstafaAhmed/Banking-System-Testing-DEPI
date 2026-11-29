
/**
 *
 * @author compu magic
 * 
 */

import com.mycompany.bankingsystem.Account_Savings;
import com.mycompany.bankingsystem.Customer;
import com.mycompany.bankingsystem.enum_AccountType;
import java.math.BigDecimal;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

public class AccountSavingsTest {

    private Customer owner;
    private Account_Savings savings;

    @BeforeEach
    public void setUp() {
        owner = new Customer("C00001", "Mostafa Ahmed", "mostafa@example.com");
        savings = new Account_Savings("A000001", owner, new BigDecimal("1000"));
    }

    @AfterEach
    public void tearDown() {
        owner = null;
        savings = null;
    }

    @Test
    public void testAccountType() {
        assertEquals(enum_AccountType.SAVINGS, savings.getAccountType());
    }

    @Test
    public void testDefaultInterestRateIsTwoPercent() {
        assertEquals(0, new BigDecimal("0.02").compareTo(savings.getInterestRate()));
    }

    @Test
    public void testCalculateInterest() {
        // 1000 * 0.02 = 20.00
        assertEquals(new BigDecimal("20.00"), savings.calculateInterest());
    }

    @ParameterizedTest
    @CsvSource({
        "0,        0.00",
        "1000,     20.00",
        "1234.56,  24.69",     // 24.6912 -> 24.69
        "50.25,    1.01",      // 1.005   -> 1.01 (HALF_UP)
        "100000,   2000.00"
    })
    public void testCalculateInterestWithMultipleBalances(String balance, String expected) {
        Account_Savings a = new Account_Savings("A000002", owner, new BigDecimal(balance));

        assertEquals(new BigDecimal(expected), a.calculateInterest());
    }

    @Test
    public void testInterestFollowsBalanceChanges() {
        savings.deposit(new BigDecimal("1000"));      // balance = 2000

        assertEquals(new BigDecimal("40.00"), savings.calculateInterest());
    }

    @Test
    public void testCustomInterestRate() {
        Account_Savings a = new Account_Savings("A000002", owner,
                new BigDecimal("1000"), new BigDecimal("0.05"));

        assertEquals(new BigDecimal("50.00"), a.calculateInterest());
    }

    @Test
    public void testZeroInterestRateIsAllowed() {
        Account_Savings a = new Account_Savings("A000002", owner,
                new BigDecimal("1000"), BigDecimal.ZERO);

        assertEquals(new BigDecimal("0.00"), a.calculateInterest());
    }

    @Test
    public void testNegativeInterestRate() {
        assertThrows(IllegalArgumentException.class, () ->
                new Account_Savings("A000002", owner,
                        new BigDecimal("1000"), new BigDecimal("-0.01")));
    }

    @Test
    public void testNullInterestRate() {
        assertThrows(IllegalArgumentException.class, () ->
                new Account_Savings("A000002", owner, new BigDecimal("1000"), null));
    }
}
