package dao;

import exception.DatabaseConnectionException;
import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.SQLException;
import util.DBConnection;

public class DatabaseContext {
    public static Connection connection;

    public DatabaseContext() throws DatabaseConnectionException {
        connection = DBConnection.getConnection();
    }

    public boolean isConnected() throws DatabaseConnectionException {
        try {
            connection = DBConnection.getConnection();
            return connection != null && !connection.isClosed() && connection.isValid(3);
        } catch (SQLException e) {
            throw new DatabaseConnectionException("Database connection check failed", e);
        }
    }

    public String getMetadataSummary() throws DatabaseConnectionException {
        try {
            connection = DBConnection.getConnection();
            DatabaseMetaData meta = connection.getMetaData();
            return meta.getDatabaseProductName() + " " + meta.getDatabaseProductVersion() + " (" + meta.getURL() + ")";
        } catch (SQLException e) {
            throw new DatabaseConnectionException("Failed to read database metadata", e);
        }
    }
}