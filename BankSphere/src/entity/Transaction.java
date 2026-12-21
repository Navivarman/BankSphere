package entity;

import exception.AccountFrozenException;
import exception.InsufficientBalanceException;
import exception.InvalidTransactionAmountException;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public class Transaction {
    private int transactionId;
    private int accountId;
    private String transactionType;
    private BigDecimal amount;
    private LocalDateTime transactionDate;
    private Integer relatedAccountId;

    public Transaction() {
        this.transactionDate = LocalDateTime.now();
    }

    public Transaction(int transactionId, int accountId, String transactionType, BigDecimal amount,
                       LocalDateTime transactionDate, Integer relatedAccountId) {
        this.transactionId = transactionId;
        this.accountId = accountId;
        this.transactionType = transactionType;
        setAmount(amount);
        this.transactionDate = transactionDate != null ? transactionDate : LocalDateTime.now();
        this.relatedAccountId = relatedAccountId;
    }

    public void execute() throws InvalidTransactionAmountException, AccountFrozenException, InsufficientBalanceException {
        validateStrictlyPositiveAmount();
    }

    public void reverse() throws InvalidTransactionAmountException {
        validateStrictlyPositiveAmount();
    }

    protected void validateStrictlyPositiveAmount() throws InvalidTransactionAmountException {
        if (this.amount == null || this.amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new InvalidTransactionAmountException("Transaction amount must be strictly positive");
        }
    }

    public int getTransactionId() {
        return transactionId;
    }

    public void setTransactionId(int transactionId) {
        this.transactionId = transactionId;
    }

    public int getAccountId() {
        return accountId;
    }

    public void setAccountId(int accountId) {
        this.accountId = accountId;
    }

    public String getTransactionType() {
        return transactionType;
    }

    public void setTransactionType(String transactionType) {
        this.transactionType = transactionType;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public LocalDateTime getTransactionDate() {
        return transactionDate;
    }

    public void setTransactionDate(LocalDateTime transactionDate) {
        this.transactionDate = transactionDate;
    }

    public Integer getRelatedAccountId() {
        return relatedAccountId;
    }

    public void setRelatedAccountId(Integer relatedAccountId) {
        this.relatedAccountId = relatedAccountId;
    }

    @Override
    public String toString() {
        return "Transaction{transactionId=" + transactionId + ", accountId=" + accountId
                + ", type='" + transactionType + "', amount=" + amount
                + ", date=" + transactionDate + ", relatedAccountId=" + relatedAccountId + "}";
    }
}