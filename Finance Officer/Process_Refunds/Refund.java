package Process_Refunds;

import java.math.BigDecimal;
import java.time.LocalDate;

public class Refund {

    public enum Status {
        PENDING, APPROVED, REJECTED
    }

    private String refundId;
    private String paymentId;
    private String eventId;
    private String eventName;
    private String payerName;
    private BigDecimal amount;
    private LocalDate requestDate;
    private String reason;
    private Status status;
    private String rejectReason;

    public Refund(String refundId, String paymentId, String eventId,
                  String eventName, String payerName, BigDecimal amount,
                  LocalDate requestDate, String reason) {
        this.refundId     = refundId;
        this.paymentId    = paymentId;
        this.eventId      = eventId;
        this.eventName    = eventName;
        this.payerName    = payerName;
        this.amount       = (amount == null) ? BigDecimal.ZERO : amount;
        this.requestDate  = requestDate;
        this.reason       = (reason == null) ? "" : reason;
        this.status       = Status.PENDING;
        this.rejectReason = "";
    }

    public String getRefundId()    { return refundId; }
    public String getPaymentId()   { return paymentId; }
    public String getEventId()     { return eventId; }
    public String getEventName()   { return eventName; }
    public String getPayerName()   { return payerName; }
    public BigDecimal getAmount()  { return amount; }
    public LocalDate getRequestDate() { return requestDate; }
    public String getReason()      { return reason; }
    public Status getStatus()      { return status; }
    public String getRejectReason() { return rejectReason; }

    public void setAmount(BigDecimal amount) {
        this.amount = (amount == null) ? BigDecimal.ZERO : amount;
    }
    public void setStatus(Status status)       { this.status = status; }
    public void setRejectReason(String reason) { this.rejectReason = (reason == null) ? "" : reason; }

    public boolean isPending()  { return status == Status.PENDING; }
    public boolean isApproved() { return status == Status.APPROVED; }
    public boolean isRejected() { return status == Status.REJECTED; }

    @Override
    public String toString() {
        return "Refund{" + refundId + ", " + paymentId + ", " + payerName
                + ", " + amount + ", " + status + "}";
    }
}