package entity;

import exception.CardExpiredException;
import java.time.LocalDate;

public class Card {
    private int cardId;
    private int accountId;
    private String cardNumberMasked;
    private LocalDate expiryDate;
    private String status;

    public Card() {
    }

    public Card(int cardId, int accountId, String cardNumberMasked, LocalDate expiryDate, String status) {
        this.cardId = cardId;
        this.accountId = accountId;
        this.cardNumberMasked = cardNumberMasked;
        this.expiryDate = expiryDate;
        this.status = status;
    }

    public boolean isExpired() {
        return expiryDate != null && expiryDate.isBefore(LocalDate.now());
    }

    public void block() {
        this.status = "Blocked";
    }

    public boolean canAuthorize() throws CardExpiredException {
        if (isExpired() || "Expired".equalsIgnoreCase(this.status)) {
            this.status = "Expired";
            throw new CardExpiredException("Card " + cardId + " expired on " + expiryDate);
        }
        return "Active".equalsIgnoreCase(this.status);
    }

    public int getCardId() {
        return cardId;
    }

    public void setCardId(int cardId) {
        this.cardId = cardId;
    }

    public int getAccountId() {
        return accountId;
    }

    public void setAccountId(int accountId) {
        this.accountId = accountId;
    }

    public String getCardNumberMasked() {
        return cardNumberMasked;
    }

    public void setCardNumberMasked(String cardNumberMasked) {
        this.cardNumberMasked = cardNumberMasked;
    }

    public LocalDate getExpiryDate() {
        return expiryDate;
    }

    public void setExpiryDate(LocalDate expiryDate) {
        this.expiryDate = expiryDate;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    @Override
    public String toString() {
        return "Card{cardId=" + cardId + ", accountId=" + accountId + ", masked='" + cardNumberMasked
                + "', expiryDate=" + expiryDate + ", status='" + status + "'}";
    }
}