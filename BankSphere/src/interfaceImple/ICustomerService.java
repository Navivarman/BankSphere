package interfaceImple;

import entity.Customer;
import exception.DatabaseConnectionException;
import exception.DuplicateCustomerException;
import java.util.List;

public interface ICustomerService {
    Customer getCustomerById(int customerId) throws DatabaseConnectionException;
    Customer getCustomerByNationalId(String nationalId) throws DatabaseConnectionException;
    Customer registerCustomer(Customer customerData) throws DuplicateCustomerException, DatabaseConnectionException;
    boolean updateCustomer(Customer customerData) throws DatabaseConnectionException;
    boolean deleteCustomer(int customerId) throws DatabaseConnectionException;
    List<Customer> getAllCustomers() throws DatabaseConnectionException;
}