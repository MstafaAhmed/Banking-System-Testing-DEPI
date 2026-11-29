/* =====================================================================
   SIMPLE BANKING SYSTEM  -  SQL Server 
   Based on the Java project: Customer, Account (Savings/Checking), Transaction

   Run the phases in order, in SQL Server Management Studio (SSMS).
   ===================================================================== */


/* =====================================================================
   PHASE 1 - DDL (Data Definition Language)
   ===================================================================== */

-- CREATE DATABASE
CREATE DATABASE BankingSystem;
GO

USE BankingSystem;
GO

-- CREATE TABLE  (with data types, PRIMARY KEY and FOREIGN KEY)

CREATE TABLE Customers (
    CustomerID  VARCHAR(6)   NOT NULL PRIMARY KEY,      -- C00001
    Name        VARCHAR(100) NOT NULL,
    Email       VARCHAR(150) NOT NULL UNIQUE
);
GO

CREATE TABLE Accounts (
    AccountNumber VARCHAR(7)    NOT NULL PRIMARY KEY,   -- A000001
    CustomerID    VARCHAR(6)    NOT NULL,
    AccountType   VARCHAR(10)   NOT NULL,               -- SAVINGS / CHECKING
    Balance       DECIMAL(15,2) NOT NULL DEFAULT 0,
    Status        VARCHAR(10)   NOT NULL DEFAULT 'ACTIVE', -- ACTIVE / FROZEN / CLOSED
    OpenedAt      DATETIME      NOT NULL DEFAULT GETDATE(),
    CONSTRAINT FK_Accounts_Customers
        FOREIGN KEY (CustomerID) REFERENCES Customers (CustomerID)
);
GO

CREATE TABLE Transactions (
    TransactionID  VARCHAR(7)    NOT NULL PRIMARY KEY,  -- T000001
    AccountNumber  VARCHAR(7)    NOT NULL,
    Amount         DECIMAL(15,2) NOT NULL,
    Type           VARCHAR(15)   NOT NULL,   -- DEPOSIT, WITHDRAWAL, TRANSFER_IN, TRANSFER_OUT, INTEREST
    Status         VARCHAR(10)   NOT NULL,   -- COMPLETED / FAILED
    Description    VARCHAR(255)  NULL,
    CreatedAt      DATETIME      NOT NULL DEFAULT GETDATE(),
    CONSTRAINT FK_Transactions_Accounts
        FOREIGN KEY (AccountNumber) REFERENCES Accounts (AccountNumber)
);
GO

-- ALTER TABLE
ALTER TABLE Customers ADD Phone VARCHAR(20) NULL;                 -- add a column
GO
ALTER TABLE Customers ALTER COLUMN Name VARCHAR(150) NOT NULL;    -- change a column
GO
ALTER TABLE Accounts ADD CONSTRAINT CK_Accounts_Balance
    CHECK (Balance >= 0);                                         -- add a rule
GO
ALTER TABLE Accounts ADD CONSTRAINT CK_Accounts_Type
    CHECK (AccountType IN ('SAVINGS', 'CHECKING'));
GO
ALTER TABLE Accounts ADD CONSTRAINT CK_Accounts_Status
    CHECK (Status IN ('ACTIVE', 'FROZEN', 'CLOSED'));
GO
ALTER TABLE Transactions ADD CONSTRAINT CK_Transactions_Amount
    CHECK (Amount > 0);
GO
ALTER TABLE Transactions ADD CONSTRAINT CK_Transactions_Type
    CHECK (Type IN ('DEPOSIT','WITHDRAWAL','TRANSFER_IN','TRANSFER_OUT','INTEREST'));
GO
ALTER TABLE Transactions ADD CONSTRAINT CK_Transactions_Status
    CHECK (Status IN ('COMPLETED', 'FAILED'));
GO

-- DROP TABLE  (demo with a throw-away table, so the real tables stay)
CREATE TABLE TempBranch (
    BranchID   INT PRIMARY KEY,
    BranchName VARCHAR(50)
);
GO
ALTER TABLE TempBranch DROP COLUMN BranchName;   -- remove a column
GO
DROP TABLE TempBranch;                           -- remove the whole table
GO


/* =====================================================================
   PHASE 2 - DCL (Data Control Language)
   ===================================================================== */

-- CREATE LOGIN  (server level - lets someone connect to SQL Server)
USE master;
GO
CREATE LOGIN teller_login  WITH PASSWORD = 'teller@123';
CREATE LOGIN auditor_login WITH PASSWORD = 'auditor@123';
GO

