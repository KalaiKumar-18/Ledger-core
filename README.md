# LedgerCore — ACID-Compliant Banking & Fund Transfer Engine

A layered Java + JDBC + MySQL backend application implementing atomic financial transactions (`DEPOSIT`, `WITHDRAWAL`, `TRANSFER`), pessimistic row-level locking (`SELECT ... FOR UPDATE`), deadlock prevention, and automated JUnit 5 integration testing.

## Tech Stack
- **Language:** Java
- **Database:** MySQL (Relational schema with `DECIMAL(15,2)` precision & `CHECK` constraints)
- **Data Access:** JDBC (`PreparedStatement`, manual transaction management)
- **Build Tool:** Maven
- **Testing:** JUnit 5

## Architecture
```text
Main (CLI) ──▶ TransferService (ACID Transactions) ──▶ AccountDao / TransactionDao (JDBC) ──▶ MySQL