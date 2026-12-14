package com.ledgercore.service;

import com.ledgercore.config.DatabaseConfig;
import com.ledgercore.dao.AccountDao;
import com.ledgercore.dao.TransactionDao;
import com.ledgercore.model.Account;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class TransferServiceTest {

    private AccountDao accountDao;
    private TransactionDao transactionDao;
    private TransferService transferService;

    @BeforeAll
    static void switchToTestDb() {
        DatabaseConfig.useTestDatabase();
    }

    @BeforeEach
    void resetDatabase() throws SQLException {
        accountDao = new AccountDao();
        transactionDao = new TransactionDao();
        transferService = new TransferService(accountDao, transactionDao);

        try (Connection conn = DatabaseConfig.getConnection();
             Statement stmt = conn.createStatement()) {

            // 1. Wipe old test data in child-to-parent foreign key order
            stmt.executeUpdate("DELETE FROM transactions");
            stmt.executeUpdate("DELETE FROM accounts");
            stmt.executeUpdate("DELETE FROM users");

            // 2. Reset AUTO_INCREMENT IDs back to 1
            stmt.executeUpdate("ALTER TABLE transactions AUTO_INCREMENT = 1");
            stmt.executeUpdate("ALTER TABLE accounts AUTO_INCREMENT = 1");
            stmt.executeUpdate("ALTER TABLE users AUTO_INCREMENT = 1");

            // 3. Insert fresh seed data before every single test
            stmt.executeUpdate("INSERT INTO users (full_name, email) VALUES ('Arun Kumar', 'arun@test.com'), ('Priya Sharma', 'priya@test.com')");
            stmt.executeUpdate("INSERT INTO accounts (user_id, account_number, balance) VALUES (1, 'ACC1001', 5000.00), (2, 'ACC1002', 2000.00)");
        }
    }

    @Test
    void testValidTransfer_UpdatesBalancesAndSavesTransaction() throws SQLException {
        // Act: Transfer 1000.00 from Account 1 to Account 2
        transferService.transfer(1, 2, new BigDecimal("1000.00"));

        // Assert: Verify updated balances
        Account sender = accountDao.findById(1).orElseThrow();
        Account receiver = accountDao.findById(2).orElseThrow();

        assertEquals(new BigDecimal("4000.00"), sender.getBalance());
        assertEquals(new BigDecimal("3000.00"), receiver.getBalance());

        // Assert: Verify 1 audit record was saved in transactions table
        assertEquals(1, countTransactions());
    }

    @Test
    void testInsufficientFunds_ThrowsExceptionAndRollsBack() throws SQLException {
        // Act & Assert: Attempting to transfer 99999.00 must throw IllegalStateException
        assertThrows(IllegalStateException.class, () ->
                transferService.transfer(1, 2, new BigDecimal("99999.00"))
        );

        // Assert: Verify rollback kept both balances completely untouched
        Account sender = accountDao.findById(1).orElseThrow();
        Account receiver = accountDao.findById(2).orElseThrow();

        assertEquals(new BigDecimal("5000.00"), sender.getBalance());
        assertEquals(new BigDecimal("2000.00"), receiver.getBalance());
        assertEquals(0, countTransactions());
    }

    @Test
    void testZeroOrNegativeAmount_ThrowsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () ->
                transferService.transfer(1, 2, BigDecimal.ZERO)
        );
        assertThrows(IllegalArgumentException.class, () ->
                transferService.transfer(1, 2, new BigDecimal("-250.00"))
        );
    }

    @Test
    void testSameAccountTransfer_ThrowsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () ->
                transferService.transfer(1, 1, new BigDecimal("500.00"))
        );
    }

    @Test
    void testNonExistentAccount_ThrowsExceptionAndRollsBack() throws SQLException {
        assertThrows(IllegalArgumentException.class, () ->
                transferService.transfer(1, 999, new BigDecimal("500.00"))
        );

        // Sender balance must remain 5000.00
        Account sender = accountDao.findById(1).orElseThrow();
        assertEquals(new BigDecimal("5000.00"), sender.getBalance());
        assertEquals(0, countTransactions());
    }







    @Test
    void testValidDeposit_IncreasesBalanceAndSavesTransaction() throws SQLException {
        transferService.deposit(1, new BigDecimal("500.00"));

        Account account = accountDao.findById(1).orElseThrow();
        assertEquals(new BigDecimal("5500.00"), account.getBalance());
        assertEquals(1, countTransactions());
    }

    @Test
    void testInvalidDeposit_ZeroOrNegativeThrowsException() throws SQLException {
        assertThrows(IllegalArgumentException.class, () ->
                transferService.deposit(1, BigDecimal.ZERO)
        );
        assertThrows(IllegalArgumentException.class, () ->
                transferService.deposit(1, new BigDecimal("-100.00"))
        );

        Account account = accountDao.findById(1).orElseThrow();
        assertEquals(new BigDecimal("5000.00"), account.getBalance());
        assertEquals(0, countTransactions());
    }

    @Test
    void testValidWithdrawal_DecreasesBalanceAndSavesTransaction() throws SQLException {
        transferService.withdraw(1, new BigDecimal("1500.00"));

        Account account = accountDao.findById(1).orElseThrow();
        assertEquals(new BigDecimal("3500.00"), account.getBalance());
        assertEquals(1, countTransactions());
    }

    @Test
    void testWithdrawalInsufficientFunds_ThrowsExceptionAndRollsBack() throws SQLException {
        assertThrows(IllegalStateException.class, () ->
                transferService.withdraw(1, new BigDecimal("9999.00"))
        );

        Account account = accountDao.findById(1).orElseThrow();
        assertEquals(new BigDecimal("5000.00"), account.getBalance());
        assertEquals(0, countTransactions());
    }

    @Test
    void testTransactionHistory_ReturnsAllAccountEntries() throws SQLException {
        transferService.deposit(1, new BigDecimal("500.00"));
        transferService.transfer(1, 2, new BigDecimal("1000.00"));

        List<String> acc1History = transactionDao.findByAccountId(1);
        List<String> acc2History = transactionDao.findByAccountId(2);

        assertEquals(2, acc1History.size());
        assertEquals(1, acc2History.size());
        assertTrue(acc1History.stream().anyMatch(entry -> entry.contains("DEPOSIT")));
        assertTrue(acc1History.stream().anyMatch(entry -> entry.contains("TRANSFER")));
        assertTrue(acc2History.get(0).contains("TRANSFER"));
    }

    // Helper method to count rows in the transactions table
    private int countTransactions() throws SQLException {
        try (Connection conn = DatabaseConfig.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT COUNT(*) FROM transactions")) {
            rs.next();
            return rs.getInt(1);
        }
    }
}