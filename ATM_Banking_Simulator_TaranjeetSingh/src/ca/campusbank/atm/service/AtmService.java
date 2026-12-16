package ca.campusbank.atm.service;

import ca.campusbank.atm.dao.AccountDao;
import ca.campusbank.atm.dao.DatabaseConnection;
import ca.campusbank.atm.dao.TransactionDao;
import ca.campusbank.atm.model.Account;
import ca.campusbank.atm.model.BankTransaction;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

public class AtmService {
    private final AccountDao accountDao = new AccountDao();
    private final TransactionDao transactionDao = new TransactionDao();

    public Account login(String accountNumber, String pin) throws Exception {
        if (accountNumber == null || accountNumber.isBlank() || pin == null || pin.isBlank()) {
            throw new IllegalArgumentException("Please enter both account number and PIN.");
        }
        String hash = hashPin(pin.trim());
        Account account = accountDao.findByAccountNumberAndPinHash(accountNumber.trim(), hash);
        if (account == null) {
            throw new IllegalArgumentException("Invalid account number or PIN.");
        }
        return account;
    }

    public BigDecimal parseAndValidateAmount(String rawAmount) {
        if (rawAmount == null || rawAmount.isBlank()) {
            throw new IllegalArgumentException("Please enter a valid amount.");
        }

        String cleaned = rawAmount.trim();
        if (!cleaned.matches("^\\d+(\\.\\d{1,2})?$")) {
            throw new IllegalArgumentException("Enter a positive amount with up to 2 decimal places.");
        }

        BigDecimal amount = new BigDecimal(cleaned);
        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Amount must be greater than 0.00.");
        }
        return amount.setScale(2);
    }

    public BigDecimal refreshBalance(int accountId) throws SQLException {
        return accountDao.getBalanceByAccountId(accountId);
    }

    public BigDecimal processOperation(int accountId, String type, BigDecimal amount) throws SQLException {
        Connection conn = null;
        try {
            conn = DatabaseConnection.getConnection();
            conn.setAutoCommit(false);

            BigDecimal currentBalance = accountDao.lockAndGetBalance(conn, accountId);
            BigDecimal newBalance;

            if ("DEPOSIT".equals(type)) {
                newBalance = currentBalance.add(amount);
            } else if ("WITHDRAWAL".equals(type)) {
                if (amount.compareTo(currentBalance) > 0) {
                    throw new IllegalArgumentException("Insufficient funds.");
                }
                newBalance = currentBalance.subtract(amount);
            } else {
                throw new IllegalArgumentException("Unsupported operation.");
            }

            accountDao.updateBalance(conn, accountId, newBalance);
            transactionDao.insertTransaction(conn, accountId, type, amount, newBalance);

            conn.commit();
            return newBalance;
        } catch (Exception ex) {
            if (conn != null) {
                try {
                    conn.rollback();
                } catch (SQLException ignored) {
                }
            }
            if (ex instanceof SQLException) {
                throw (SQLException) ex;
            }
            if (ex instanceof IllegalArgumentException) {
                throw (IllegalArgumentException) ex;
            }
            throw new SQLException("Transaction failed.", ex);
        } finally {
            if (conn != null) {
                try {
                    conn.setAutoCommit(true);
                    conn.close();
                } catch (SQLException ignored) {
                }
            }
        }
    }

    public List<BankTransaction> getHistory(int accountId) throws SQLException {
        return transactionDao.findRecentByAccountId(accountId);
    }

    private String hashPin(String pin) throws Exception {
        MessageDigest digest = MessageDigest.getInstance("SHA-256");
        byte[] bytes = digest.digest(pin.getBytes(StandardCharsets.UTF_8));
        StringBuilder sb = new StringBuilder();
        for (byte b : bytes) {
            sb.append(String.format("%02x", b));
        }
        return sb.toString();
    }
}