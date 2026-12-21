package interfaceImple;

import entity.Account;
import exception.AccountFrozenException;
import exception.AccountNotFoundException;
import exception.DatabaseConnectionException;
import java.util.List;

public interface IAccountService {
    Account getAccountById(int accountId) throws AccountNotFoundException, DatabaseConnectionException;
    List<Account> getAccountsByCustomerId(int customerId) throws DatabaseConnectionException;
    Account openAccount(Account accountData) throws DatabaseConnectionException;
    boolean updateAccount(Account accountData) throws AccountNotFoundException, DatabaseConnectionException;
    boolean closeAccount(int accountId) throws AccountNotFoundException, AccountFrozenException, DatabaseConnectionException;
}