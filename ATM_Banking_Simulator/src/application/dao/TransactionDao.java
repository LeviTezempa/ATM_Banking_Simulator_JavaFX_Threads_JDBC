package application.dao;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import application.model.BankTransaction;

public class TransactionDao {

    public void insertTransaction(Connection conn, int accountId, String type,
                                  BigDecimal amount, BigDecimal balanceAfter) throws SQLException {
        String sql = "INSERT INTO transactions (account_id, transaction_type, amount, balance_after) VALUES (?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, accountId);
            ps.setString(2, type);
            ps.setBigDecimal(3, amount);
            ps.setBigDecimal(4, balanceAfter);
            ps.executeUpdate();
        }
    }

    public List<BankTransaction> findRecentByAccountId(int accountId) throws SQLException {
        String sql = "SELECT transaction_id, account_id, transaction_type, amount, balance_after, transaction_time " +
                     "FROM transactions WHERE account_id = ? ORDER BY transaction_time DESC, transaction_id DESC";
        List<BankTransaction> list = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, accountId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new BankTransaction(
                        rs.getLong("transaction_id"), rs.getInt("account_id"),
                        rs.getString("transaction_type"), rs.getBigDecimal("amount"),
                        rs.getBigDecimal("balance_after"), rs.getTimestamp("transaction_time")
                    ));
                }
            }
        }
        return list;
    }
}
