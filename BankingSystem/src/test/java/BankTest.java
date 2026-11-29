
/**
 *
 * @author compu magic
 * 
 */
import com.mycompany.bankingsystem.Account;
import com.mycompany.bankingsystem.Account_Checking;
import com.mycompany.bankingsystem.Account_Savings;
import com.mycompany.bankingsystem.Bank;
import com.mycompany.bankingsystem.Customer;
import com.mycompany.bankingsystem.enum_AccountType;
import com.mycompany.bankingsystem.enum_TransactionType;
import java.math.BigDecimal;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

public class BankTest {

    private Bank bank;
    private Customer mostafa;

    @BeforeEach
    public void setUp() {
        bank = new Bank();
        mostafa = bank.createCustomer("Mostafa Ahmed", "mostafa@example.com");
    }

    @AfterEach
    public void tearDown() {
        bank = null;
        mostafa = null;
    }

    // ---------- Customers ----------

    @Test
    public void testCreateCustomerGeneratesId() {
        Customer second = bank.createCustomer("Sara Hassan", "sara@example.com");

        assertEquals("C00001", mostafa.getCustomerId());
        assertEquals("C00002", second.getCustomerId());
    }

    @Test
    public void testGetCustomer() {
        assertSame(mostafa, bank.getCustomer("C00001"));
    }

