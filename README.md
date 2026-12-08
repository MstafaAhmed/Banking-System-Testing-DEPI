# Banking-System-Testing-DEPI

A Java-based Banking System application featuring **115 passing JUnit 5 & Selenium 4 tests**, a **REST API layer (`ApiServer.java`) with a Postman/Newman suite**, **JaCoCo code coverage**, and a **5-phase SQL Server database script**, built as the **DEPI (Digital Egypt Pioneers Initiative) Software Development Track — Software Testing Specialisation** graduation project.










---

## Table of Contents

- [Features](#features)
- [Project Structure](#project-structure)
- [Tech Stack](#tech-stack)
- [Getting Started](#getting-started)
- [REST API & Postman Testing](#rest-api--postman-testing)
- [Running Unit & Browser Tests](#running-unit--browser-tests)
- [SQL Server Database Script](#sql-server-database-script)
- [Team](#team)
- [License](#license)

---

## Features

- **Customer & Account Management**: Auto-generated IDs (`C00001`, `A000001`, `T000001`), Checking (`0%` interest) and Savings (`2%` default or custom interest) accounts, and strict `ACTIVE`/`FROZEN`/`CLOSED` lifecycle rules.
- **Financial Precision & Audit Trail**: `BigDecimal` `HALF_UP` two-decimal precision, `LocalDateTime` transaction logging, and `FAILED` withdrawal recording on insufficient balance.
- **Interactive CLI (`BankingSystem.java`)**: 10-option console menu for full customer, account, and transaction operations.
- **REST API Layer (`ApiServer.java`)**: Lightweight JDK `HttpServer` exposing `/api/*` endpoints over the `Bank` domain model with zero external dependencies.
- **Comprehensive QA Coverage**: 109 JUnit 5 unit tests, 6 Selenium 4 headless Chrome tests, Postman/Newman API collection, 58 Jira-ready test cases (`qa/jira_test_cases.csv`), and JaCoCo `0.8.15` coverage.

---

## Project Structure

```text
Banking-System-Testing-DEPI-main/
├── BankingSystem/                         # Maven Java 26 project
│   ├── pom.xml
│   └── src/
│       ├── main/java/com/mycompany/bankingsystem/
│       │   ├── BankingSystem.java         # Interactive 10-option CLI
│       │   ├── ApiServer.java             # JDK HttpServer REST API (/api/*)
│       │   ├── Bank.java                  # Customer & account registry
│       │   ├── Customer.java              # Customer entity & account list
│       │   ├── Account.java               # Abstract base account & lifecycle
│       │   ├── Account_Checking.java      # Checking account (0% interest)
│       │   ├── Account_Savings.java       # Savings account (2% default interest)
│       │   ├── Transaction.java           # Immutable transaction record
│       │   └── enum_*.java                # Status & type enums (4 files)
│       └── test/java/
│           ├── AccountTest.java           # 36 unit tests
│           ├── BankTest.java              # 26 unit tests
│           ├── CustomerTest.java          # 15 unit tests
│           ├── TransactionTest.java       # 15 unit tests
│           ├── AccountSavingsTest.java    # 13 unit tests
│           ├── AccountCheckingTest.java   # 4 unit tests
│           └── SeleniumBankingTest.java   # 6 end-to-end headless Chrome tests
├── api-testing/                           # Postman & Newman API test suite
│   ├── BankingSystem.postman_collection.json
│   ├── BankingSystem.local.postman_environment.json
│   └── README.md
├── database/                              # SQL Server database scripts
│   └── SQLQuery1.sql                      # 5-phase T-SQL script (DDL, DCL, DML, DQL, Joins)
├── qa/                                    # QA tracking artifacts
│   └── jira_test_cases.csv                # 58 Jira-ready test cases
├── docs/                                  # Presentation & visual deliverables
│   ├── Banking_System_Testing_DEPI.pptx
│   ├── Banking_System_Testing_DEPI_Infographic.png
│   └── presentation_script_bilingual.md
├── LICENSE                                # MIT License
└── README.md
```

---

## Tech Stack

| Component | Technology / Version |
| :--- | :--- |
| **Language** | Java 26 (`maven.compiler.release=26`) |
| **Build Tool** | Apache Maven (`com.mycompany:BankingSystem:1.0-SNAPSHOT`) |
| **Unit Testing** | JUnit Jupiter `5.11.4` + Maven Surefire `3.5.2` |
| **Browser Testing** | Selenium WebDriver `4` (`selenium-java`, headless `ChromeDriver`) |
| **API Testing** | JDK `HttpServer` (`ApiServer.java`) + Postman / Newman |
| **Code Coverage** | JaCoCo `0.8.15` (Java 26 compatible) |
| **Database** | Microsoft SQL Server (SSMS / T-SQL) |

---

## Getting Started

### Prerequisites
- **JDK 26** (must match `<maven.compiler.release>26</maven.compiler.release>` in `pom.xml`)
- **Apache Maven 3.x**
- **Google Chrome / Chromium** (required by `SeleniumBankingTest`)
- **Postman** or **Newman** (for API testing)
- **SQL Server & SSMS** (optional, for `database/SQLQuery1.sql`)

### Run the Console CLI
```bash
cd BankingSystem
mvn compile exec:java -Dexec.mainClass="com.mycompany.bankingsystem.BankingSystem"
```

---

## REST API & Postman Testing

Start the REST server (runs at `http://localhost:8080/api`, override port with `-Dport=9090`):
```bash
cd BankingSystem
mvn compile exec:java -Dexec.mainClass="com.mycompany.bankingsystem.ApiServer"
```

Import `api-testing/BankingSystem.postman_collection.json` and `api-testing/BankingSystem.local.postman_environment.json` into Postman, or run via Newman:
```bash
newman run api-testing/BankingSystem.postman_collection.json -e api-testing/BankingSystem.local.postman_environment.json
```

| Method | Endpoint | Purpose |
| :--- | :--- | :--- |
| `GET` | `/api/health` | Health check |
| `POST` / `GET` | `/api/customers` | Create / list customers |
| `GET` | `/api/customers/{id}` | Get customer details |
| `POST` | `/api/customers/{id}/accounts` | Open `CHECKING` / `SAVINGS` account |
| `GET` | `/api/accounts`, `/api/accounts/{no}` | List / get account |
| `GET` | `/api/accounts/{no}/balance` | Balance (+ estimated interest for savings) |
| `POST` | `/api/accounts/{no}/deposit`, `/withdraw` | Deposit / withdraw funds |
| `GET` | `/api/accounts/{no}/transactions` | Transaction history |
| `PATCH` | `/api/accounts/{no}/status` | Update status (`FROZEN` / `ACTIVE` / `CLOSED`) |

---

## Running Unit & Browser Tests

Run all **115 tests** (109 JUnit 5 unit tests + 6 Selenium 4 browser tests):
```bash
cd BankingSystem
mvn clean test
```

Generate the **JaCoCo code coverage report** (`BankingSystem/target/site/jacoco/index.html`):
```bash
cd BankingSystem
mvn verify
```

| Test Class | Tests | Time (s) | Focus Area |
| :--- | :---: | :---: | :--- |
| `AccountTest` | 36 | 0.110 | Deposits, withdrawals, rounding, lifecycle states |
| `BankTest` | 26 | 0.078 | Customer/account IDs, registry lookups, end-to-end flow |
| `CustomerTest` | 15 | 0.053 | Trimming, null/blank validation, unmodifiable lists |
| `TransactionTest` | 15 | 0.037 | `T`-ID sequence, `HALF_UP` scaling, enum validation |
| `AccountSavingsTest` | 13 | 0.034 | Default `2%` rate, custom rates, negative rejection |
| `SeleniumBankingTest` | 6 | 5.381 | End-to-end headless Chrome UI tests |
| `AccountCheckingTest` | 4 | 0.122 | `CHECKING` type and zero-interest guarantee |
| **Total** | **115** | **5.815** | **Full unit + browser UI coverage** |

---

## SQL Server Database Script

`database/SQLQuery1.sql` mirrors the Java domain model (`Customers`, `Accounts`, `Transactions`) in **5 sequential phases** for SSMS:
1. **Phase 1 — DDL**: Creates `BankingSystem`, tables, `PRIMARY KEY`, `FOREIGN KEY`, `CHECK` constraints, and `ALTER`/`DROP` demos.
2. **Phase 2 — DCL**: Configures `teller_user` and `auditor_user` with `GRANT`, `DENY`, and `REVOKE`.
3. **Phase 3 — DML**: Inserts sample records and demonstrates `UPDATE` and `DELETE`.
4. **Phase 4 — DQL**: Queries with `SELECT`, `WHERE`, `DISTINCT`, `ORDER BY`, `LIKE`, `BETWEEN`, and `IN`.
5. **Phase 5 — Advanced Queries**: `INNER`/`LEFT`/`RIGHT JOIN`, `GROUP BY`, `HAVING`, and 3-level nested subqueries.

---

## Team

- **Mostafa Ahmed**
- **Abdelrahman Thabet Mehany**
- **Asmaa Adel**

---

## License

This project is licensed under the **MIT License** — see the [LICENSE](https://www.google.com/search?q=LICENSE) file for details.  
Copyright (c) 2026 Mostafa Ahmed, Abdelrahman Thabet Mehany, Asmaa Adel.
