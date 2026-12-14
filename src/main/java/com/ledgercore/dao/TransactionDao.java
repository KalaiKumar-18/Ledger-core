package com.ledgercore.dao;

import com.ledgercore.config.DatabaseConfig;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class TransactionDao {

    public void saveTransaction(Connection conn, Long fromAccountId, Long toAccountId,
                                BigDecimal amount, String txType) throws SQLException {
        String sql = "INSERT INTO transactions (from_account_id, to_account_id, amount, tx_type) VALUES (?, ?, ?, ?)";

        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setObject(1, fromAccountId);
            stmt.setObject(2, toAccountId);
            stmt.setBigDecimal(3, amount);
            stmt.setString(4, txType);
            stmt.executeUpdate();
        }
    }

    // Fetch all deposits, withdrawals, and transfers involving a specific account
    public List<String> findByAccountId(long accountId) throws SQLException {
        String sql = """
                SELECT transaction_id, from_account_id, to_account_id, amount, tx_type, created_at
                FROM transactions
                WHERE from_account_id = ? OR to_account_id = ?
                ORDER BY created_at DESC
                """;

        List<String> history = new ArrayList<>();

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setLong(1, accountId);
            stmt.setLong(2, accountId);

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    long txId = rs.getLong("transaction_id");
                    String type = rs.getString("tx_type");
                    BigDecimal amount = rs.getBigDecimal("amount");
                    Object fromId = rs.getObject("from_account_id");
                    Object toId = rs.getObject("to_account_id");
                    String time = rs.getTimestamp("created_at").toString();

                    history.add(String.format("#%d | %s | %s | Amount: %s | From: %s -> To: %s",
                            txId, time, type, amount,
                            fromId != null ? fromId : "CASH/EXTERNAL",
                            toId != null ? toId : "CASH/EXTERNAL"));
                }
            }
        }
        return history;
    }
}