    @Test
    public void testGetCustomerNotFound() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> bank.getCustomer("C99999"));

        assertEquals("Customer not found: C99999", ex.getMessage());
    }

    @Test
    public void testCreateCustomerWithInvalidData() {
        assertThrows(IllegalArgumentException.class,
                () -> bank.createCustomer("", "x@example.com"));
        assertThrows(IllegalArgumentException.class,
                () -> bank.createCustomer("Name", "  "));

        assertEquals(1, bank.getAllCustomers().size());   // only Mostafa
    }

    @Test
    public void testGetAllCustomers() {
        bank.createCustomer("Sara Hassan", "sara@example.com");

        assertEquals(2, bank.getAllCustomers().size());
        assertThrows(UnsupportedOperationException.class,
                () -> bank.getAllCustomers().add(null));
    }

    // ---------- Open account ----------

    @Test
    public void testOpenCheckingAccount() {
        Account account = bank.openAccount("C00001", enum_AccountType.CHECKING,
                new BigDecimal("1000"));

        assertEquals("A000001", account.getAccountNumber());
        assertInstanceOf(Account_Checking.class, account);
        assertEquals(enum_AccountType.CHECKING, account.getAccountType());
        assertEquals(new BigDecimal("1000.00"), account.getBalance());
        assertSame(mostafa, account.getOwner());
    }

    @Test
    public void testOpenSavingsAccount() {
        Account account = bank.openAccount("C00001", enum_AccountType.SAVINGS,
                new BigDecimal("5000"));

        assertInstanceOf(Account_Savings.class, account);
        assertEquals(new BigDecimal("100.00"), account.calculateInterest());
    }

    @ParameterizedTest
    @EnumSource(enum_AccountType.class)
    public void testOpenAccountForEveryType(enum_AccountType type) {
        Account account = bank.openAccount("C00001", type, BigDecimal.ZERO);

        assertEquals(type, account.getAccountType());
    }

    @Test
    public void testAccountNumbersAreGeneratedInOrder() {
        Account first = bank.openAccount("C00001", enum_AccountType.CHECKING, BigDecimal.ZERO);
        Account second = bank.openAccount("C00001", enum_AccountType.SAVINGS, BigDecimal.ZERO);

        assertEquals("A000001", first.getAccountNumber());
        assertEquals("A000002", second.getAccountNumber());
    }

    @Test
    public void testOpenAccountIsAddedToCustomer() {
        Account account = bank.openAccount("C00001", enum_AccountType.CHECKING, BigDecimal.TEN);

        assertEquals(1, mostafa.getAccounts().size());
        assertSame(account, mostafa.getAccounts().get(0));
    }

    @Test
    public void testInitialDepositCreatesTransaction() {
        Account account = bank.openAccount("C00001", enum_AccountType.CHECKING,
                new BigDecimal("250"));

        assertEquals(1, account.getTransactionHistory().size());
        assertEquals(enum_TransactionType.DEPOSIT,
                account.getTransactionHistory().get(0).getType());
    }

    @Test
    public void testZeroInitialDepositCreatesNoTransaction() {
        Account account = bank.openAccount("C00001", enum_AccountType.CHECKING,
                BigDecimal.ZERO);

        assertEquals(new BigDecimal("0.00"), account.getBalance());
        assertTrue(account.getTransactionHistory().isEmpty());
    }

    @Test
    public void testOpenAccountUnknownCustomer() {
        assertThrows(IllegalArgumentException.class,
                () -> bank.openAccount("C99999", enum_AccountType.CHECKING, BigDecimal.TEN));
    }

    @Test
    public void testOpenAccountNullType() {
        assertThrows(IllegalArgumentException.class,
                () -> bank.openAccount("C00001", null, BigDecimal.TEN));
    }

    @Test
    public void testOpenAccountNullDeposit() {
        assertThrows(IllegalArgumentException.class,
                () -> bank.openAccount("C00001", enum_AccountType.CHECKING, null));
    }

    @Test
    public void testOpenAccountNegativeDeposit() {
        assertThrows(IllegalArgumentException.class,
                () -> bank.openAccount("C00001", enum_AccountType.CHECKING,
                        new BigDecimal("-1")));

        assertTrue(bank.getAllAccounts().isEmpty());
    }

    // ---------- Find account ----------

    @Test
    public void testGetAccount() {
        Account account = bank.openAccount("C00001", enum_AccountType.CHECKING, BigDecimal.TEN);

        assertSame(account, bank.getAccount("A000001"));
    }

    @Test
    public void testGetAccountNotFound() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> bank.getAccount("A999999"));

        assertEquals("Account not found: A999999", ex.getMessage());
    }

    @Test
    public void testGetAllAccounts() {
        bank.openAccount("C00001", enum_AccountType.CHECKING, BigDecimal.TEN);
        bank.openAccount("C00001", enum_AccountType.SAVINGS, BigDecimal.TEN);

        assertEquals(2, bank.getAllAccounts().size());
        assertThrows(UnsupportedOperationException.class,
                () -> bank.getAllAccounts().add(null));
    }

    // ---------- Deposit / Withdraw through the bank ----------

    @Test
    public void testBankDeposit() {
        bank.openAccount("C00001", enum_AccountType.CHECKING, new BigDecimal("1000"));

        bank.deposit("A000001", new BigDecimal("500"));

        assertEquals(new BigDecimal("1500.00"), bank.getAccount("A000001").getBalance());
    }

    @Test
    public void testBankWithdraw() {
        bank.openAccount("C00001", enum_AccountType.CHECKING, new BigDecimal("1000"));

        bank.withdraw("A000001", new BigDecimal("400"));

        assertEquals(new BigDecimal("600.00"), bank.getAccount("A000001").getBalance());
    }

    @Test
    public void testBankWithdrawInsufficientBalance() {
        bank.openAccount("C00001", enum_AccountType.CHECKING, new BigDecimal("100"));

        assertThrows(IllegalStateException.class,
                () -> bank.withdraw("A000001", new BigDecimal("200")));

        assertEquals(new BigDecimal("100.00"), bank.getAccount("A000001").getBalance());
    }

    @Test
    public void testBankDepositUnknownAccount() {
        assertThrows(IllegalArgumentException.class,
                () -> bank.deposit("A999999", BigDecimal.TEN));
    }

    @Test
    public void testBankWithdrawUnknownAccount() {
        assertThrows(IllegalArgumentException.class,
                () -> bank.withdraw("A999999", BigDecimal.TEN));
    }

    // ---------- Full scenario ----------

    @Test
    public void testFullScenario() {
        // Arrange: one customer, two accounts
        bank.openAccount("C00001", enum_AccountType.CHECKING, new BigDecimal("1000"));
        bank.openAccount("C00001", enum_AccountType.SAVINGS, new BigDecimal("5000"));

        // Act
        bank.deposit("A000001", new BigDecimal("300"));
        bank.withdraw("A000001", new BigDecimal("120.50"));
        bank.withdraw("A000002", new BigDecimal("1000"));

        // Assert
        assertEquals(new BigDecimal("1179.50"), bank.getAccount("A000001").getBalance());
        assertEquals(new BigDecimal("4000.00"), bank.getAccount("A000002").getBalance());
        assertEquals(3, bank.getAccount("A000001").getTransactionHistory().size());
        assertEquals(2, bank.getAccount("A000002").getTransactionHistory().size());
        assertTrue(mostafa.toString().contains("Number of accounts: 2"));
    }
}
