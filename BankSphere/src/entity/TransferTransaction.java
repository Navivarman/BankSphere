package entity;

import exception.AccountFrozenException;
import exception.InsufficientBalanceException;
import exception.InvalidTransactionAmountException;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public class TransferTransaction extends Transaction {
    private Account sourceAccount;
    private Account destinationAccount;

    public TransferTransaction() {
        super();
        setTransactionType("Transfer");
    }

    public TransferTransaction(int transactionId, Account sourceAccount, Account destinationAccount,
                               BigDecimal amount, LocalDateTime transactionDate) {
        super(transactionId,
                sourceAccount != null ? sourceAccount.getAccountId() : 0,
                "Transfer",
                amount,
                transactionDate,
                destinationAccount != null ? destinationAccount.getAccountId() : null);
        this.sourceAccount = sourceAccount;
        this.destinationAccount = destinationAccount;
    }

    @Override
    public void execute() throws InvalidTransactionAmountException, AccountFrozenException, InsufficientBalanceException {
        validateStrictlyPositiveAmount();
        if (sourceAccount == null || destinationAccount == null
                || sourceAccount.getAccountId() == destinationAccount.getAccountId()) {
            throw new IllegalArgumentException("Source and destination accounts must be different");
        }
        if (!"Active".equalsIgnoreCase(destinationAccount.getStatus())) {
            throw new AccountFrozenException("Account " + destinationAccount.getAccountId() + " is " + destinationAccount.getStatus());
        }
        sourceAccount.withdraw(getAmount());
        destinationAccount.deposit(getAmount());
    }

    public Account getSourceAccount() {
        return sourceAccount;
    }

    public void setSourceAccount(Account sourceAccount) {
        this.sourceAccount = sourceAccount;
        if (sourceAccount != null) {
            setAccountId(sourceAccount.getAccountId());
        }
    }

    public Account getDestinationAccount() {
        return destinationAccount;
    }

    public void setDestinationAccount(Account destinationAccount) {
        this.destinationAccount = destinationAccount;
        if (destinationAccount != null) {
            setRelatedAccountId(destinationAccount.getAccountId());
        }
    }
}