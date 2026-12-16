package ca.campusbank.atm.dao;

import ca.campusbank.atm.model.BankTransaction;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

public class TransactionDao {

    public void insertTransaction(Connection conn, int accountId, String type,
                                  BigDecimal amount, BigDecimal balanceAfter) throws SQLException {
        String sql = "INSERT INTO transactions (account_id, transaction_type, amount, balance_after) " +
                     "VALUES (?, ?, ?, ?)";

        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, accountId);
            stmt.setString(2, type);
            stmt.setBigDecimal(3, amount);
            stmt.setBigDecimal(4, balanceAfter);
            stmt.executeUpdate();
        }
    }

    public List<BankTransaction> findRecentByAccountId(int accountId) throws SQLException {
        String sql = "SELECT transaction_id, transaction_time, transaction_type, amount, balance_after " +
                     "FROM transactions WHERE account_id = ? ORDER BY transaction_time DESC, transaction_id DESC";

        List<BankTransaction> list = new ArrayList<>();

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, accountId);

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    Timestamp ts = rs.getTimestamp("transaction_time");
                    list.add(new BankTransaction(
                        rs.getLong("transaction_id"),
                        ts != null ? ts.toLocalDateTime() : null,
                        rs.getString("transaction_type"),
                        rs.getBigDecimal("amount"),
                        rs.getBigDecimal("balance_after")
                    ));
                }
            }
        }
        return list;
    }
}