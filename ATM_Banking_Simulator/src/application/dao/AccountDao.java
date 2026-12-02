package application.dao;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import application.model.Account;

public class AccountDao {

	public Account findByCredentials(String accountNumber, String pin) throws SQLException {
		String sql = "SELECT account_id, account_number, customer_name, balance FROM accounts WHERE account_number = ? AND pin_hash = ?";
		try (Connection conn = DatabaseConnection.getConnection();
				PreparedStatement ps = conn.prepareStatement(sql)) {
			ps.setString(1, accountNumber);
			ps.setString(2, hashPin(pin));
			try (ResultSet rs = ps.executeQuery()) {
				if (rs.next()) {
					return new Account(
							rs.getInt("account_id"), rs.getString("account_number"),
							rs.getString("customer_name"), rs.getBigDecimal("balance")	);
				}
			}
		}
		return null;
	}
	
	public Account findById(int accountId) throws SQLException {
		String sql = "SELECT account_id, account_number, customer_name, balance FROM accounts WHERE account_id = ?";
		try (Connection conn = DatabaseConnection.getConnection();
				PreparedStatement ps = conn.prepareStatement(sql)) {
			ps.setInt(1, accountId);
			try (ResultSet rs = ps.executeQuery()) {
				if (rs.next()) {
					return new Account(
							rs.getInt("account_id"), rs.getString("account_number"),
							rs.getString("customer_name"), rs.getBigDecimal("balance"));
				}
			}
		}
		return null;
	}
	
	public BigDecimal lockAndGetBalance(Connection conn, int accountId) throws SQLException {
		String sql = "SELECT balance FROM accounts WHERE account_id = ? FOR UPDATE";
		try (PreparedStatement ps = conn.prepareStatement(sql)) {
			ps.setInt(1, accountId);
			try (ResultSet rs = ps.executeQuery()) {
				if (rs.next()) {
					return rs.getBigDecimal("balance");
				}
				throw new SQLException("Account not found.");
			}
		}
	}
	
	public void updateBalance(Connection conn, int accountId, BigDecimal newBalance) throws SQLException {
		String sql = "UPDATE accounts SET balance = ? WHERE account_id = ?";
		try (PreparedStatement ps = conn.prepareStatement(sql)) {
			ps.setBigDecimal(1, newBalance);
			ps.setInt(2, accountId);
			ps.executeUpdate();
		}
	}
	// Password Encryption
	private String hashPin(String pin) {
		try {
			MessageDigest md = MessageDigest.getInstance("SHA-256");
			byte[] hash = md.digest(pin.getBytes(StandardCharsets.UTF_8));
			StringBuilder hex = new StringBuilder();
			for (byte b: hash) {
				hex.append(String.format("%02x", b));
			}
			return hex.toString();
		} catch (NoSuchAlgorithmException e) {
			throw new RuntimeException("SHA-256 not available", e);
		}
	}
}
