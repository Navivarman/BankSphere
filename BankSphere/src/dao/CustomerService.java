package dao;

import entity.Customer;
import exception.DatabaseConnectionException;
import exception.DuplicateCustomerException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import interfaceImple.ICustomerService;
import util.DBConnection;

public class CustomerService implements ICustomerService {
    public static Connection connection;

    public CustomerService() throws DatabaseConnectionException {
        connection = DBConnection.getConnection();
    }

    private Connection getActiveConnection() throws DatabaseConnectionException {
        connection = DBConnection.getConnection();
        return connection;
    }

    private void validateCustomer(Customer customerData) {
        if (customerData == null) {
            throw new IllegalArgumentException("Customer data cannot be null");
        }
        if (customerData.getFirstName() == null || customerData.getFirstName().isBlank()) {
            throw new IllegalArgumentException("First name is required");
        }
        if (customerData.getLastName() == null || customerData.getLastName().isBlank()) {
            throw new IllegalArgumentException("Last name is required");
        }
        if (customerData.getEmail() == null || customerData.getEmail().isBlank() || !customerData.getEmail().contains("@")) {
            throw new IllegalArgumentException("A valid email address is required");
        }
        if (customerData.getNationalId() == null || customerData.getNationalId().isBlank()) {
            throw new IllegalArgumentException("National ID is required");
        }
    }

    @Override
    public Customer getCustomerById(int customerId) throws DatabaseConnectionException {
        String sql = "SELECT CustomerID, FirstName, LastName, Email, NationalID FROM Customer WHERE CustomerID = ?";
        try (PreparedStatement ps = getActiveConnection().prepareStatement(sql)) {
            ps.setInt(1, customerId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapCustomer(rs) : null;
            }
        } catch (SQLException e) {
            throw new DatabaseConnectionException("Failed to fetch customer by ID: " + customerId, e);
        }
    }

    @Override
    public Customer getCustomerByNationalId(String nationalId) throws DatabaseConnectionException {
        String sql = "SELECT CustomerID, FirstName, LastName, Email, NationalID FROM Customer WHERE NationalID = ?";
        try (PreparedStatement ps = getActiveConnection().prepareStatement(sql)) {
            ps.setString(1, nationalId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapCustomer(rs) : null;
            }
        } catch (SQLException e) {
            throw new DatabaseConnectionException("Failed to fetch customer by NationalID: " + nationalId, e);
        }
    }

    @Override
    public Customer registerCustomer(Customer customerData) throws DuplicateCustomerException, DatabaseConnectionException {
        validateCustomer(customerData);
        if (getCustomerByNationalId(customerData.getNationalId().trim()) != null) {
            throw new DuplicateCustomerException("NationalID already exists: " + customerData.getNationalId());
        }
        String sql = "INSERT INTO Customer (FirstName, LastName, Email, NationalID) VALUES (?, ?, ?, ?)";
        try (PreparedStatement ps = getActiveConnection().prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, customerData.getFirstName().trim());
            ps.setString(2, customerData.getLastName().trim());
            ps.setString(3, customerData.getEmail().trim());
            ps.setString(4, customerData.getNationalId().trim());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    customerData.setCustomerId(keys.getInt(1));
                }
            }
            return customerData;
        } catch (SQLException e) {
            if (e.getErrorCode() == 1062) {
                throw new DuplicateCustomerException("Duplicate Email or NationalID: " + customerData.getNationalId(), e);
            }
            throw new DatabaseConnectionException("Failed to register customer", e);
        }
    }

    @Override
    public boolean updateCustomer(Customer customerData) throws DatabaseConnectionException {
        validateCustomer(customerData);
        String sql = "UPDATE Customer SET FirstName = ?, LastName = ?, Email = ?, NationalID = ? WHERE CustomerID = ?";
        try (PreparedStatement ps = getActiveConnection().prepareStatement(sql)) {
            ps.setString(1, customerData.getFirstName().trim());
            ps.setString(2, customerData.getLastName().trim());
            ps.setString(3, customerData.getEmail().trim());
            ps.setString(4, customerData.getNationalId().trim());
            ps.setInt(5, customerData.getCustomerId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            if (e.getErrorCode() == 1062) {
                throw new IllegalArgumentException("Email or NationalID already belongs to another customer");
            }
            throw new DatabaseConnectionException("Failed to update customer ID: " + customerData.getCustomerId(), e);
        }
    }

    @Override
    public boolean deleteCustomer(int customerId) throws DatabaseConnectionException {
        String checkSql = "SELECT COUNT(*) FROM Account WHERE CustomerID = ?";
        try (PreparedStatement checkPs = getActiveConnection().prepareStatement(checkSql)) {
            checkPs.setInt(1, customerId);
            try (ResultSet rs = checkPs.executeQuery()) {
                if (rs.next() && rs.getInt(1) > 0) {
                    throw new IllegalStateException("Cannot delete customer " + customerId + " because they have existing accounts");
                }
            }
        } catch (SQLException e) {
            throw new DatabaseConnectionException("Failed to check accounts for customer ID: " + customerId, e);
        }

        String sql = "DELETE FROM Customer WHERE CustomerID = ?";
        try (PreparedStatement ps = getActiveConnection().prepareStatement(sql)) {
            ps.setInt(1, customerId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DatabaseConnectionException("Failed to delete customer ID: " + customerId, e);
        }
    }

    @Override
    public List<Customer> getAllCustomers() throws DatabaseConnectionException {
        List<Customer> customers = new ArrayList<>();
        String sql = "SELECT CustomerID, FirstName, LastName, Email, NationalID FROM Customer";
        try (PreparedStatement ps = getActiveConnection().prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                customers.add(mapCustomer(rs));
            }
            return customers;
        } catch (SQLException e) {
            throw new DatabaseConnectionException("Failed to list customers", e);
        }
    }

    private Customer mapCustomer(ResultSet rs) throws SQLException {
        return new Customer(
                rs.getInt("CustomerID"),
                rs.getString("FirstName"),
                rs.getString("LastName"),
                rs.getString("Email"),
                rs.getString("NationalID")
        );
    }
}
