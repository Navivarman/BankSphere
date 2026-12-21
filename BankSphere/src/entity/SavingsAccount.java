package entity;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;

public class SavingsAccount extends Account {
    private BigDecimal interestRate;

    public SavingsAccount() {
        super();
        setAccountType("Savings");
        this.interestRate = new BigDecimal("0.04");
    }

    public SavingsAccount(int accountId, int customerId, BigDecimal balance, LocalDate openedDate,
                          String status, BigDecimal interestRate) {
        super(accountId, customerId, "Savings", balance, openedDate, status);
        setInterestRate(interestRate);
    }

    public BigDecimal applyMonthlyInterest() {
        BigDecimal monthlyRate = this.interestRate.divide(BigDecimal.valueOf(12), 8, RoundingMode.HALF_UP);
        BigDecimal interest = getBalance().multiply(monthlyRate).setScale(2, RoundingMode.HALF_UP);
        setBalance(getBalance().add(interest));
        return interest;
    }

    public BigDecimal getInterestRate() {
        return interestRate;
    }

    public void setInterestRate(BigDecimal interestRate) {
        if (interestRate == null || interestRate.compareTo(BigDecimal.ZERO) < 0
                || interestRate.compareTo(BigDecimal.ONE) > 0) {
            throw new IllegalArgumentException("InterestRate must be between 0 and 1");
        }
        this.interestRate = interestRate;
    }
}