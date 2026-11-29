
/**
 *
 * @author compu magic
 * 
 */
import com.mycompany.bankingsystem.Account;
import com.mycompany.bankingsystem.Account_Checking;
import com.mycompany.bankingsystem.Customer;
import com.mycompany.bankingsystem.Transaction;
import com.mycompany.bankingsystem.enum_AccountStatus;
import com.mycompany.bankingsystem.enum_TransactionStatus;
import com.mycompany.bankingsystem.enum_TransactionType;
import java.math.BigDecimal;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

/**
 * Tests the common behaviour of Account (deposit, withdraw, status...).
 * Account is abstract, so Account_Checking is used as the concrete class.
 */
public class AccountTest {

    private Customer owner;
    private Account account;

    @BeforeEach
    public void setUp() {
        owner = new Customer("C00001", "Mostafa Ahmed", "mostafa@example.com");
        account = new Account_Checking("A000001", owner, new BigDecimal("1000"));
    }

    @AfterEach
    public void tearDown() {
        owner = null;
        account = null;
    }

    // ---------- Constructor ----------

    @Test
    public void testInitialState() {
        assertEquals("A000001", account.getAccountNumber());
        assertSame(owner, account.getOwner());
        assertEquals(new BigDecimal("1000.00"), account.getBalance());
        assertEquals(enum_AccountStatus.ACTIVE, account.getStatus());
        assertTrue(account.getTransactionHistory().isEmpty());
    }

