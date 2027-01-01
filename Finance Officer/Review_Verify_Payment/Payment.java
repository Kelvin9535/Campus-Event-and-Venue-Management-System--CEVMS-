package Review_Verify_Payment;

import java.math.BigDecimal;
import java.time.LocalDate;

public class Payment {

    public enum Status {
        PENDING, VERIFIED, REJECTED
    }
    private String paymentId;
    private String eventId;
    private String eventName;
    private String payerName;
    private BigDecimal amount;
    private LocalDate date;
    private String method;
    private Status status;
    private String rejectReason;

    public Payment(String paymentId, String eventId, String eventName, String payerName, BigDecimal amount, LocalDate date, String method){
        this.paymentId = paymentId;
        this.eventId = eventId;
        this.eventName = eventName;
        this.payerName = payerName;
        this.amount = amount;
        this.date = date;
        this.method = method;
        this.status = Status.PENDING;
        this.rejectReason = "";
    }

    public String getPaymentId(){
        return paymentId;
    }

    public String getEventId() {
        return eventId;
    }

    public String getEventName() {
        return eventName;
    }

    public String getPayerName() {
        return payerName;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public LocalDate getDate() {
        return date;
    }

    public String getMethod(){
        return method;
    }

    public Status getStatus(){
        return status;
    }

    public String getRejectReason() {
        return rejectReason;
    }

    public void setStatus(Status status) {
        this.status = status;
    }

    public void setRejectReason(String reason) {
        this.rejectReason = (reason == null) ? "":reason;
    }

    public boolean isPending(){
        return status == Status.PENDING;
    }

    public boolean isVerified(){
        return status == Status.VERIFIED;
    }

    public boolean isRejected(){
        return status == Status.REJECTED;
    }

    @Override
    public String toString(){
        return "Payment{" + paymentId + ", " + eventName + ", " + payerName + ", " + amount + ", " + status + "}";
    }
}
