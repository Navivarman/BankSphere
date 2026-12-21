package dao;

import entity.FraudFlag;
import entity.Transaction;
import exception.DatabaseConnectionException;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import util.DBConnection;

public class ReportGenerator {
    public static Connection connection;

    public ReportGenerator() throws DatabaseConnectionException {
        connection = DBConnection.getConnection();
    }

    private Connection getActiveConnection() throws DatabaseConnectionException {
        connection = DBConnection.getConnection();
        return connection;
    }

    public List<Transaction> statementReport(int accountId, LocalDate fromDate, LocalDate toDate)
            throws DatabaseConnectionException {
        if (fromDate == null || toDate == null || fromDate.isAfter(toDate)) {
            throw new IllegalArgumentException("Invalid date range: fromDate must be on or before toDate");
        }
        List<Transaction> rows = new ArrayList<>();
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
                    rows.add(new Transaction(
                            rs.getInt("TransactionID"),
                            rs.getInt("AccountID"),
                            rs.getString("TransactionType"),
                            rs.getBigDecimal("Amount"),
                            rs.getTimestamp("TransactionDate").toLocalDateTime(),
                            relatedId
                    ));
                }
            }
            return rows;
        } catch (SQLException e) {
            throw new DatabaseConnectionException("Failed to generate statement report", e);
        }
    }

    public Map<String, BigDecimal> monthlyTransactionVolume() throws DatabaseConnectionException {
        Map<String, BigDecimal> volume = new LinkedHashMap<>();
        String sql = "SELECT DATE_FORMAT(TransactionDate, '%Y-%m') AS YearMonth, SUM(Amount) AS TotalVolume "
                + "FROM `Transaction` GROUP BY YearMonth ORDER BY YearMonth";
        try (PreparedStatement ps = getActiveConnection().prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                volume.put(rs.getString("YearMonth"), rs.getBigDecimal("TotalVolume"));
            }
            return volume;
        } catch (SQLException e) {
            throw new DatabaseConnectionException("Failed to calculate monthly transaction volume", e);
        }
    }

    public List<String> topSpendingCustomers(int limit) throws DatabaseConnectionException {
        if (limit <= 0) {
            throw new IllegalArgumentException("Limit must be greater than zero");
        }
        List<String> spenders = new ArrayList<>();
        String sql = "SELECT c.FirstName, c.LastName, SUM(t.Amount) AS TotalSpent "
                + "FROM Customer c "
                + "JOIN Account a ON c.CustomerID = a.CustomerID "
                + "JOIN `Transaction` t ON a.AccountID = t.AccountID "
                + "WHERE t.TransactionType IN ('Withdrawal', 'Transfer') "
                + "GROUP BY c.CustomerID, c.FirstName, c.LastName "
                + "ORDER BY TotalSpent DESC LIMIT ?";
        try (PreparedStatement ps = getActiveConnection().prepareStatement(sql)) {
            ps.setInt(1, limit);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    spenders.add(rs.getString("FirstName") + " " + rs.getString("LastName")
                            + " -> " + rs.getBigDecimal("TotalSpent"));
                }
            }
            return spenders;
        } catch (SQLException e) {
            throw new DatabaseConnectionException("Failed to fetch top spending customers", e);
        }
    }

    public List<FraudFlag> unreviewedFraudFlagsReport() throws DatabaseConnectionException {
        return new FraudDetectionService().getUnreviewedFlags();
    }
}