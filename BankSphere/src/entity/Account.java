package entity;

import exception.AccountFrozenException;
import exception.InsufficientBalanceException;
import exception.InvalidTransactionAmountException;
import java.math.BigDecimal;
import java.time.LocalDate;

public abstract class Account {
    private int accountId;
    private int customerId;
    private String accountType;
    private BigDecimal balance;
    private LocalDate openedDate;
    private String status;

    public Account() {
        this.balance = BigDecimal.ZERO;
        this.openedDate = LocalDate.now();
        this.status = "Active";
    }

    public Account(int accountId, int customerId, String accountType, BigDecimal balance,
                   LocalDate openedDate, String status) {
        this.accountId = accountId;
        this.customerId = customerId;
        this.accountType = accountType;
        setBalance(balance);
        this.openedDate = openedDate != null ? openedDate : LocalDate.now();
        setStatus(status != null ? status : "Active");
    }

    protected void ensureAccountActive() throws AccountFrozenException {
        if (!"Active".equalsIgnoreCase(this.status)) {
            throw new AccountFrozenException("Account " + accountId + " is " + status);
        }
    }

    protected void validatePositiveAmount(BigDecimal amount) throws InvalidTransactionAmountException {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new InvalidTransactionAmountException("Amount must be greater than zero: " + amount);
        }
    }

    public void deposit(BigDecimal amount) throws InvalidTransactionAmountException, AccountFrozenException {
        ensureAccountActive();
        validatePositiveAmount(amount);
        this.balance = this.balance.add(amount);
    }

    public void withdraw(BigDecimal amount)
            throws InvalidTransactionAmountException, AccountFrozenException, InsufficientBalanceException {
        ensureAccountActive();
        validatePositiveAmount(amount);
        if (this.balance.compareTo(amount) < 0) {
            throw new InsufficientBalanceException("Insufficient balance in account " + accountId);
        }
        this.balance = this.balance.subtract(amount);
    }

    public int getAccountId() {
        return accountId;
    }

    public void setAccountId(int accountId) {
        this.accountId = accountId;
    }

    public int getCustomerId() {
        return customerId;
    }

    public void setCustomerId(int customerId) {
        this.customerId = customerId;
    }

    public String getAccountType() {
        return accountType;
    }

    public void setAccountType(String accountType) {
        this.accountType = accountType;
    }

    public BigDecimal getBalance() {
        return balance;
    }

    public void setBalance(BigDecimal balance) {
        if (balance == null || balance.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Account balance cannot be negative");
        }
        this.balance = balance;
    }

    public LocalDate getOpenedDate() {
        return openedDate;
    }

    public void setOpenedDate(LocalDate openedDate) {
        this.openedDate = openedDate;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        if (status == null || status.isBlank()) {
            throw new IllegalArgumentException("Account status cannot be blank");
        }
        String normalized = status.trim();
        if ("Active".equalsIgnoreCase(normalized)) {
            this.status = "Active";
        } else if ("Frozen".equalsIgnoreCase(normalized)) {
            this.status = "Frozen";
        } else if ("Closed".equalsIgnoreCase(normalized)) {
            this.status = "Closed";
        } else {
            throw new IllegalArgumentException("Invalid account status: " + status + ". Expected Active, Frozen, or Closed");
        }
    }

    @Override
    public String toString() {
        return "Account{accountId=" + accountId + ", customerId=" + customerId + ", type='" + accountType
                + "', balance=" + balance + ", openedDate=" + openedDate + ", status='" + status + "'}";
    }
}