// New Transaction-Aware Methods

package com.ledgercore.dao;

import com.ledgercore.config.DatabaseConfig;
import com.ledgercore.model.Account;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class AccountDao {

    // Fetch a single account by its ID
    public Optional<Account> findById(long accountId) throws SQLException {
        String sql = "SELECT account_id, user_id, account_number, balance FROM accounts WHERE account_id = ?";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setLong(1, accountId);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRow(rs));
                }
            }
        }
        return Optional.empty();
    }

    // Fetch all accounts from the database
    public List<Account> findAll() throws SQLException {
        String sql = "SELECT account_id, user_id, account_number, balance FROM accounts";
        List<Account> accounts = new ArrayList<>();

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                accounts.add(mapRow(rs));
            }
        }
        return accounts;
    }

    // Locks the row inside an active transaction so two transfers cannot edit the same balance at once
    public Optional<Account> findByIdForUpdate(Connection conn, long accountId) throws SQLException {
        String sql = "SELECT account_id, user_id, account_number, balance FROM accounts WHERE account_id = ? FOR UPDATE";

        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setLong(1, accountId);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRow(rs));
                }
            }
        }
        return Optional.empty();
    }

    // Updates balance using the shared transaction Connection
    public void updateBalance(Connection conn, long accountId, BigDecimal newBalance) throws SQLException {
        String sql = "UPDATE accounts SET balance = ? WHERE account_id = ?";

        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setBigDecimal(1, newBalance);
            stmt.setLong(2, accountId);
            stmt.executeUpdate();
        }
    }

    // Helper method: converts one MySQL ResultSet row into an Account object
    private Account mapRow(ResultSet rs) throws SQLException {
        return new Account(
                rs.getLong("account_id"),
                rs.getLong("user_id"),
                rs.getString("account_number"),
                rs.getBigDecimal("balance")
        );
    }
}