-- CREATE USER  (database level - links the login to this database)
USE BankingSystem;
GO
CREATE USER teller_user  FOR LOGIN teller_login;
CREATE USER auditor_user FOR LOGIN auditor_login;
GO

-- GRANT  (give permissions)
GRANT SELECT, INSERT, UPDATE ON Accounts      TO teller_user;
GRANT SELECT, INSERT         ON Transactions  TO teller_user;
GRANT SELECT                 ON Customers     TO teller_user;
GRANT SELECT                 ON Customers     TO auditor_user;
GRANT SELECT                 ON Accounts      TO auditor_user;
GRANT SELECT                 ON Transactions  TO auditor_user;
GO

-- DENY  (block a permission - DENY always wins over GRANT)
DENY DELETE ON Accounts     TO teller_user;
DENY DELETE ON Transactions TO teller_user;
DENY INSERT, UPDATE, DELETE ON Transactions TO auditor_user;
GO

-- REVOKE  (remove a previous GRANT or DENY)
REVOKE INSERT ON Accounts FROM teller_user;           -- teller can no longer open accounts
REVOKE DELETE ON Transactions FROM teller_user;       -- removes the DENY above
GO


/* =====================================================================
   PHASE 3 - DML (Data Manipulation Language)
   ===================================================================== */

-- INSERT
INSERT INTO Customers (CustomerID, Name, Email, Phone) VALUES
    ('C00001', 'Mostafa Ahmed', 'mostafa@example.com', '0100000001'),
    ('C00002', 'Sara Hassan',   'sara@example.com',    '0100000002'),
    ('C00003', 'Omar Khaled',   'omar@example.com',    '0100000003'),
    ('C00004', 'Mona Adel',     'mona@example.com',    NULL),        -- no account yet
    ('C00005', 'Ahmed Samir',   'ahmed@example.com',   '0100000005');
GO

INSERT INTO Accounts (AccountNumber, CustomerID, AccountType, Balance, Status) VALUES
    ('A000001', 'C00001', 'CHECKING', 1179.50, 'ACTIVE'),
    ('A000002', 'C00001', 'SAVINGS',  4590.00, 'ACTIVE'),
    ('A000003', 'C00002', 'CHECKING',  750.00, 'ACTIVE'),
    ('A000004', 'C00002', 'SAVINGS',  1200.00, 'ACTIVE'),
    ('A000005', 'C00003', 'CHECKING',    0.00, 'FROZEN'),
    ('A000006', 'C00005', 'SAVINGS',   800.00, 'ACTIVE');            -- no transactions yet
GO

INSERT INTO Transactions (TransactionID, AccountNumber, Amount, Type, Status, Description) VALUES
    ('T000001', 'A000001', 1000.00, 'DEPOSIT',      'COMPLETED', 'Deposit completed'),
    ('T000002', 'A000002', 5000.00, 'DEPOSIT',      'COMPLETED', 'Deposit completed'),
    ('T000003', 'A000003',  250.00, 'DEPOSIT',      'COMPLETED', 'Deposit completed'),
    ('T000004', 'A000004', 1200.00, 'DEPOSIT',      'COMPLETED', 'Deposit completed'),
    ('T000005', 'A000001',  300.00, 'DEPOSIT',      'COMPLETED', 'Deposit completed'),
    ('T000006', 'A000001',  120.50, 'WITHDRAWAL',   'COMPLETED', 'Withdrawal completed'),
    ('T000007', 'A000003', 9000.00, 'WITHDRAWAL',   'FAILED',    'Insufficient balance'),
    ('T000008', 'A000002',  500.00, 'TRANSFER_OUT', 'COMPLETED', 'Transfer to A000003'),
    ('T000009', 'A000003',  500.00, 'TRANSFER_IN',  'COMPLETED', 'Transfer from A000002'),
    ('T000010', 'A000002',   90.00, 'INTEREST',     'COMPLETED', 'Interest applied');
GO

-- UPDATE
UPDATE Customers SET Phone = '0100000004' WHERE CustomerID = 'C00004';   -- fill in missing phone
UPDATE Accounts  SET Status = 'ACTIVE'    WHERE AccountNumber = 'A000005'; -- activate account
UPDATE Accounts  SET Balance = Balance + 100 WHERE AccountNumber = 'A000005'; -- add money
UPDATE Customers SET Email = 'omar.khaled@example.com' WHERE CustomerID = 'C00003';
GO

-- DELETE
DELETE FROM Transactions WHERE TransactionID = 'T000007';   -- remove the failed withdrawal
DELETE FROM Accounts     WHERE AccountNumber = 'A000006';   -- allowed: it has no transactions
DELETE FROM Customers    WHERE CustomerID    = 'C00005';    -- allowed: no accounts left
GO


