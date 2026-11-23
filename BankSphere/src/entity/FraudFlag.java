package entity;

import java.time.LocalDateTime;

public class FraudFlag {

    private int flagID;
    private int transactionID;
    private String reason;
    private LocalDateTime flaggedOn;
    private boolean reviewed;

    public FraudFlag() {
    }

    public int getFlagID() {
        return flagID;
    }

    public void setFlagID(int flagID) {
        this.flagID = flagID;
    }

    public int getTransactionID() {
        return transactionID;
    }

    public void setTransactionID(int transactionID) {
        this.transactionID = transactionID;
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }

    public LocalDateTime getFlaggedOn() {
        return flaggedOn;
    }

    public void setFlaggedOn(LocalDateTime flaggedOn) {
        this.flaggedOn = flaggedOn;
    }

    public boolean isReviewed() {
        return reviewed;
    }

    public void setReviewed(boolean reviewed) {
        this.reviewed = reviewed;
    }
}