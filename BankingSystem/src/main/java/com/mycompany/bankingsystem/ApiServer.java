package com.mycompany.bankingsystem;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.io.OutputStream;
import java.math.BigDecimal;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Thin REST layer over the existing Bank / Account / Customer classes.
 * Uses only the JDK built-in HttpServer (no external dependencies).
 *
 * Run:  mvn compile exec:java -Dexec.mainClass=com.mycompany.bankingsystem.ApiServer
 * Port: 8080 (override with first argument or -Dport=9090)
 */
public class ApiServer {

    private final Bank bank = new Bank();
    private final Object lock = new Object(); // Bank is not thread-safe

    public static void main(String[] args) throws IOException {
        int port = Integer.getInteger("port", 8080);
        if (args.length > 0) {
            port = Integer.parseInt(args[0]);
        }
        new ApiServer().start(port);
    }

    public void start(int port) throws IOException {
        HttpServer server = HttpServer.create(new InetSocketAddress(port), 0);
        server.createContext("/api", this::handle);
        server.start();
        System.out.println("Banking API running on http://localhost:" + port + "/api");
    }

    // ------------------------------------------------------------------
    // Routing
    // ------------------------------------------------------------------
    private void handle(HttpExchange ex) throws IOException {
        int status;
        String body;
        try {
            String method = ex.getRequestMethod();
            String path = ex.getRequestURI().getPath();
            String[] p = path.replaceAll("^/+|/+$", "").split("/");
            // p[0] == "api"
            Map<String, Object> in = Map.of();
            if (method.equals("POST") || method.equals("PATCH") || method.equals("PUT")) {
                in = parseJson(new String(ex.getRequestBody().readAllBytes(), StandardCharsets.UTF_8));
            }

            Object result;
            int okStatus = 200;
            synchronized (lock) {
                if (p.length == 2 && p[1].equals("health") && method.equals("GET")) {
                    result = obj("status", "UP");

                } else if (p.length == 2 && p[1].equals("customers")) {
                    if (method.equals("POST")) {
                        Customer c = bank.createCustomer(str(in, "name"), str(in, "email"));
                        result = customerJson(c);
                        okStatus = 201;
                    } else if (method.equals("GET")) {
                        List<Object> l = new ArrayList<>();
                        for (Customer c : bank.getAllCustomers()) l.add(customerJson(c));
                        result = l;
                    } else throw new MethodNotAllowed();

                } else if (p.length == 3 && p[1].equals("customers")) {
                    if (!method.equals("GET")) throw new MethodNotAllowed();
                    result = customerJson(bank.getCustomer(p[2]));

                } else if (p.length == 4 && p[1].equals("customers") && p[3].equals("accounts")) {
                    if (!method.equals("POST")) throw new MethodNotAllowed();
                    enum_AccountType type = parseType(str(in, "type"));
                    BigDecimal dep = in.containsKey("initialDeposit") && in.get("initialDeposit") != null
                            ? amount(in, "initialDeposit") : BigDecimal.ZERO;
                    Account a = bank.openAccount(p[2], type, dep);
                    result = accountJson(a);
                    okStatus = 201;

                } else if (p.length == 2 && p[1].equals("accounts")) {
                    if (!method.equals("GET")) throw new MethodNotAllowed();
                    List<Object> l = new ArrayList<>();
                    for (Account a : bank.getAllAccounts()) l.add(accountJson(a));
                    result = l;

                } else if (p.length == 3 && p[1].equals("accounts")) {
                    if (!method.equals("GET")) throw new MethodNotAllowed();
                    result = accountJson(bank.getAccount(p[2]));

                } else if (p.length == 4 && p[1].equals("accounts")) {
                    Account a = bank.getAccount(p[2]);
                    switch (p[3]) {
                        case "balance" -> {
                            if (!method.equals("GET")) throw new MethodNotAllowed();
                            Map<String, Object> m = obj("accountNumber", a.getAccountNumber());
                            m.put("accountType", a.getAccountType().name());
                            m.put("status", a.getStatus().name());
                            m.put("balance", a.getBalance());
                            if (a.getAccountType() == enum_AccountType.SAVINGS) {
                                m.put("estimatedInterest", a.calculateInterest());
                            }
                            result = m;
                        }
                        case "deposit" -> {
                            if (!method.equals("POST")) throw new MethodNotAllowed();
                            a.deposit(amount(in, "amount"));
                            result = accountJson(a);
                        }
                        case "withdraw" -> {
                            if (!method.equals("POST")) throw new MethodNotAllowed();
                            a.withdraw(amount(in, "amount"));
                            result = accountJson(a);
                        }
                        case "transactions" -> {
                            if (!method.equals("GET")) throw new MethodNotAllowed();
                            List<Object> l = new ArrayList<>();
                            for (Transaction t : a.getTransactionHistory()) l.add(txJson(t));
                            result = l;
                        }
                        case "status" -> {
                            if (!method.equals("PATCH")) throw new MethodNotAllowed();
                            String s = str(in, "status").trim().toUpperCase();
                            switch (s) {
                                case "FROZEN" -> a.freeze();
                                case "ACTIVE" -> a.activate();
                                case "CLOSED" -> a.close();
                                default -> throw new IllegalArgumentException(
                                        "Status must be ACTIVE, FROZEN or CLOSED.");
                            }
                            result = accountJson(a);
                        }
                        default -> throw new NotFound("Resource not found: " + path);
                    }
                } else {
                    throw new NotFound("Resource not found: " + path);
                }
            }
            status = okStatus;
            body = toJson(result);

        } catch (MethodNotAllowed e) {
            status = 405;
            body = toJson(obj("error", "Method not allowed"));
        } catch (NotFound e) {
            status = 404;
            body = toJson(obj("error", e.getMessage()));
        } catch (IllegalArgumentException e) {
            String m = String.valueOf(e.getMessage());
            status = m.contains("not found") ? 404 : 400;
            body = toJson(obj("error", m));
        } catch (IllegalStateException e) {
            status = 409;
            body = toJson(obj("error", e.getMessage()));
        } catch (Exception e) {
            status = 500;
            body = toJson(obj("error", "Internal error: " + e));
        }

        byte[] bytes = body.getBytes(StandardCharsets.UTF_8);
        ex.getResponseHeaders().set("Content-Type", "application/json; charset=utf-8");
        ex.sendResponseHeaders(status, bytes.length);
        try (OutputStream os = ex.getResponseBody()) {
            os.write(bytes);
        }
    }

