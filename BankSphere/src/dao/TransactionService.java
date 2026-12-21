package dao;

import entity.Account;
import entity.Transaction;
import exception.AccountFrozenException;
import exception.AccountNotFoundException;
import exception.DatabaseConnectionException;
import exception.InsufficientBalanceException;
import exception.InvalidTransactionAmountException;
import exception.SuspiciousActivityException;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.sql.Types;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import interfaceImple.IAccountService;
import interfaceImple.IFraudDetectionService;
import interfaceImple.ITransactionService;
import util.DBConnection;

public class TransactionService implements ITransactionService {
    public static Connection connection;
    private final IAccountService accountService;
    private final IFraudDetectionService fraudService;

    public TransactionService() throws DatabaseConnectionException {
        connection = DBConnection.getConnection();
        this.accountService = new AccountService();
        this.fraudService = new FraudDetectionService();
    }

    private Connection getActiveConnection() throws DatabaseConnectionException {
        connection = DBConnection.getConnection();
        return connection;
    }

    @Override
    public Transaction deposit(int accountId, BigDecimal amount)
            throws InvalidTransactionAmountException, AccountNotFoundException, AccountFrozenException, DatabaseConnectionException {
        validatePositive(amount);
        Connection conn = getActiveConnection();
        boolean previousAutoCommit = getAutoCommitSafe(conn);
        try {
            conn.setAutoCommit(false);
            Account account = accountService.getAccountById(accountId);
            account.deposit(amount);
            accountService.updateAccount(account);
            Transaction txn = saveTransaction(conn, accountId, "Deposit", amount, null);
            conn.commit();
            return txn;
        } catch (InvalidTransactionAmountException | AccountNotFoundException | AccountFrozenException
                 | DatabaseConnectionException | RuntimeException e) {
            rollbackQuietly(conn);
            throw e;
        } catch (SQLException e) {
            rollbackQuietly(conn);
            throw new DatabaseConnectionException("Failed to complete deposit", e);
        } finally {
            restoreAutoCommitQuietly(conn, previousAutoCommit);
        }
    }

    @Override
    public Transaction withdraw(int accountId, BigDecimal amount)
            throws InvalidTransactionAmountException, AccountNotFoundException, AccountFrozenException,
            InsufficientBalanceException, DatabaseConnectionException {
        validatePositive(amount);
        Connection conn = getActiveConnection();
        boolean previousAutoCommit = getAutoCommitSafe(conn);
        try {
            conn.setAutoCommit(false);
            Account account = accountService.getAccountById(accountId);
            account.withdraw(amount);
            accountService.updateAccount(account);
            Transaction txn = saveTransaction(conn, accountId, "Withdrawal", amount, null);
            conn.commit();
            return txn;
        } catch (InvalidTransactionAmountException | AccountNotFoundException | AccountFrozenException
                 | InsufficientBalanceException | DatabaseConnectionException | RuntimeException e) {
            rollbackQuietly(conn);
            throw e;
        } catch (SQLException e) {
            rollbackQuietly(conn);
            throw new DatabaseConnectionException("Failed to complete withdrawal", e);
        } finally {
            restoreAutoCommitQuietly(conn, previousAutoCommit);
        }
    }

    @Override
    public Transaction transfer(int fromAccountId, int toAccountId, BigDecimal amount)
            throws InvalidTransactionAmountException, AccountNotFoundException, AccountFrozenException,
            InsufficientBalanceException, SuspiciousActivityException, DatabaseConnectionException {
        validatePositive(amount);
        if (fromAccountId == toAccountId) {
            throw new IllegalArgumentException("Source and destination accounts must be different");
        }

        Transaction txn;
        Connection conn = getActiveConnection();
        boolean previousAutoCommit = getAutoCommitSafe(conn);
        try {
            conn.setAutoCommit(false);
            Account source = accountService.getAccountById(fromAccountId);
            Account dest = accountService.getAccountById(toAccountId);

            if (!"Active".equalsIgnoreCase(dest.getStatus())) {
                throw new AccountFrozenException("Account " + dest.getAccountId() + " is " + dest.getStatus());
            }

            source.withdraw(amount);
            dest.deposit(amount);
            accountService.updateAccount(source);
            accountService.updateAccount(dest);

            txn = saveTransaction(conn, fromAccountId, "Transfer", amount, toAccountId);
            conn.commit();
        } catch (InvalidTransactionAmountException | AccountNotFoundException | AccountFrozenException
                 | InsufficientBalanceException | DatabaseConnectionException | RuntimeException e) {
            rollbackQuietly(conn);
            throw e;
        } catch (SQLException e) {
            rollbackQuietly(conn);
            throw new DatabaseConnectionException("Failed to complete transfer", e);
        } finally {
            restoreAutoCommitQuietly(conn, previousAutoCommit);
        }

        fraudService.evaluate(txn.getTransactionId());
        return txn;
    }

