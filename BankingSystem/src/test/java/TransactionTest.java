
/**
 *
 * @author compu magic
 */

import com.mycompany.bankingsystem.Transaction;
import com.mycompany.bankingsystem.enum_TransactionStatus;
import com.mycompany.bankingsystem.enum_TransactionType;
import java.math.BigDecimal;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

public class TransactionTest {

    private Transaction newTransaction() {
        return new Transaction("A000001", new BigDecimal("100"),
                enum_TransactionType.DEPOSIT,
                enum_TransactionStatus.COMPLETED, "Test deposit");
    }

    // ---------- Positive tests ----------

    @Test
    public void testValidTransaction() {
        // Act
        Transaction t = newTransaction();

        // Assert
        assertEquals("A000001", t.getAccountNumber());
        assertEquals(new BigDecimal("100.00"), t.getAmount());
        assertEquals(enum_TransactionType.DEPOSIT, t.getType());
        assertEquals(enum_TransactionStatus.COMPLETED, t.getStatus());
        assertEquals("Test deposit", t.getDescription());
        assertNotNull(t.getTimestamp());
    }

    @Test
    public void testTransactionIdFormat() {
        Transaction t = newTransaction();

        // T + 6 digits, example: T000001
        assertTrue(t.getTransactionId().matches("T\\d{6}"));
    }

    @Test
    public void testTransactionIdsAreUniqueAndIncreasing() {
        Transaction first = newTransaction();
        Transaction second = newTransaction();

        long firstNumber = Long.parseLong(first.getTransactionId().substring(1));
        long secondNumber = Long.parseLong(second.getTransactionId().substring(1));

        assertNotEquals(first.getTransactionId(), second.getTransactionId());
        assertEquals(firstNumber + 1, secondNumber);
    }

    @Test
    public void testAmountIsRoundedToTwoDecimals() {
        Transaction t = new Transaction("A000001", new BigDecimal("10.005"),
                enum_TransactionType.DEPOSIT,
                enum_TransactionStatus.COMPLETED, "Rounding");

        assertEquals(new BigDecimal("10.01"), t.getAmount());   // HALF_UP
    }

    @Test
    public void testNullDescriptionBecomesEmptyString() {
        Transaction t = new Transaction("A000001", new BigDecimal("5"),
                enum_TransactionType.INTEREST,
                enum_TransactionStatus.COMPLETED, null);

        assertEquals("", t.getDescription());
    }

    @Test
    public void testToString() {
        String result = newTransaction().toString();

        assertTrue(result.contains("DEPOSIT"));
        assertTrue(result.contains("100.00"));
        assertTrue(result.contains("COMPLETED"));
        assertTrue(result.contains("Test deposit"));
    }

    // ---------- Negative / exception tests ----------

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"   "})
    public void testInvalidAccountNumber(String accountNumber) {
        assertThrows(IllegalArgumentException.class, () ->
                new Transaction(accountNumber, new BigDecimal("100"),
                        enum_TransactionType.DEPOSIT,
                        enum_TransactionStatus.COMPLETED, "x"));
    }

    @ParameterizedTest
    @ValueSource(strings = {"0", "-5", "-0.01"})
    public void testInvalidAmount(String amount) {
        assertThrows(IllegalArgumentException.class, () ->
                new Transaction("A000001", new BigDecimal(amount),
                        enum_TransactionType.DEPOSIT,
                        enum_TransactionStatus.COMPLETED, "x"));
    }

    @Test
    public void testNullAmount() {
        assertThrows(IllegalArgumentException.class, () ->
                new Transaction("A000001", null,
                        enum_TransactionType.DEPOSIT,
                        enum_TransactionStatus.COMPLETED, "x"));
    }

    @Test
    public void testNullType() {
        assertThrows(IllegalArgumentException.class, () ->
                new Transaction("A000001", new BigDecimal("100"),
                        null, enum_TransactionStatus.COMPLETED, "x"));
    }

    @Test
    public void testNullStatus() {
        assertThrows(IllegalArgumentException.class, () ->
                new Transaction("A000001", new BigDecimal("100"),
                        enum_TransactionType.DEPOSIT, null, "x"));
    }
}