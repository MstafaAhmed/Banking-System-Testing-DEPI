
/**
 *
 * @author compu magic
 * 
 */

import com.mycompany.bankingsystem.Account_Checking;
import com.mycompany.bankingsystem.Customer;
import java.math.BigDecimal;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

public class CustomerTest {

    private Customer customer;

    @BeforeEach
    public void setUp() {
        customer = new Customer("C00001", "Mostafa Ahmed", "mostafa@example.com");
    }

    @AfterEach
    public void tearDown() {
        customer = null;
    }

    // ---------- Positive tests ----------

    @Test
    public void testConstructorSetsFields() {
        assertEquals("C00001", customer.getCustomerId());
        assertEquals("Mostafa Ahmed", customer.getName());
        assertEquals("mostafa@example.com", customer.getEmail());
        assertTrue(customer.getAccounts().isEmpty());
    }

    @Test
    public void testNameAndEmailAreTrimmed() {
        Customer c = new Customer("C00002", "  Sara Hassan  ", "  sara@example.com ");

        assertEquals("Sara Hassan", c.getName());
        assertEquals("sara@example.com", c.getEmail());
    }

    @Test
    public void testAddAccount() {
        // Arrange
        Account_Checking account =
                new Account_Checking("A000001", customer, BigDecimal.ZERO);

        // Act
        customer.addAccount(account);

        // Assert
        assertEquals(1, customer.getAccounts().size());
        assertSame(account, customer.getAccounts().get(0));
    }

    @Test
    public void testToString() {
        customer.addAccount(new Account_Checking("A000001", customer, BigDecimal.ZERO));

        String result = customer.toString();

        assertTrue(result.contains("C00001"));
        assertTrue(result.contains("Mostafa Ahmed"));
        assertTrue(result.contains("mostafa@example.com"));
        assertTrue(result.contains("Number of accounts: 1"));
    }

    // ---------- Negative / exception tests ----------

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"   "})
    public void testInvalidCustomerId(String id) {
        assertThrows(IllegalArgumentException.class,
                () -> new Customer(id, "Name", "mail@example.com"));
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"   "})
    public void testInvalidName(String name) {
        assertThrows(IllegalArgumentException.class,
                () -> new Customer("C00001", name, "mail@example.com"));
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"   "})
    public void testInvalidEmail(String email) {
        assertThrows(IllegalArgumentException.class,
                () -> new Customer("C00001", "Name", email));
    }

    @Test
    public void testAddNullAccount() {
        assertThrows(IllegalArgumentException.class, () -> customer.addAccount(null));
        assertEquals(0, customer.getAccounts().size());
    }

    @Test
    public void testAccountListCannotBeModifiedFromOutside() {
        assertThrows(UnsupportedOperationException.class,
                () -> customer.getAccounts().add(null));
    }
}