    @Test
    public void testZeroOpeningBalanceIsAllowed() {
        Account a = new Account_Checking("A000002", owner, BigDecimal.ZERO);

        assertEquals(new BigDecimal("0.00"), a.getBalance());
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"   "})
    public void testInvalidAccountNumber(String number) {
        assertThrows(IllegalArgumentException.class,
                () -> new Account_Checking(number, owner, BigDecimal.TEN));
    }

    @Test
    public void testNullOwner() {
        assertThrows(IllegalArgumentException.class,
                () -> new Account_Checking("A000002", null, BigDecimal.TEN));
    }

    @Test
    public void testNegativeOpeningBalance() {
        assertThrows(IllegalArgumentException.class,
                () -> new Account_Checking("A000002", owner, new BigDecimal("-1")));
    }

    @Test
    public void testNullOpeningBalance() {
        assertThrows(IllegalArgumentException.class,
                () -> new Account_Checking("A000002", owner, null));
    }

    // ---------- Deposit ----------

    @Test
    public void testDeposit() {
        // Act
        account.deposit(new BigDecimal("500"));

        // Assert
        assertEquals(new BigDecimal("1500.00"), account.getBalance());
        assertEquals(1, account.getTransactionHistory().size());

        Transaction t = account.getTransactionHistory().get(0);
        assertEquals(enum_TransactionType.DEPOSIT, t.getType());
        assertEquals(enum_TransactionStatus.COMPLETED, t.getStatus());
        assertEquals(new BigDecimal("500.00"), t.getAmount());
        assertEquals("A000001", t.getAccountNumber());
    }

    @ParameterizedTest
    @CsvSource({
        "1000, 500,    1500.00",
        "1000, 0.01,   1000.01",
        "0,    250.75, 250.75",
        "50,   100.555, 150.56"      // 100.555 is rounded HALF_UP to 100.56
    })
    public void testDepositWithMultipleValues(String opening, String deposit, String expected) {
        Account a = new Account_Checking("A000009", owner, new BigDecimal(opening));

        a.deposit(new BigDecimal(deposit));

        assertEquals(new BigDecimal(expected), a.getBalance());
    }

    @ParameterizedTest
    @ValueSource(strings = {"0", "-100", "-0.01", "0.004"})
    public void testDepositInvalidAmount(String amount) {
        assertThrows(IllegalArgumentException.class,
                () -> account.deposit(new BigDecimal(amount)));

        assertEquals(new BigDecimal("1000.00"), account.getBalance());
        assertTrue(account.getTransactionHistory().isEmpty());
    }

    @Test
    public void testDepositNullAmount() {
        assertThrows(IllegalArgumentException.class, () -> account.deposit(null));
    }

    // ---------- Withdraw ----------

    @Test
    public void testWithdraw() {
        account.withdraw(new BigDecimal("300"));

        assertEquals(new BigDecimal("700.00"), account.getBalance());
        assertEquals(1, account.getTransactionHistory().size());

        Transaction t = account.getTransactionHistory().get(0);
        assertEquals(enum_TransactionType.WITHDRAWAL, t.getType());
        assertEquals(enum_TransactionStatus.COMPLETED, t.getStatus());
    }

    @Test
    public void testWithdrawEntireBalance() {
        account.withdraw(new BigDecimal("1000"));

        assertEquals(new BigDecimal("0.00"), account.getBalance());
    }

    @Test
    public void testWithdrawInsufficientBalance() {
        // Act & Assert
        IllegalStateException ex = assertThrows(IllegalStateException.class,
                () -> account.withdraw(new BigDecimal("1000.01")));

        assertEquals("Insufficient balance!", ex.getMessage());

        // Balance does not change, but the failed attempt is recorded
        assertEquals(new BigDecimal("1000.00"), account.getBalance());
        assertEquals(1, account.getTransactionHistory().size());

        Transaction t = account.getTransactionHistory().get(0);
        assertEquals(enum_TransactionType.WITHDRAWAL, t.getType());
        assertEquals(enum_TransactionStatus.FAILED, t.getStatus());
    }

    @ParameterizedTest
    @ValueSource(strings = {"0", "-50", "-0.01"})
    public void testWithdrawInvalidAmount(String amount) {
        assertThrows(IllegalArgumentException.class,
                () -> account.withdraw(new BigDecimal(amount)));

        assertEquals(new BigDecimal("1000.00"), account.getBalance());
        assertTrue(account.getTransactionHistory().isEmpty());
    }

    @Test
    public void testWithdrawNullAmount() {
        assertThrows(IllegalArgumentException.class, () -> account.withdraw(null));
    }

    @Test
    public void testDepositThenWithdraw() {
        account.deposit(new BigDecimal("200"));
        account.withdraw(new BigDecimal("150.50"));

        assertEquals(new BigDecimal("1049.50"), account.getBalance());
        assertEquals(2, account.getTransactionHistory().size());
    }

    // ---------- Account status ----------

    @Test
    public void testFrozenAccountRejectsDepositAndWithdraw() {
        account.freeze();

        IllegalStateException ex1 = assertThrows(IllegalStateException.class,
                () -> account.deposit(new BigDecimal("10")));
        IllegalStateException ex2 = assertThrows(IllegalStateException.class,
                () -> account.withdraw(new BigDecimal("10")));

        assertEquals("Account is not active.", ex1.getMessage());
        assertEquals("Account is not active.", ex2.getMessage());
        assertEquals(new BigDecimal("1000.00"), account.getBalance());
    }

    @Test
    public void testClosedAccountRejectsDepositAndWithdraw() {
        account.close();

        assertThrows(IllegalStateException.class,
                () -> account.deposit(new BigDecimal("10")));
        assertThrows(IllegalStateException.class,
                () -> account.withdraw(new BigDecimal("10")));
    }

    @Test
    public void testFreeze() {
        account.freeze();

        assertEquals(enum_AccountStatus.FROZEN, account.getStatus());
    }

    @Test
    public void testActivateAfterFreeze() {
        account.freeze();
        account.activate();

        assertEquals(enum_AccountStatus.ACTIVE, account.getStatus());

        account.deposit(new BigDecimal("10"));          // works again
        assertEquals(new BigDecimal("1010.00"), account.getBalance());
    }

    @Test
    public void testClose() {
        account.close();

        assertEquals(enum_AccountStatus.CLOSED, account.getStatus());
    }

    @Test
    public void testFrozenAccountCanBeClosed() {
        account.freeze();
        account.close();

        assertEquals(enum_AccountStatus.CLOSED, account.getStatus());
    }

    @Test
    public void testClosedAccountCannotBeFrozen() {
        account.close();

        assertThrows(IllegalStateException.class, () -> account.freeze());
        assertEquals(enum_AccountStatus.CLOSED, account.getStatus());
    }

    @Test
    public void testClosedAccountCannotBeActivated() {
        account.close();

        assertThrows(IllegalStateException.class, () -> account.activate());
        assertEquals(enum_AccountStatus.CLOSED, account.getStatus());
    }

    // ---------- Other ----------

    @Test
    public void testTransactionHistoryCannotBeModifiedFromOutside() {
        assertThrows(UnsupportedOperationException.class,
                () -> account.getTransactionHistory().add(null));
    }

    @Test
    public void testToString() {
        String result = account.toString();

        assertTrue(result.contains("A000001"));
        assertTrue(result.contains("CHECKING"));
        assertTrue(result.contains("Mostafa Ahmed"));
        assertTrue(result.contains("1000.00"));
        assertTrue(result.contains("ACTIVE"));
    }
}

