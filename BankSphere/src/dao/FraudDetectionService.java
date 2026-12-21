package dao;

import entity.FraudFlag;
import exception.DatabaseConnectionException;
import exception.SuspiciousActivityException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import interfaceImple.IFraudDetectionService;
import util.DBConnection;

public class FraudDetectionService implements IFraudDetectionService {
    public static Connection connection;

    public FraudDetectionService() throws DatabaseConnectionException {
        connection = DBConnection.getConnection();
    }

    private Connection getActiveConnection() throws DatabaseConnectionException {
        connection = DBConnection.getConnection();
        return connection;
    }

    @Override
    public FraudFlag evaluate(int transactionId) throws SuspiciousActivityException, DatabaseConnectionException {
        String query = "SELECT AccountID, TransactionType, TransactionDate FROM `Transaction` WHERE TransactionID = ?";
        try (PreparedStatement ps = getActiveConnection().prepareStatement(query)) {
            ps.setInt(1, transactionId);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    throw new IllegalArgumentException("Transaction not found: " + transactionId);
                }
                int accountId = rs.getInt("AccountID");
                String type = rs.getString("TransactionType");
                LocalDateTime txnTime = rs.getTimestamp("TransactionDate").toLocalDateTime();

                if ("Transfer".equalsIgnoreCase(type)) {
                    int recentTransfers = countRecentTransfers(accountId, txnTime.minusMinutes(2), txnTime);
                    if (recentTransfers >= 5) {
                        Integer existingFlagId = findExistingFlagId(transactionId);
                        if (existingFlagId != null) {
                            throw new SuspiciousActivityException(
                                    "Suspicious transfer velocity detected on account " + accountId + " (Flag #" + existingFlagId + ")");
                        }
                        FraudFlag flag = insertFlag(transactionId, "Five or more transfers within two minutes");
                        throw new SuspiciousActivityException(
                                "Suspicious transfer velocity detected on account " + accountId + " (Flag #" + flag.getFlagId() + ")");
                    }
                }
                return null;
            }
        } catch (SQLException e) {
            throw new DatabaseConnectionException("Failed to evaluate fraud rule for transaction ID: " + transactionId, e);
        }
    }

    private Integer findExistingFlagId(int transactionId) throws SQLException, DatabaseConnectionException {
        String sql = "SELECT FlagID FROM FraudFlag WHERE TransactionID = ? LIMIT 1";
        try (PreparedStatement ps = getActiveConnection().prepareStatement(sql)) {
            ps.setInt(1, transactionId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt("FlagID") : null;
            }
        }
    }

    private int countRecentTransfers(int accountId, LocalDateTime cutoff, LocalDateTime upperBound)
            throws SQLException, DatabaseConnectionException {
        String sql = "SELECT COUNT(*) FROM `Transaction` "
                + "WHERE AccountID = ? AND TransactionType = 'Transfer' AND TransactionDate >= ? AND TransactionDate <= ?";
        try (PreparedStatement ps = getActiveConnection().prepareStatement(sql)) {
            ps.setInt(1, accountId);
            ps.setTimestamp(2, Timestamp.valueOf(cutoff));
            ps.setTimestamp(3, Timestamp.valueOf(upperBound));
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        }
    }

    private FraudFlag insertFlag(int transactionId, String reason) throws SQLException, DatabaseConnectionException {
        LocalDateTime now = LocalDateTime.now();
        String sql = "INSERT INTO FraudFlag (TransactionID, Reason, FlaggedOn, Reviewed) VALUES (?, ?, ?, FALSE)";
        try (PreparedStatement ps = getActiveConnection().prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, transactionId);
            ps.setString(2, reason);
            ps.setTimestamp(3, Timestamp.valueOf(now));
            ps.executeUpdate();
            int flagId = 0;
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    flagId = keys.getInt(1);
                }
            }
            return new FraudFlag(flagId, transactionId, reason, now, false);
        }
    }

    @Override
    public List<FraudFlag> getUnreviewedFlags() throws DatabaseConnectionException {
        List<FraudFlag> flags = new ArrayList<>();
        String sql = "SELECT FlagID, TransactionID, Reason, FlaggedOn, Reviewed FROM FraudFlag WHERE Reviewed = FALSE";
        try (PreparedStatement ps = getActiveConnection().prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                flags.add(new FraudFlag(
                        rs.getInt("FlagID"),
                        rs.getInt("TransactionID"),
                        rs.getString("Reason"),
                        rs.getTimestamp("FlaggedOn").toLocalDateTime(),
                        rs.getBoolean("Reviewed")
                ));
            }
            return flags;
        } catch (SQLException e) {
            throw new DatabaseConnectionException("Failed to fetch unreviewed fraud flags", e);
        }
    }

    @Override
    public boolean reviewFlag(int flagId) throws DatabaseConnectionException {
        String checkSql = "SELECT Reviewed FROM FraudFlag WHERE FlagID = ?";
        try (PreparedStatement checkPs = getActiveConnection().prepareStatement(checkSql)) {
            checkPs.setInt(1, flagId);
            try (ResultSet rs = checkPs.executeQuery()) {
                if (!rs.next() || rs.getBoolean("Reviewed")) {
                    return false;
                }
            }
            try (PreparedStatement updatePs = getActiveConnection().prepareStatement("UPDATE FraudFlag SET Reviewed = TRUE WHERE FlagID = ?")) {
                updatePs.setInt(1, flagId);
                return updatePs.executeUpdate() > 0;
            }
        } catch (SQLException e) {
            throw new DatabaseConnectionException("Failed to review fraud flag ID: " + flagId, e);
        }
    }
}