    @Override
    public List<Transaction> getStatement(int accountId, LocalDate fromDate, LocalDate toDate)
            throws AccountNotFoundException, DatabaseConnectionException {
        if (fromDate == null || toDate == null || fromDate.isAfter(toDate)) {
            throw new IllegalArgumentException("Invalid date range: fromDate must be on or before toDate");
        }
        accountService.getAccountById(accountId);
        List<Transaction> statement = new ArrayList<>();
        String sql = "SELECT TransactionID, AccountID, TransactionType, Amount, TransactionDate, RelatedAccountID "
                + "FROM `Transaction` WHERE (AccountID = ? OR RelatedAccountID = ?) "
                + "AND DATE(TransactionDate) BETWEEN ? AND ? ORDER BY TransactionDate, TransactionID";
        try (PreparedStatement ps = getActiveConnection().prepareStatement(sql)) {
            ps.setInt(1, accountId);
            ps.setInt(2, accountId);
            ps.setDate(3, Date.valueOf(fromDate));
            ps.setDate(4, Date.valueOf(toDate));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Integer relatedId = rs.getObject("RelatedAccountID") != null ? rs.getInt("RelatedAccountID") : null;
                    statement.add(new Transaction(
                            rs.getInt("TransactionID"),
                            rs.getInt("AccountID"),
                            rs.getString("TransactionType"),
                            rs.getBigDecimal("Amount"),
                            rs.getTimestamp("TransactionDate").toLocalDateTime(),
                            relatedId
                    ));
                }
            }
            return statement;
        } catch (SQLException e) {
            throw new DatabaseConnectionException("Failed to fetch statement for account ID: " + accountId, e);
        }
    }

    private void validatePositive(BigDecimal amount) throws InvalidTransactionAmountException {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new InvalidTransactionAmountException("Amount must be greater than zero");
        }
    }

    private boolean getAutoCommitSafe(Connection conn) throws DatabaseConnectionException {
        try {
            return conn.getAutoCommit();
        } catch (SQLException e) {
            throw new DatabaseConnectionException("Failed to read auto-commit state", e);
        }
    }

    private void rollbackQuietly(Connection conn) {
        try {
            if (conn != null && !conn.getAutoCommit()) {
                conn.rollback();
            }
        } catch (SQLException ignored) {
        }
    }

    private void restoreAutoCommitQuietly(Connection conn, boolean previousAutoCommit) {
        try {
            if (conn != null && !conn.isClosed()) {
                conn.setAutoCommit(previousAutoCommit);
            }
        } catch (SQLException ignored) {
        }
    }

    private Transaction saveTransaction(Connection conn, int accountId, String type, BigDecimal amount, Integer relatedAccountId)
            throws DatabaseConnectionException {
        LocalDateTime now = LocalDateTime.now();
        String sql = "INSERT INTO `Transaction` (AccountID, TransactionType, Amount, TransactionDate, RelatedAccountID) VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, accountId);
            ps.setString(2, type);
            ps.setBigDecimal(3, amount);
            ps.setTimestamp(4, Timestamp.valueOf(now));
            if (relatedAccountId != null) {
                ps.setInt(5, relatedAccountId);
            } else {
                ps.setNull(5, Types.INTEGER);
            }
            ps.executeUpdate();
            int txnId = 0;
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    txnId = keys.getInt(1);
                }
            }
            return new Transaction(txnId, accountId, type, amount, now, relatedAccountId);
        } catch (SQLException e) {
            throw new DatabaseConnectionException("Failed to record transaction", e);
        }
    }
}