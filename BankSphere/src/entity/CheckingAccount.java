package entity;

import exception.AccountFrozenException;
import exception.InsufficientBalanceException;
import exception.InvalidTransactionAmountException;
import java.math.BigDecimal;
import java.time.LocalDate;

public class CheckingAccount extends Account {
    private BigDecimal overdraftLimit;
    private BigDecimal overdraftUsed;

    public CheckingAccount() {
        super();
        setAccountType("Checking");
        this.overdraftLimit = new BigDecimal("1000.00");
        this.overdraftUsed = BigDecimal.ZERO;
    }

    public CheckingAccount(int accountId, int customerId, BigDecimal balance, LocalDate openedDate,
                           String status, BigDecimal overdraftLimit) {
        super(accountId, customerId, "Checking", balance, openedDate, status);
        setOverdraftLimit(overdraftLimit);
        this.overdraftUsed = BigDecimal.ZERO;
    }

    @Override
    public void deposit(BigDecimal amount) throws InvalidTransactionAmountException, AccountFrozenException {
        ensureAccountActive();
        validatePositiveAmount(amount);
        if (this.overdraftUsed.compareTo(BigDecimal.ZERO) > 0) {
            if (amount.compareTo(this.overdraftUsed) <= 0) {
                this.overdraftUsed = this.overdraftUsed.subtract(amount);
                return;
            }
            BigDecimal surplus = amount.subtract(this.overdraftUsed);
            this.overdraftUsed = BigDecimal.ZERO;
            setBalance(getBalance().add(surplus));
            return;
        }
        setBalance(getBalance().add(amount));
    }

    @Override
    public void withdraw(BigDecimal amount)
            throws InvalidTransactionAmountException, AccountFrozenException, InsufficientBalanceException {
        ensureAccountActive();
        validatePositiveAmount(amount);
        BigDecimal remainingOverdraft = this.overdraftLimit.subtract(this.overdraftUsed);
        BigDecimal availableFunds = getBalance().add(remainingOverdraft);
        if (amount.compareTo(availableFunds) > 0) {
            throw new InsufficientBalanceException(
                    "Amount exceeds balance and overdraft limit for account " + getAccountId());
        }
        if (amount.compareTo(getBalance()) <= 0) {
            setBalance(getBalance().subtract(amount));
        } else {
            BigDecimal overdraftNeeded = amount.subtract(getBalance());
            setBalance(BigDecimal.ZERO);
            this.overdraftUsed = this.overdraftUsed.add(overdraftNeeded);
        }
    }

    public BigDecimal getOverdraftLimit() {
        return overdraftLimit;
    }

    public BigDecimal getOverdraftUsed() {
        return overdraftUsed;
    }

    public void setOverdraftLimit(BigDecimal overdraftLimit) {
        if (overdraftLimit == null || overdraftLimit.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("OverdraftLimit cannot be negative");
        }
        this.overdraftLimit = overdraftLimit;
    }

    @Override
    public String toString() {
        return "CheckingAccount{accountId=" + getAccountId() + ", customerId=" + getCustomerId()
                + ", balance=" + getBalance() + ", overdraftLimit=" + overdraftLimit
                + ", overdraftUsed=" + overdraftUsed + ", openedDate=" + getOpenedDate()
                + ", status='" + getStatus() + "'}";
    }
}