    private static class MethodNotAllowed extends RuntimeException { }

    private static class NotFound extends RuntimeException {
        NotFound(String m) { super(m); }
    }

    // ------------------------------------------------------------------
    // JSON views of the domain objects
    // ------------------------------------------------------------------
    private static Map<String, Object> customerJson(Customer c) {
        Map<String, Object> m = obj("customerId", c.getCustomerId());
        m.put("name", c.getName());
        m.put("email", c.getEmail());
        List<Object> accs = new ArrayList<>();
        for (Account a : c.getAccounts()) accs.add(a.getAccountNumber());
        m.put("accounts", accs);
        return m;
    }

    private static Map<String, Object> accountJson(Account a) {
        Map<String, Object> m = obj("accountNumber", a.getAccountNumber());
        m.put("accountType", a.getAccountType().name());
        m.put("customerId", a.getOwner().getCustomerId());
        m.put("ownerName", a.getOwner().getName());
        m.put("balance", a.getBalance());
        m.put("status", a.getStatus().name());
        return m;
    }

    private static Map<String, Object> txJson(Transaction t) {
        Map<String, Object> m = obj("transactionId", t.getTransactionId());
        m.put("accountNumber", t.getAccountNumber());
        m.put("type", t.getType().name());
        m.put("amount", t.getAmount());
        m.put("status", t.getStatus().name());
        m.put("timestamp", t.getTimestamp().toString());
        m.put("description", t.getDescription());
        return m;
    }

