package com.ledgercore.service;

import com.ledgercore.config.DatabaseConfig;
import com.ledgercore.dao.AccountDao;
import com.ledgercore.dao.TransactionDao;
import com.ledgercore.model.Account;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.SQLException;

public class TransferService {
    private final AccountDao accountDao;
    private final TransactionDao transactionDao;

    public TransferService(AccountDao accountDao, TransactionDao transactionDao) {
        this.accountDao = accountDao;
        this.transactionDao = transactionDao;
    }

    public void deposit(long accountId, BigDecimal amount) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Deposit amount must be greater than zero.");
        }

        try (Connection conn = DatabaseConfig.getConnection()) {
            conn.setAutoCommit(false);

            try {
                Account account = accountDao.findByIdForUpdate(conn, accountId)
                        .orElseThrow(() -> new IllegalArgumentException("Account not found: ID " + accountId));

                BigDecimal newBalance = account.getBalance().add(amount);
                accountDao.updateBalance(conn, accountId, newBalance);
                transactionDao.saveTransaction(conn, null, accountId, amount, "DEPOSIT");

                conn.commit();
                System.out.println("Deposited " + amount + " into " + account.getAccountNumber()
                        + " | New Balance: " + newBalance);
            } catch (Exception e) {
                conn.rollback();
                throw e;
            } finally {
                conn.setAutoCommit(true);
            }
        } catch (SQLException e) {
            throw new RuntimeException("Database error during deposit", e);
        }
    }

    public void withdraw(long accountId, BigDecimal amount) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Withdrawal amount must be greater than zero.");
        }

        try (Connection conn = DatabaseConfig.getConnection()) {
            conn.setAutoCommit(false);

            try {
                Account account = accountDao.findByIdForUpdate(conn, accountId)
                        .orElseThrow(() -> new IllegalArgumentException("Account not found: ID " + accountId));

                if (account.getBalance().compareTo(amount) < 0) {
                    throw new IllegalStateException("Insufficient funds in account " + account.getAccountNumber());
                }

                BigDecimal newBalance = account.getBalance().subtract(amount);
                accountDao.updateBalance(conn, accountId, newBalance);
                transactionDao.saveTransaction(conn, accountId, null, amount, "WITHDRAWAL");

                conn.commit();
                System.out.println("Withdrew " + amount + " from " + account.getAccountNumber()
                        + " | New Balance: " + newBalance);
            } catch (Exception e) {
                conn.rollback();
                throw e;
            } finally {
                conn.setAutoCommit(true);
            }
        } catch (SQLException e) {
            throw new RuntimeException("Database error during withdrawal", e);
        }
    }

    public void transfer(long fromAccountId, long toAccountId, BigDecimal amount) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Transfer amount must be greater than zero.");
        }
        if (fromAccountId == toAccountId) {
            throw new IllegalArgumentException("Cannot transfer money to the same account.");
        }

        try (Connection conn = DatabaseConfig.getConnection()) {
            conn.setAutoCommit(false);

            try {
                long firstId = Math.min(fromAccountId, toAccountId);
                long secondId = Math.max(fromAccountId, toAccountId);

                Account firstAcc = accountDao.findByIdForUpdate(conn, firstId)
                        .orElseThrow(() -> new IllegalArgumentException("Account not found: ID " + firstId));
                Account secondAcc = accountDao.findByIdForUpdate(conn, secondId)
                        .orElseThrow(() -> new IllegalArgumentException("Account not found: ID " + secondId));

                Account sender = (fromAccountId == firstId) ? firstAcc : secondAcc;
                Account receiver = (toAccountId == firstId) ? firstAcc : secondAcc;

                if (sender.getBalance().compareTo(amount) < 0) {
                    throw new IllegalStateException("Insufficient funds in account " + sender.getAccountNumber());
                }

                accountDao.updateBalance(conn, sender.getAccountId(), sender.getBalance().subtract(amount));
                accountDao.updateBalance(conn, receiver.getAccountId(), receiver.getBalance().add(amount));
                transactionDao.saveTransaction(conn, sender.getAccountId(), receiver.getAccountId(), amount, "TRANSFER");

                conn.commit();
                System.out.println("Transfer successful: " + amount + " from "
                        + sender.getAccountNumber() + " to " + receiver.getAccountNumber());

            } catch (Exception e) {
                conn.rollback();
                throw e;
            } finally {
                conn.setAutoCommit(true);
            }
        } catch (SQLException e) {
            throw new RuntimeException("Database error during transfer", e);
        }
    }
}