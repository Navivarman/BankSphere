package entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class Transaction {

    private int transactionID;
    private int accountID;
    private String transactionType;
    private BigDecimal amount;
    private LocalDateTime transactionDate;
    private Integer relatedAccountID;

    public Transaction() {
    }

    // Getters and Setters

    public int getTransactionID() {
        return transactionID;
    }

    public void setTransactionID(int transactionID) {
        this.transactionID = transactionID;
    }

    public int getAccountID() {
        return accountID;
    }

    public void setAccountID(int accountID) {
        this.accountID = accountID;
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

    public Integer getRelatedAccountID() {
        return relatedAccountID;
    }

    public void setRelatedAccountID(Integer relatedAccountID) {
        this.relatedAccountID = relatedAccountID;
    }
}