    private static Map<String, Object> obj(String k, Object v) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put(k, v);
        return m;
    }

    // ------------------------------------------------------------------
    // Input helpers
    // ------------------------------------------------------------------
    private static String str(Map<String, Object> in, String key) {
        Object v = in.get(key);
        if (v == null) throw new IllegalArgumentException("Field '" + key + "' is required.");
        if (!(v instanceof String)) throw new IllegalArgumentException("Field '" + key + "' must be a string.");
        return (String) v;
    }

    private static BigDecimal amount(Map<String, Object> in, String key) {
        Object v = in.get(key);
        if (v == null) throw new IllegalArgumentException("Field '" + key + "' is required.");
        if (v instanceof BigDecimal) return (BigDecimal) v;
        throw new IllegalArgumentException("Field '" + key + "' must be a number.");
    }

    private static enum_AccountType parseType(String s) {
        try {
            return enum_AccountType.valueOf(s.trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Account type must be CHECKING or SAVINGS.");
        }
    }

    // ------------------------------------------------------------------
    // Minimal JSON reader (flat objects) and writer
    // ------------------------------------------------------------------
    private static Map<String, Object> parseJson(String s) {
        if (s == null || s.isBlank()) return new LinkedHashMap<>();
        int[] i = {0};
        skip(s, i);
        if (i[0] >= s.length() || s.charAt(i[0]) != '{') throw new IllegalArgumentException("Invalid JSON body.");
        i[0]++;
        Map<String, Object> m = new LinkedHashMap<>();
        skip(s, i);
        if (peek(s, i) == '}') { i[0]++; return m; }
        while (true) {
            skip(s, i);
            if (peek(s, i) != '"') throw new IllegalArgumentException("Invalid JSON body.");
            String k = readString(s, i);
            skip(s, i);
            if (peek(s, i) != ':') throw new IllegalArgumentException("Invalid JSON body.");
            i[0]++;
            skip(s, i);
            m.put(k, readValue(s, i));
            skip(s, i);
            char c = peek(s, i);
            i[0]++;
            if (c == '}') break;
            if (c != ',') throw new IllegalArgumentException("Invalid JSON body.");
        }
        skip(s, i);
        if (i[0] < s.length()) throw new IllegalArgumentException("Invalid JSON body.");
        return m;
    }

    private static char peek(String s, int[] i) {
        if (i[0] >= s.length()) throw new IllegalArgumentException("Invalid JSON body.");
        return s.charAt(i[0]);
    }

    private static void skip(String s, int[] i) {
        while (i[0] < s.length() && Character.isWhitespace(s.charAt(i[0]))) i[0]++;
    }

    private static Object readValue(String s, int[] i) {
        char c = peek(s, i);
        if (c == '"') return readString(s, i);
        if (s.startsWith("null", i[0])) { i[0] += 4; return null; }
        if (s.startsWith("true", i[0])) { i[0] += 4; return Boolean.TRUE; }
        if (s.startsWith("false", i[0])) { i[0] += 5; return Boolean.FALSE; }
        int st = i[0];
        while (i[0] < s.length() && "+-.eE0123456789".indexOf(s.charAt(i[0])) >= 0) i[0]++;
        if (st == i[0]) throw new IllegalArgumentException("Invalid JSON body.");
        try {
            return new BigDecimal(s.substring(st, i[0]));
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Invalid JSON body.");
        }
    }

    private static String readString(String s, int[] i) {
        StringBuilder sb = new StringBuilder();
        i[0]++; // opening quote
        while (true) {
            char c = peek(s, i);
            i[0]++;
            if (c == '"') break;
            if (c == '\\') {
                char e = peek(s, i);
                i[0]++;
                switch (e) {
                    case 'n' -> sb.append('\n');
                    case 't' -> sb.append('\t');
                    case 'r' -> sb.append('\r');
                    case 'b' -> sb.append('\b');
                    case 'f' -> sb.append('\f');
                    case 'u' -> {
                        if (i[0] + 4 > s.length()) throw new IllegalArgumentException("Invalid JSON body.");
                        sb.append((char) Integer.parseInt(s.substring(i[0], i[0] + 4), 16));
                        i[0] += 4;
                    }
                    default -> sb.append(e);
                }
            } else {
                sb.append(c);
            }
        }
        return sb.toString();
    }

    private static String toJson(Object o) {
        StringBuilder sb = new StringBuilder();
        write(sb, o);
        return sb.toString();
    }

    @SuppressWarnings("unchecked")
    private static void write(StringBuilder sb, Object o) {
        if (o == null) {
            sb.append("null");
        } else if (o instanceof BigDecimal) {
            sb.append(((BigDecimal) o).toPlainString());
        } else if (o instanceof Number || o instanceof Boolean) {
            sb.append(o);
        } else if (o instanceof Map) {
            sb.append('{');
            boolean first = true;
            for (Map.Entry<String, Object> e : ((Map<String, Object>) o).entrySet()) {
                if (!first) sb.append(',');
                first = false;
                quote(sb, e.getKey());
                sb.append(':');
                write(sb, e.getValue());
            }
            sb.append('}');
        } else if (o instanceof List) {
            sb.append('[');
            boolean first = true;
            for (Object x : (List<Object>) o) {
                if (!first) sb.append(',');
                first = false;
                write(sb, x);
            }
            sb.append(']');
        } else {
            quote(sb, o.toString());
        }
    }

    private static void quote(StringBuilder sb, String s) {
        sb.append('"');
        for (char c : s.toCharArray()) {
            switch (c) {
                case '"' -> sb.append("\\\"");
                case '\\' -> sb.append("\\\\");
                case '\n' -> sb.append("\\n");
                case '\r' -> sb.append("\\r");
                case '\t' -> sb.append("\\t");
                default -> {
                    if (c < 0x20) sb.append(String.format("\\u%04x", (int) c));
                    else sb.append(c);
                }
            }
        }
        sb.append('"');
    }
}
