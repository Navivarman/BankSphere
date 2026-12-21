package dao;

import entity.Account;
import entity.CheckingAccount;
import entity.SavingsAccount;
import exception.AccountFrozenException;
import exception.AccountNotFoundException;
import exception.DatabaseConnectionException;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import interfaceImple.IAccountService;
import util.DBConnection;

public class AccountService implements IAccountService {
    public static Connection connection;

    public AccountService() throws DatabaseConnectionException {
        connection = DBConnection.getConnection();
    }

    private Connection getActiveConnection() throws DatabaseConnectionException {
        connection = DBConnection.getConnection();
        return connection;
    }

    @Override
    public Account getAccountById(int accountId) throws AccountNotFoundException, DatabaseConnectionException {
        String sql = "SELECT AccountID, CustomerID, AccountType, Balance, OpenedDate, Status FROM Account WHERE AccountID = ?";
        try (PreparedStatement ps = getActiveConnection().prepareStatement(sql)) {
            ps.setInt(1, accountId);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    throw new AccountNotFoundException("Account not found: " + accountId);
                }
                return mapAccount(rs);
            }
        } catch (SQLException e) {
            throw new DatabaseConnectionException("Failed to fetch account ID: " + accountId, e);
        }
    }

    @Override
    public List<Account> getAccountsByCustomerId(int customerId) throws DatabaseConnectionException {
        List<Account> accounts = new ArrayList<>();
        String sql = "SELECT AccountID, CustomerID, AccountType, Balance, OpenedDate, Status FROM Account WHERE CustomerID = ?";
        try (PreparedStatement ps = getActiveConnection().prepareStatement(sql)) {
            ps.setInt(1, customerId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    accounts.add(mapAccount(rs));
                }
            }
            return accounts;
        } catch (SQLException e) {
            throw new DatabaseConnectionException("Failed to fetch accounts for customer ID: " + customerId, e);
        }
    }

    @Override
    public Account openAccount(Account accountData) throws DatabaseConnectionException {
        if (accountData == null) {
            throw new IllegalArgumentException("Account data cannot be null");
        }
        String accountType = normalizeAccountType(accountData.getAccountType());
        String status = normalizeStatus(accountData.getStatus() != null ? accountData.getStatus() : "Active");
        BigDecimal balance = accountData.getBalance() != null ? accountData.getBalance() : BigDecimal.ZERO;
        if (balance.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Initial balance cannot be negative");
        }

        String customerCheckSql = "SELECT 1 FROM Customer WHERE CustomerID = ?";
        try (PreparedStatement checkPs = getActiveConnection().prepareStatement(customerCheckSql)) {
            checkPs.setInt(1, accountData.getCustomerId());
            try (ResultSet rs = checkPs.executeQuery()) {
                if (!rs.next()) {
                    throw new IllegalArgumentException("Customer not found: " + accountData.getCustomerId());
                }
            }
        } catch (SQLException e) {
            throw new DatabaseConnectionException("Failed to verify customer ID: " + accountData.getCustomerId(), e);
        }

        String sql = "INSERT INTO Account (CustomerID, AccountType, Balance, OpenedDate, Status) VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement ps = getActiveConnection().prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, accountData.getCustomerId());
            ps.setString(2, accountType);
            ps.setBigDecimal(3, balance);
            ps.setDate(4, Date.valueOf(accountData.getOpenedDate() != null ? accountData.getOpenedDate() : java.time.LocalDate.now()));
            ps.setString(5, status);
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    accountData.setAccountId(keys.getInt(1));
                }
            }
            accountData.setAccountType(accountType);
            accountData.setStatus(status);
            return accountData;
        } catch (SQLException e) {
            throw new DatabaseConnectionException("Failed to open account", e);
        }
    }

    @Override
    public boolean updateAccount(Account accountData) throws AccountNotFoundException, DatabaseConnectionException {
        if (accountData == null) {
            throw new IllegalArgumentException("Account data cannot be null");
        }
        getAccountById(accountData.getAccountId());
        String accountType = normalizeAccountType(accountData.getAccountType());
        String status = normalizeStatus(accountData.getStatus());
        if (accountData.getBalance() == null || accountData.getBalance().compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Account balance cannot be negative");
        }
        String sql = "UPDATE Account SET Balance = ?, Status = ?, AccountType = ? WHERE AccountID = ?";
        try (PreparedStatement ps = getActiveConnection().prepareStatement(sql)) {
            ps.setBigDecimal(1, accountData.getBalance());
            ps.setString(2, status);
            ps.setString(3, accountType);
            ps.setInt(4, accountData.getAccountId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DatabaseConnectionException("Failed to update account ID: " + accountData.getAccountId(), e);
        }
    }

    @Override
    public boolean closeAccount(int accountId) throws AccountNotFoundException, AccountFrozenException, DatabaseConnectionException {
        Account account = getAccountById(accountId);
        if ("Frozen".equalsIgnoreCase(account.getStatus())) {
            throw new AccountFrozenException("Cannot close a Frozen account: " + accountId);
        }
        if ("Closed".equalsIgnoreCase(account.getStatus())) {
            return false;
        }
        String sql = "UPDATE Account SET Status = 'Closed' WHERE AccountID = ?";
        try (PreparedStatement ps = getActiveConnection().prepareStatement(sql)) {
            ps.setInt(1, accountId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DatabaseConnectionException("Failed to close account ID: " + accountId, e);
        }
    }

    private String normalizeAccountType(String accountType) {
        if ("Savings".equalsIgnoreCase(accountType)) {
            return "Savings";
        }
        if ("Checking".equalsIgnoreCase(accountType)) {
            return "Checking";
        }
        throw new IllegalArgumentException("Invalid account type: " + accountType + ". Expected Savings or Checking");
    }

    private String normalizeStatus(String status) {
        if ("Active".equalsIgnoreCase(status)) {
            return "Active";
        }
        if ("Frozen".equalsIgnoreCase(status)) {
            return "Frozen";
        }
        if ("Closed".equalsIgnoreCase(status)) {
            return "Closed";
        }
        throw new IllegalArgumentException("Invalid account status: " + status + ". Expected Active, Frozen, or Closed");
    }

    private Account mapAccount(ResultSet rs) throws SQLException {
        String type = rs.getString("AccountType");
        if ("Checking".equalsIgnoreCase(type)) {
            return new CheckingAccount(
                    rs.getInt("AccountID"),
                    rs.getInt("CustomerID"),
                    rs.getBigDecimal("Balance"),
                    rs.getDate("OpenedDate").toLocalDate(),
                    rs.getString("Status"),
                    new BigDecimal("1000.00")
            );
        }
        return new SavingsAccount(
                rs.getInt("AccountID"),
                rs.getInt("CustomerID"),
                rs.getBigDecimal("Balance"),
                rs.getDate("OpenedDate").toLocalDate(),
                rs.getString("Status"),
                new BigDecimal("0.04")
        );
    }
}