# Banking-System-Testing-DEPI

A Java-based Banking System application featuring **115 passing JUnit 5 & Selenium 4 tests**, **JaCoCo code coverage**, and a **5-phase SQL Server database script**, built as the **DEPI (Digital Egypt Pioneers Initiative) Software Development Track — Software Testing Specialisation** graduation project.









---

## Table of Contents

- [Features](#features)
- [Project Structure](#project-structure)
- [Tech Stack](#tech-stack)
- [Getting Started](#getting-started)
- [Running Tests & Coverage](#running-tests--coverage)
- [Test Suite Breakdown](#test-suite-breakdown)
- [SQL Server Database Script](#sql-server-database-script)
- [Team](#team)
- [License](#license)

---

## Features

### Core Banking Application (Java CLI)
- **Customer Management**: Auto-generated customer IDs (`C00001`, `C00002`, ...) with validation for non-empty names and emails.
- **Account Types**:
  - **Checking Account (`Account_Checking`)**: Standard account earning zero interest (`0.00`).
  - **Savings Account (`Account_Savings`)**: Earns interest with a default rate of **2%** (`0.02`) or a custom non-negative rate.
- **Account Lifecycle**: Supports `ACTIVE`, `FROZEN`, and `CLOSED` states (`freeze()`, `activate()`, `close()`), blocking transactions on non-active accounts and preventing reactivation of closed accounts.
- **Transactions & Precision**:
  - Monetary calculations use `BigDecimal` rounded to 2 decimal places (`RoundingMode.HALF_UP`).
  - Automatic transaction logging (`T000001`, ...) with `LocalDateTime` timestamps, types (`DEPOSIT`, `WITHDRAWAL`, `TRANSFER_IN`, `TRANSFER_OUT`, `INTEREST`), and statuses (`COMPLETED`, `FAILED` — including failed withdrawal attempts due to insufficient balance).
- **Interactive Console Menu**: 10-option CLI (`BankingSystem.java`) for creating customers, opening accounts, depositing, withdrawing, checking balances/estimated interest, and viewing transaction histories or account summaries.

### Automated Unit & Browser Testing
- **109 JUnit 5 Unit Tests** across 6 classes covering domain logic, boundary values, rounding, exception messages, and unmodifiable collections.
- **6 Selenium 4 Browser Tests** (`SeleniumBankingTest.java`) running in headless Chrome against an embedded JDK `HttpServer` backed by `Bank.java`.

---

## Project Structure

```text
Banking-System-Testing-DEPI-main/
├── BankingSystem/
│   ├── pom.xml
│   └── src/
│       ├── main/java/com/mycompany/bankingsystem/
│       │   ├── BankingSystem.java           # CLI entry point & menu loop
│       │   ├── Bank.java                    # Customer & account registry/operations
│       │   ├── Customer.java                # Customer entity & account list
│       │   ├── Account.java                 # Abstract base account & transaction logic
│       │   ├── Account_Checking.java        # Checking account implementation
│       │   ├── Account_Savings.java         # Savings account & interest calculation
│       │   ├── Transaction.java             # Immutable transaction record
│       │   ├── enum_AccountStatus.java      # ACTIVE, FROZEN, CLOSED
│       │   ├── enum_AccountType.java        # SAVINGS, CHECKING
│       │   ├── enum_TransactionStatus.java  # COMPLETED, FAILED
│       │   └── enum_TransactionType.java    # DEPOSIT, WITHDRAWAL, TRANSFER_IN, TRANSFER_OUT, INTEREST
│       └── test/java/
│           ├── AccountTest.java             # 36 unit tests
│           ├── BankTest.java                # 26 unit tests
│           ├── CustomerTest.java            # 15 unit tests
│           ├── TransactionTest.java         # 15 unit tests
│           ├── AccountSavingsTest.java      # 13 unit tests
│           ├── AccountCheckingTest.java     # 4 unit tests
│           └── SeleniumBankingTest.java     # 6 end-to-end headless Chrome tests
├── Data Base/
│   └── SQLQuery1.sql                        # 5-phase SQL Server script (DDL, DCL, DML, DQL, Joins/Subqueries)
├── LICENSE                                  # MIT License
└── README.md
```

---

## Tech Stack

| Component | Technology / Version |
| :--- | :--- |
| **Language** | Java 26 (`maven.compiler.release=26`) |
| **Build Tool** | Apache Maven (`com.mycompany:BankingSystem:1.0-SNAPSHOT`) |
| **Unit Testing** | JUnit Jupiter `5.11.4` + Maven Surefire `3.5.2` |
| **Browser Testing** | Selenium WebDriver `4` (`selenium-java`, headless `ChromeDriver`) + JDK `HttpServer` |
| **Code Coverage** | JaCoCo `0.8.15` (Java 26 compatible) |
| **Database** | Microsoft SQL Server (SSMS / T-SQL) |

---

## Getting Started

### Prerequisites
- **JDK 26** (must match `<maven.compiler.release>26</maven.compiler.release>` in `pom.xml`)
- **Apache Maven 3.x**
- **Google Chrome / Chromium** (required by `SeleniumBankingTest`)
- **SQL Server & SSMS** (optional, for running `Data Base/SQLQuery1.sql`)

### Build & Run the CLI Application

```bash
cd BankingSystem
mvn compile
mvn exec:java -Dexec.mainClass="com.mycompany.bankingsystem.BankingSystem"
```

### CLI Menu Options

```text
====================================
           BANKING SYSTEM
====================================
1. Create New Customer
2. Open Checking Account
3. Open Savings Account
4. Deposit Money
5. Withdraw Money
6. Check Account Balance
7. View Transaction History
8. Display Customer Information
9. Display All Accounts
0. Exit
====================================
```

---

## Running Tests & Coverage

Run the full **115-test suite** (109 unit tests + 6 Selenium browser tests):

```bash
cd BankingSystem
mvn clean test
```

Generate the **JaCoCo code coverage report**:

```bash
cd BankingSystem
mvn verify
```

After `mvn verify` completes, open the HTML coverage report at:

```text
BankingSystem/target/site/jacoco/index.html
```

---

## Test Suite Breakdown

All **115 tests** pass (`0` failures, `0` errors, `0` skipped):

| Test Class | Tests | Time (s) | Focus Area |
| :--- | :---: | :---: | :--- |
| `AccountTest` | 36 | 0.110 | Deposits, withdrawals, rounding, lifecycle states (`ACTIVE`/`FROZEN`/`CLOSED`) |
| `BankTest` | 26 | 0.078 | Customer/account ID generation, registry lookups, end-to-end flow |
| `CustomerTest` | 15 | 0.053 | Whitespace trimming, null/blank validation, unmodifiable account list |
| `TransactionTest` | 15 | 0.037 | `T`-prefixed ID sequence, `HALF_UP` scaling, enum validation |
| `AccountSavingsTest` | 13 | 0.034 | Default `2%` rate, custom rates, negative/null rate rejection |
| `SeleniumBankingTest` | 6 | 5.381 | End-to-end headless Chrome UI tests (customer, account, deposit, withdraw, history) |
| `AccountCheckingTest` | 4 | 0.122 | `CHECKING` type and zero-interest guarantee |
| **Total** | **115** | **5.815** | **Full unit + browser UI coverage** |

---

## SQL Server Database Script

`Data Base/SQLQuery1.sql` mirrors the Java domain model (`Customers`, `Accounts`, `Transactions`) in **5 sequential phases** designed for SQL Server Management Studio (SSMS):

1. **Phase 1 — DDL**: Creates `BankingSystem`, defines tables with `PRIMARY KEY`, `FOREIGN KEY`, and `CHECK` constraints, demonstrates `ALTER TABLE`, and includes a `TempBranch` `DROP TABLE` demo.
2. **Phase 2 — DCL**: Creates server logins and database users (`teller_user`, `auditor_user`) and demonstrates `GRANT`, `DENY`, and `REVOKE`.
3. **Phase 3 — DML**: Inserts sample customers, accounts, and transactions, followed by `UPDATE` and `DELETE` operations.
4. **Phase 4 — DQL**: Demonstrates `SELECT`, `WHERE`, `DISTINCT`, `ORDER BY`, `LIKE`, `BETWEEN`, and `IN`.
5. **Phase 5 — Advanced Queries**: Covers `INNER JOIN`, `LEFT JOIN`, `RIGHT JOIN`, `GROUP BY` with aggregate functions (`COUNT`, `SUM`, `AVG`, `MIN`, `MAX`), `HAVING`, and single/multi-level subqueries.

---

## Team

- **Mostafa Ahmed**
- **Abdelrahman Thabet Mehany**
- **Asmaa Adel**

---

## License

This project is licensed under the **MIT License** — see the [LICENSE](https://www.google.com/search?q=LICENSE) file for details.
Copyright (c) 2026 Mostafa Ahmed, Abdelrahman Thabet Mehany, Asmaa Adel.
