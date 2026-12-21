package entity;

import java.time.LocalDateTime;

public class FraudFlag {
    private int flagId;
    private int transactionId;
    private String reason;
    private LocalDateTime flaggedOn;
    private boolean reviewed;

    public FraudFlag() {
        this.flaggedOn = LocalDateTime.now();
        this.reviewed = false;
    }

    public FraudFlag(int flagId, int transactionId, String reason, LocalDateTime flaggedOn, boolean reviewed) {
        this.flagId = flagId;
        this.transactionId = transactionId;
        this.reason = reason;
        this.flaggedOn = flaggedOn != null ? flaggedOn : LocalDateTime.now();
        this.reviewed = reviewed;
    }

    public void markReviewed() {
        if (this.reviewed) {
            throw new IllegalStateException("FraudFlag " + flagId + " has already been reviewed");
        }
        this.reviewed = true;
    }

    public int getFlagId() {
        return flagId;
    }

    public void setFlagId(int flagId) {
        this.flagId = flagId;
    }

    public int getTransactionId() {
        return transactionId;
    }

    public void setTransactionId(int transactionId) {
        this.transactionId = transactionId;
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

    @Override
    public String toString() {
        return "FraudFlag{flagId=" + flagId + ", transactionId=" + transactionId + ", reason='" + reason
                + "', flaggedOn=" + flaggedOn + ", reviewed=" + reviewed + "}";
    }
}