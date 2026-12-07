import com.mycompany.bankingsystem.*;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import org.junit.jupiter.api.*;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.io.IOException;
import java.io.OutputStream;
import java.math.BigDecimal;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.HashMap;
import java.util.Map;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Self-contained Selenium 4 + JUnit 5 Web UI Test Suite for Banking-System-Testing-DEPI.
 * Starts an embedded JDK HttpServer backed by your real Bank.java domain model.
 */
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class SeleniumBankingTest {

    private static HttpServer server;
    private static String baseUrl;
    private static Bank bank;

    private WebDriver driver;
    private WebDriverWait wait;

    @BeforeAll
    static void startServer() throws IOException {
        bank = new Bank();
        server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        int port = server.getAddress().getPort();
        baseUrl = "http://127.0.0.1:" + port;

        server.createContext("/", exchange -> {
            byte[] bytes = HTML_UI.getBytes(StandardCharsets.UTF_8);
            exchange.getResponseHeaders().set("Content-Type", "text/html; charset=UTF-8");
            exchange.sendResponseHeaders(200, bytes.length);
            try (OutputStream os = exchange.getResponseBody()) {
                os.write(bytes);
            }
        });

        server.createContext("/api/customer", exchange -> handleApi(exchange, params -> {
            Customer c = bank.createCustomer(params.get("name"), params.get("email"));
            return "{\"message\":\"Customer created successfully!\",\"customerId\":\""
                    + escapeJson(c.getCustomerId()) + "\"}";
        }));

        server.createContext("/api/account", exchange -> handleApi(exchange, params -> {
            enum_AccountType type = enum_AccountType.valueOf(params.get("type"));
            BigDecimal deposit = new BigDecimal(params.get("initialDeposit"));
            Account a = bank.openAccount(params.get("customerId"), type, deposit);
            return "{\"message\":\"" + type + " account opened successfully!\",\"accountNumber\":\""
                    + escapeJson(a.getAccountNumber()) + "\",\"balance\":\""
                    + a.getBalance().toPlainString() + "\"}";
        }));

        server.createContext("/api/deposit", exchange -> handleApi(exchange, params -> {
            String acc = params.get("accountNumber");
            bank.deposit(acc, new BigDecimal(params.get("amount")));
            return "{\"message\":\"Deposit completed successfully!\",\"balance\":\""
                    + bank.getAccount(acc).getBalance().toPlainString() + "\"}";
        }));

        server.createContext("/api/withdraw", exchange -> handleApi(exchange, params -> {
            String acc = params.get("accountNumber");
            bank.withdraw(acc, new BigDecimal(params.get("amount")));
            return "{\"message\":\"Withdrawal completed successfully!\",\"balance\":\""
                    + bank.getAccount(acc).getBalance().toPlainString() + "\"}";
        }));

        server.createContext("/api/history", exchange -> handleApi(exchange, params -> {
            Account a = bank.getAccount(params.get("accountNumber"));
            String rows = a.getTransactionHistory().stream()
                    .map(Transaction::toString)
                    .map(SeleniumBankingTest::escapeJson)
                    .collect(Collectors.joining("\\n"));
            return "{\"history\":\"" + rows + "\"}";
        }));

        server.start();
    }

    @AfterAll
    static void stopServer() {
        if (server != null) {
            server.stop(0);
        }
    }

    @BeforeEach
    void setUp() {
        ChromeOptions options = new ChromeOptions();
        options.addArguments("--headless=new", "--no-sandbox", "--disable-dev-shm-usage");
        driver = new ChromeDriver(options);
        wait = new WebDriverWait(driver, Duration.ofSeconds(10));
        driver.get(baseUrl);
    }

    @AfterEach
    void tearDown() {
        if (driver != null) {
            driver.quit();
        }
    }

    @Test
    @Order(1)
    @DisplayName("TC-SEL-01: Create New Customer generates C-prefixed ID")
    void testCreateCustomer() {
        driver.findElement(By.id("customerName")).sendKeys("Mostafa Ahmed");
        driver.findElement(By.id("customerEmail")).sendKeys("mostafa@example.com");
        driver.findElement(By.id("createCustomerBtn")).click();

        WebElement message = wait.until(
                ExpectedConditions.visibilityOfElementLocated(By.id("statusMessage")));
        assertTrue(message.getText().contains("Customer created successfully"));

        String customerId = driver.findElement(By.id("generatedCustomerId")).getText().trim();
        assertTrue(customerId.matches("C\\d{5}"), "Expected ID format C00001, got: " + customerId);
    }

    @Test
    @Order(2)
    @DisplayName("TC-SEL-02: Create Customer rejects blank name or email")
    void testCreateCustomerValidation() {
        driver.findElement(By.id("customerName")).sendKeys("   ");
        driver.findElement(By.id("customerEmail")).sendKeys("mostafa@example.com");
        driver.findElement(By.id("createCustomerBtn")).click();

        WebElement error = wait.until(
                ExpectedConditions.visibilityOfElementLocated(By.id("errorMessage")));
        assertTrue(error.getText().contains("Name cannot be empty"));
    }

    @Test
    @Order(3)
    @DisplayName("TC-SEL-03: Open Savings Account with initial deposit")
    void testOpenSavingsAccount() {
        driver.findElement(By.id("accountCustomerId")).sendKeys("C00001");
        new Select(driver.findElement(By.id("accountType"))).selectByValue("SAVINGS");
        driver.findElement(By.id("initialDeposit")).sendKeys("5000");
        driver.findElement(By.id("openAccountBtn")).click();

        WebElement message = wait.until(
                ExpectedConditions.visibilityOfElementLocated(By.id("statusMessage")));
        assertTrue(message.getText().contains("SAVINGS account opened successfully"));

        String accountNumber = driver.findElement(By.id("generatedAccountNumber")).getText().trim();
        assertTrue(accountNumber.matches("A\\d{6}"), "Expected A000001 format, got: " + accountNumber);
        assertEquals("5000.00", driver.findElement(By.id("currentBalance")).getText().trim());
    }

    @Test
    @Order(4)
    @DisplayName("TC-SEL-04: Deposit Money updates account balance")
    void testDepositMoney() {
        driver.findElement(By.id("txAccountNumber")).sendKeys("A000001");
        driver.findElement(By.id("txAmount")).sendKeys("250.50");
        driver.findElement(By.id("depositBtn")).click();

        WebElement message = wait.until(
                ExpectedConditions.visibilityOfElementLocated(By.id("statusMessage")));
        assertTrue(message.getText().contains("Deposit completed successfully"));
        assertEquals("5250.50", driver.findElement(By.id("newBalance")).getText().trim());
    }

    @Test
    @Order(5)
    @DisplayName("TC-SEL-05: Withdraw Money updates balance and rejects overdraft")
    void testWithdrawAndInsufficientBalance() {
        driver.findElement(By.id("txAccountNumber")).sendKeys("A000001");
        driver.findElement(By.id("txAmount")).sendKeys("250.50");
        driver.findElement(By.id("withdrawBtn")).click();

        wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("statusMessage")));
        assertEquals("5000.00", driver.findElement(By.id("newBalance")).getText().trim());

        WebElement amountInput = driver.findElement(By.id("txAmount"));
        amountInput.clear();
        amountInput.sendKeys("99999.00");
        driver.findElement(By.id("withdrawBtn")).click();

        WebElement error = wait.until(
                ExpectedConditions.visibilityOfElementLocated(By.id("errorMessage")));
        assertTrue(error.getText().contains("Insufficient balance!"));
    }

    @Test
    @Order(6)
    @DisplayName("TC-SEL-06: View Transaction History displays COMPLETED and FAILED entries")
    void testTransactionHistory() {
        driver.findElement(By.id("lookupAccountNumber")).sendKeys("A000001");
        driver.findElement(By.id("viewHistoryBtn")).click();

        WebElement historyTable = wait.until(
                ExpectedConditions.visibilityOfElementLocated(By.id("transactionHistoryTable")));
        String tableText = historyTable.getText();

        assertTrue(tableText.contains("DEPOSIT"));
        assertTrue(tableText.contains("WITHDRAWAL"));
        assertTrue(tableText.contains("COMPLETED"));
        assertTrue(tableText.contains("FAILED"));
    }

    @FunctionalInterface
    private interface ApiHandler {
        String handle(Map<String, String> params);
    }

    private static void handleApi(HttpExchange exchange, ApiHandler handler) throws IOException {
        String body = new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
        String query = exchange.getRequestURI().getRawQuery();
        Map<String, String> params = parseParams(query != null ? query : body);
        int status = 200;
        String json;
        try {
            json = handler.handle(params);
        } catch (Exception ex) {
            status = 400;
            json = "{\"error\":\"" + escapeJson(String.valueOf(ex.getMessage())) + "\"}";
        }
        byte[] bytes = json.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().set("Content-Type", "application/json; charset=UTF-8");
        exchange.sendResponseHeaders(status, bytes.length);
        try (OutputStream os = exchange.getResponseBody()) {
            os.write(bytes);
        }
    }

    private static Map<String, String> parseParams(String raw) {
        Map<String, String> map = new HashMap<>();
        if (raw == null || raw.isEmpty()) return map;
        for (String pair : raw.split("&")) {
            String[] kv = pair.split("=", 2);
            String k = URLDecoder.decode(kv[0], StandardCharsets.UTF_8);
            String v = kv.length > 1 ? URLDecoder.decode(kv[1], StandardCharsets.UTF_8) : "";
            map.put(k, v);
        }
        return map;
    }

    private static String escapeJson(String s) {
        return s.replace("\\", "\\\\").replace("\"", "\\\"").replace("\n", "\\n");
    }

    private static final String HTML_UI = """
            <!DOCTYPE html>
            <html><head><meta charset="utf-8"><title>Banking System</title></head>
            <body>
              <div id="statusMessage" style="display:none;color:green;"></div>
              <div id="errorMessage" style="display:none;color:red;"></div>

              <h3>Create Customer</h3>
              <input id="customerName" placeholder="Name"><input id="customerEmail" placeholder="Email">
              <button id="createCustomerBtn" onclick="createCustomer()">Create</button>
              <span id="generatedCustomerId"></span>

              <h3>Open Account</h3>
              <input id="accountCustomerId" placeholder="Customer ID">
              <select id="accountType"><option value="CHECKING">CHECKING</option><option value="SAVINGS">SAVINGS</option></select>
              <input id="initialDeposit" placeholder="Initial Deposit">
              <button id="openAccountBtn" onclick="openAccount()">Open</button>
              <span id="generatedAccountNumber"></span> <span id="currentBalance"></span>

              <h3>Transactions</h3>
              <input id="txAccountNumber" placeholder="Account Number"><input id="txAmount" placeholder="Amount">
              <button id="depositBtn" onclick="doTx('deposit')">Deposit</button>
              <button id="withdrawBtn" onclick="doTx('withdraw')">Withdraw</button>
              <span id="newBalance"></span>

              <h3>History</h3>
              <input id="lookupAccountNumber" placeholder="Account Number">
              <button id="viewHistoryBtn" onclick="loadHistory()">View History</button>
              <pre id="transactionHistoryTable" style="display:none;"></pre>

              <script>
                function showStatus(msg) {
                  document.getElementById('errorMessage').style.display = 'none';
                  const el = document.getElementById('statusMessage');
                  el.innerText = msg; el.style.display = 'block';
                }
                function showError(msg) {
                  document.getElementById('statusMessage').style.display = 'none';
                  const el = document.getElementById('errorMessage');
                  el.innerText = msg; el.style.display = 'block';
                }
                async function postForm(url, data) {
                  const res = await fetch(url, { method: 'POST', body: new URLSearchParams(data) });
                  return { ok: res.ok, body: await res.json() };
                }
                async function createCustomer() {
                  const r = await postForm('/api/customer', {
                    name: document.getElementById('customerName').value,
                    email: document.getElementById('customerEmail').value
                  });
                  if (!r.ok) return showError(r.body.error);
                  document.getElementById('generatedCustomerId').innerText = r.body.customerId;
                  showStatus(r.body.message);
                }
                async function openAccount() {
                  const r = await postForm('/api/account', {
                    customerId: document.getElementById('accountCustomerId').value,
                    type: document.getElementById('accountType').value,
                    initialDeposit: document.getElementById('initialDeposit').value
                  });
                  if (!r.ok) return showError(r.body.error);
                  document.getElementById('generatedAccountNumber').innerText = r.body.accountNumber;
                  document.getElementById('currentBalance').innerText = r.body.balance;
                  showStatus(r.body.message);
                }
                async function doTx(kind) {
                  const r = await postForm('/api/' + kind, {
                    accountNumber: document.getElementById('txAccountNumber').value,
                    amount: document.getElementById('txAmount').value
                  });
                  if (!r.ok) return showError(r.body.error);
                  document.getElementById('newBalance').innerText = r.body.balance;
                  showStatus(r.body.message);
                }
                async function loadHistory() {
                  const acc = encodeURIComponent(document.getElementById('lookupAccountNumber').value);
                  const res = await fetch('/api/history?accountNumber=' + acc);
                  const body = await res.json();
                  if (!res.ok) return showError(body.error);
                  const tbl = document.getElementById('transactionHistoryTable');
                  tbl.innerText = body.history; tbl.style.display = 'block';
                }
              </script>
            </body></html>
            """;
}