/* =====================================================================
   PHASE 4 - DQL (Data Query Language)
   ===================================================================== */

-- SELECT
SELECT * FROM Customers;
SELECT Name, Email FROM Customers;

-- WHERE
SELECT * FROM Accounts WHERE AccountType = 'SAVINGS';
SELECT * FROM Accounts WHERE Balance > 1000 AND Status = 'ACTIVE';

-- DISTINCT
SELECT DISTINCT AccountType FROM Accounts;
SELECT DISTINCT Type FROM Transactions;

-- ORDER BY
SELECT AccountNumber, Balance FROM Accounts ORDER BY Balance DESC;
SELECT Name FROM Customers ORDER BY Name ASC;

-- LIKE
SELECT * FROM Customers WHERE Name  LIKE 'M%';             -- starts with M
SELECT * FROM Customers WHERE Email LIKE '%@example.com';  -- ends with
SELECT * FROM Customers WHERE Name  LIKE '%a%';            -- contains a

-- BETWEEN
SELECT * FROM Accounts     WHERE Balance BETWEEN 500 AND 2000;
SELECT * FROM Transactions WHERE Amount  BETWEEN 100 AND 600;

-- IN
SELECT * FROM Accounts     WHERE Status IN ('ACTIVE', 'FROZEN');
SELECT * FROM Transactions WHERE Type   IN ('DEPOSIT', 'INTEREST');
GO


/* =====================================================================
   PHASE 5 - Advanced SQL Queries
   ===================================================================== */

-- INNER JOIN : only customers that have accounts
SELECT c.CustomerID, c.Name, a.AccountNumber, a.AccountType, a.Balance
FROM Customers c
INNER JOIN Accounts a ON a.CustomerID = c.CustomerID;

-- LEFT JOIN : ALL customers, even those without an account (Mona shows NULL)
SELECT c.Name, a.AccountNumber, a.Balance
FROM Customers c
LEFT JOIN Accounts a ON a.CustomerID = c.CustomerID;

-- RIGHT JOIN : ALL accounts, even those without transactions
SELECT t.TransactionID, a.AccountNumber, t.Type, t.Amount
FROM Transactions t
RIGHT JOIN Accounts a ON a.AccountNumber = t.AccountNumber;

-- GROUP BY + aggregate functions (COUNT, SUM, AVG, MIN, MAX)
SELECT AccountType,
       COUNT(*)     AS NumberOfAccounts,
       SUM(Balance) AS TotalBalance,
       AVG(Balance) AS AverageBalance,
       MIN(Balance) AS SmallestBalance,
       MAX(Balance) AS LargestBalance
FROM Accounts
GROUP BY AccountType;

-- Number of accounts and total money for each customer
SELECT c.Name, COUNT(a.AccountNumber) AS NumberOfAccounts, SUM(a.Balance) AS TotalBalance
FROM Customers c
INNER JOIN Accounts a ON a.CustomerID = c.CustomerID
GROUP BY c.Name;

-- HAVING : filter the groups (WHERE filters rows, HAVING filters groups)
SELECT c.Name, SUM(a.Balance) AS TotalBalance
FROM Customers c
INNER JOIN Accounts a ON a.CustomerID = c.CustomerID
GROUP BY c.Name
HAVING SUM(a.Balance) > 2000;

SELECT AccountNumber, COUNT(*) AS NumberOfTransactions
FROM Transactions
GROUP BY AccountNumber
HAVING COUNT(*) >= 2;

-- Subquery : accounts with a balance higher than the average
SELECT AccountNumber, Balance
FROM Accounts
WHERE Balance > (SELECT AVG(Balance) FROM Accounts);

-- Subquery with IN : customers who own a SAVINGS account
SELECT Name
FROM Customers
WHERE CustomerID IN (SELECT CustomerID FROM Accounts WHERE AccountType = 'SAVINGS');

-- Subquery with NOT IN : customers with no account at all
SELECT Name
FROM Customers
WHERE CustomerID NOT IN (SELECT CustomerID FROM Accounts);

-- Nested SELECT (3 levels) : transactions made on accounts owned by customers named like 'Mostafa'
SELECT TransactionID, AccountNumber, Type, Amount
FROM Transactions
WHERE AccountNumber IN (
        SELECT AccountNumber
        FROM Accounts
        WHERE CustomerID IN (
                SELECT CustomerID
                FROM Customers
                WHERE Name LIKE 'Mostafa%'
        )
);

-- Nested SELECT : the account with the highest balance
SELECT AccountNumber, Balance
FROM Accounts
WHERE Balance = (SELECT MAX(Balance) FROM Accounts);
GO