package interfaceImple;

import entity.Transaction;
import exception.AccountFrozenException;
import exception.AccountNotFoundException;
import exception.DatabaseConnectionException;
import exception.InsufficientBalanceException;
import exception.InvalidTransactionAmountException;
import exception.SuspiciousActivityException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public interface ITransactionService {
    Transaction deposit(int accountId, BigDecimal amount)
            throws InvalidTransactionAmountException, AccountNotFoundException, AccountFrozenException, DatabaseConnectionException;

    Transaction withdraw(int accountId, BigDecimal amount)
            throws InvalidTransactionAmountException, AccountNotFoundException, AccountFrozenException,
            InsufficientBalanceException, DatabaseConnectionException;

    Transaction transfer(int fromAccountId, int toAccountId, BigDecimal amount)
            throws InvalidTransactionAmountException, AccountNotFoundException, AccountFrozenException,
            InsufficientBalanceException, SuspiciousActivityException, DatabaseConnectionException;

    List<Transaction> getStatement(int accountId, LocalDate fromDate, LocalDate toDate)
            throws AccountNotFoundException, DatabaseConnectionException;
}