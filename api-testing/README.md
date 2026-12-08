# Banking System – API Testing (Postman)

## 1) Add the REST layer
Copy `src/ApiServer.java` into `BankingSystem/src/main/java/com/mycompany/bankingsystem/`
(no existing class was modified, no dependencies needed).

## 2) Run the server
    mvn compile exec:java -Dexec.mainClass=com.mycompany.bankingsystem.ApiServer
Runs on http://localhost:8080/api (change port: `-Dport=9090`).
Data is in-memory, so restart the server before re-running the collection.

## 3) Postman
Import `BankingSystem.postman_collection.json` and `BankingSystem.local.postman_environment.json`,
select the environment, then Runner -> Run collection (in order).

Or with newman:
    npm i -g newman
    newman run BankingSystem.postman_collection.json -e BankingSystem.local.postman_environment.json

## Endpoints
| Method | Path | Purpose |
|---|---|---|
| GET | /api/health | health check |
| POST/GET | /api/customers | create / list customers |
| GET | /api/customers/{id} | get customer |
| POST | /api/customers/{id}/accounts | open CHECKING / SAVINGS |
| GET | /api/accounts, /api/accounts/{no} | list / get account |
| GET | /api/accounts/{no}/balance | balance (+ interest for savings) |
| POST | /api/accounts/{no}/deposit, /withdraw | money movement |
| GET | /api/accounts/{no}/transactions | history |
| PATCH | /api/accounts/{no}/status | FROZEN / ACTIVE / CLOSED |

Status codes: 200/201 OK, 400 validation, 404 not found, 405 wrong method, 409 business-rule conflict.
