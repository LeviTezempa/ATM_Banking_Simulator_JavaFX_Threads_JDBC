package application.service;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

import application.dao.AccountDao;
import application.dao.DatabaseConnection;
import application.dao.TransactionDao;
import application.model.Account;
import application.model.BankTransaction;

public class AtmService {
    private final AccountDao accounts = new AccountDao();
    private final TransactionDao transactions = new TransactionDao();

    public Account login(String number, String pin) throws SQLException {
        return accounts.findByCredentials(number, pin);
    }

    public Account getAccount(int id) throws SQLException {
        Account a = accounts.findById(id);
        if (a == null) throw new SQLException("Account not found.");
        return a;
    }

    public List<BankTransaction> getRecentTransactions(int id) throws SQLException {
        return transactions.findRecentByAccountId(id);
    }

    public Account deposit(int id, BigDecimal amount) throws SQLException {
        validate(amount);
        return process(id, amount, "DEPOSIT");
    }

    public Account withdraw(int id, BigDecimal amount) throws SQLException {
        validate(amount);
        return process(id, amount, "WITHDRAWAL");
    }

    private void validate(BigDecimal amount) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Amount must be greater than zero.");
        }
        if (amount.scale() > 2) {
            throw new IllegalArgumentException("Amount cannot have more than two decimal places.");
        }
    }

    private Account process(int accountId, BigDecimal amount, String type) throws SQLException {
        try (Connection conn = DatabaseConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                // Makes sure concurrent withdrawals cannot overdraft
                BigDecimal currentBalance = accounts.lockAndGetBalance(conn, accountId);

                BigDecimal newBalance;
                if ("WITHDRAWAL".equals(type)) {
                    if (currentBalance.compareTo(amount) < 0) {
                        throw new IllegalArgumentException("Insufficient funds. Available balance: $" + currentBalance);
                    }
                    newBalance = currentBalance.subtract(amount);
                } else {
                    newBalance = currentBalance.add(amount);
                }

                accounts.updateBalance(conn, accountId, newBalance);
                transactions.insertTransaction(conn, accountId, type, amount, newBalance);

                conn.commit();
                return getAccount(accountId);
            } catch (Exception ex) {
                conn.rollback();
                if (ex instanceof SQLException) throw (SQLException) ex;
                if (ex instanceof RuntimeException) throw (RuntimeException) ex;
                throw new SQLException("Transaction failed: " + ex.getMessage(), ex);
            } finally {
                conn.setAutoCommit(true);
            }
        }
    }
}
