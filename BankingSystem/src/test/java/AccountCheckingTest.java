
/**
 *
 * @author compu magic
 * 
 */

import com.mycompany.bankingsystem.Account_Checking;
import com.mycompany.bankingsystem.Customer;
import com.mycompany.bankingsystem.enum_AccountType;
import java.math.BigDecimal;
import static org.junit.jupiter.api.Assertions.assertEquals;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

public class AccountCheckingTest {

    private final Customer owner =
            new Customer("C00001", "Sara Hassan", "sara@example.com");

    @Test
    public void testAccountType() {
        Account_Checking checking = new Account_Checking("A000001", owner, BigDecimal.TEN);

        assertEquals(enum_AccountType.CHECKING, checking.getAccountType());
    }

    @ParameterizedTest
    @ValueSource(strings = {"0", "100", "1000000"})
    public void testCheckingNeverEarnsInterest(String balance) {
        Account_Checking checking =
                new Account_Checking("A000001", owner, new BigDecimal(balance));

        assertEquals(new BigDecimal("0.00"), checking.calculateInterest());
    }
}