# Banking-System-Testing-DEPI

A Java-based Banking System application featuring a **109-test JUnit 5 suite**, **JaCoCo code coverage**, and a **5-phase SQL Server database script**, built as the **DEPI (Digital Egypt Pioneers Initiative) Software Testing Track** graduation project.








---

## Table of Contents

- [Features](#features)
- [Project Structure](#project-structure)
- [Tech Stack](#tech-stack)
- [Getting Started](#getting-started)
- [Running Tests & Coverage](#running-tests--coverage)
- [Test Suite Breakdown](#test-suite-breakdown)
- [SQL Server Database Script](#sql-server-database-script)
- [License](#license)

---

## Features

### Core Banking Application (Java CLI)
- **Customer Management**: Auto-generated customer IDs (`C00001`, `C00002`, ...) with validation for non-empty names and emails.
- **Account Types**:
  - **Checking Account (`Account_Checking`)**: Standard account with zero interest (`0.00`).
  - **Savings Account (`Account_Savings`)**: Earns interest with a default rate of **2%** (`0.02`) or a custom non-negative rate.
- **Account Lifecycle**: Supports `ACTIVE`, `FROZEN`, and `CLOSED` states (`freeze()`, `activate()`, `close()`), blocking transactions on non-active accounts and preventing reactivation of closed accounts.
- **Transactions & Precision**:
  - Monetary calculations use `BigDecimal` rounded to 2 decimal places (`RoundingMode.HALF_UP`).
  - Automatic transaction logging (`T000001`, ...) with `LocalDateTime` timestamps, types (`DEPOSIT`, `WITHDRAWAL`, `TRANSFER_IN`, `TRANSFER_OUT`, `INTEREST`), and statuses (`COMPLETED`, `FAILED` — including failed withdrawal attempts due to insufficient balance).
- **Interactive Console Menu**: 9-option CLI (`BankingSystem.java`) for creating customers, opening accounts, depositing, withdrawing, checking balances/estimated interest, and viewing transaction histories or account summaries.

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
│           └── AccountCheckingTest.java     # 4 unit tests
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
| **Testing Framework** | JUnit Jupiter `5.11.4` + Maven Surefire `3.5.2` |
| **Code Coverage** | JaCoCo `0.8.15` (Java 26 compatible) |
| **Database** | Microsoft SQL Server (SSMS / T-SQL) |

---

## Getting Started

### Prerequisites
- **JDK 26** (must match `<maven.compiler.release>26</maven.compiler.release>` in `pom.xml`)
- **Apache Maven 3.x**
- **SQL Server & SSMS** (optional, for running the database script)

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

Run the full JUnit 5 test suite:

```bash
cd BankingSystem
mvn test
```

Generate the JaCoCo code coverage report:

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

All **109 unit tests** pass (`0` failures, `0` errors, `0` skipped):

| Test Class | Tests | Focus Area |
| :--- | :---: | :--- |
| `AccountTest` | 36 | Deposits, withdrawals, validation, account lifecycle (`ACTIVE`/`FROZEN`/`CLOSED`), transaction recording |
| `BankTest` | 26 | Customer creation, account opening, ID generation, lookups, deposits/withdrawals |
| `CustomerTest` | 15 | Customer validation, account association, unmodifiable collections |
| `TransactionTest` | 15 | Transaction IDs, `BigDecimal` scaling, timestamps, null/invalid input handling |
| `AccountSavingsTest` | 13 | Default/custom interest rates, interest calculation, negative rate validation |
| `AccountCheckingTest` | 4 | Checking account type and zero-interest behavior |
| **Total** | **109** | **Full domain & edge-case coverage** |

---

## SQL Server Database Script

`Data Base/SQLQuery1.sql` mirrors the Java domain model (`Customers`, `Accounts`, `Transactions`) in **5 sequential phases** designed for SQL Server Management Studio (SSMS):

1. **Phase 1 — DDL**: Creates `BankingSystem`, defines tables with `PRIMARY KEY`, `FOREIGN KEY`, and `CHECK` constraints, demonstrates `ALTER TABLE`, and includes a `TempBranch` `DROP TABLE` demo.
2. **Phase 2 — DCL**: Creates server logins and database users (`teller_user`, `auditor_user`) and demonstrates `GRANT`, `DENY`, and `REVOKE`.
3. **Phase 3 — DML**: Inserts sample customers, accounts, and transactions, followed by `UPDATE` and `DELETE` operations.
4. **Phase 4 — DQL**: Demonstrates `SELECT`, `WHERE`, `DISTINCT`, `ORDER BY`, `LIKE`, `BETWEEN`, and `IN`.
5. **Phase 5 — Advanced Queries**: Covers `INNER JOIN`, `LEFT JOIN`, `RIGHT JOIN`, `GROUP BY` with aggregate functions (`COUNT`, `SUM`, `AVG`, `MIN`, `MAX`), `HAVING`, and single/multi-level subqueries.

---

## License


This project is licensed under the MIT License — see the LICENSE file for details.

Copyright (c) 2026 Mostafa Ahmed, Abdelrahman Thabet Mehany, Asmaa Adel
