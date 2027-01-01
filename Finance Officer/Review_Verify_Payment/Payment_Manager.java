package Review_Verify_Payment;

import java.io.*;
import java.math.BigDecimal;
import java.nio.file.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class Payment_Manager {
    private static final String DELIMITER = "\\|";
    private final String filePath;
    private final ArrayList<Payment> paymentList;

    public Payment_Manager(String filePath) {
        this.filePath = filePath;
        this.paymentList = new ArrayList<>();
        loadFromFile();
    }

    private void loadFromFile() {
        paymentList.clear();
        File file = new File(filePath);
        if (!file.exists()) return;

        try {
            List<String> lines = Files.readAllLines(Paths.get(filePath));
            for (String line : lines) {
                if (line.trim().isEmpty()) continue;
                Payment p = parseLine(line);
                if (p != null) paymentList.add(p);
            }
        } catch (IOException e) {
            System.err.println("Failed to load payments: " + e.getMessage());
        }
    }

    private Payment parseLine(String line) {
        String[] parts = line.split(DELIMITER, -1);
        if (parts.length < 8) {
            System.err.println("Skipping malformed line: " + line);
            return null;
        }

        String paymentId   = parts[0].trim();
        String eventId     = parts[1].trim();
        String eventName   = parts[2].trim();
        String payerName   = parts[3].trim();
        BigDecimal amount  = new BigDecimal(parts[4].trim());
        LocalDate date     = LocalDate.parse(parts[5].trim());
        String method      = parts[6].trim();
        String statusStr   = parts[7].trim();
        String rejectReason = (parts.length > 8) ? parts[8].trim() : "";

        Payment p = new Payment(paymentId, eventId, eventName,
                payerName, amount, date, method);
        p.setStatus(Payment.Status.valueOf(statusStr));
        p.setRejectReason(rejectReason);
        return p;
    }

    private void saveToFile() {
        List<String> lines = new ArrayList<>();
        for (Payment p : paymentList) {
            lines.add(String.join("|",
                    p.getPaymentId(),
                    p.getEventId(),
                    p.getEventName(),
                    p.getPayerName(),
                    String.format("%.2f", p.getAmount()),
                    p.getDate().toString(),
                    p.getMethod(),
                    p.getStatus().name(),
                    p.getRejectReason()
            ));
        }
        try {
            Files.write(Paths.get(filePath), lines);
        } catch (IOException e) {
            System.err.println("Failed to save payments: " + e.getMessage());
        }
    }

    public void addPayment(Payment payment){
        if (payment == null){
            throw new IllegalArgumentException("Payment cannot be null");
        }
        if (getPaymentByID(payment.getPaymentId()) != null){
            throw new IllegalArgumentException("Duplicate payment ID: " + payment.getPaymentId());
        }
        paymentList.add(payment);
        saveToFile();
    }

    public List<Payment> getAllPayments(){
        return new ArrayList<>(paymentList);
    }

    public Payment getPaymentByID(String paymentId){
        for (Payment p : paymentList){
            if (p.getPaymentId().equals(paymentId)) return p;
        }
        return null;
    }

    public List<Payment> getPaymentsByStatus(Payment.Status status){
        List<Payment> result = new ArrayList<>();
        for (Payment p : paymentList){
            if (p.getStatus() == status) result.add(p);
        }
        return result;
    }

    public List<Payment> getPaymentsByEvent(String eventId){
        List<Payment> result = new ArrayList<>();
        for (Payment p : paymentList){
            if (p.getEventId().equals(eventId)) result.add(p);
        }
        return result;
    }

    public void verifyPayment(String paymentId){
        Payment p = getPaymentByID(paymentId);
        if (p == null){
            throw new IllegalArgumentException("Payment not found: " + paymentId);
        }
        if (!p.isPending()){
            throw new IllegalStateException("Cannot verify payment in status: " + p.getStatus());
        }
        p.setStatus(Payment.Status.VERIFIED);
        p.setRejectReason("");
        saveToFile();
    }

    public void rejectPayment(String paymentId, String reason){
        Payment p = getPaymentByID(paymentId);
        if (p == null){
            throw new IllegalArgumentException("Payment not found: " + paymentId);
        }
        if (!p.isPending()){
            throw new IllegalStateException("Cannot reject payment in status: " + p.getStatus());
        }
        if (reason == null || reason.trim().isEmpty()){
            throw new IllegalArgumentException("Reject reason cannot be empty");
        }
        p.setStatus(Payment.Status.REJECTED);
        p.setRejectReason(reason.trim());
        saveToFile();
    }

    public BigDecimal getTotalVerifiedAmountForEvent(String eventId){
        BigDecimal total = BigDecimal.ZERO;
        for (Payment p : paymentList){
            if (p.isVerified()){
                total = total.add(p.getAmount());
            }
        }
        return total;
    }

    public BigDecimal getTotalVerifiedAmount(){
        BigDecimal total = BigDecimal.ZERO;
        for (Payment p : paymentList){
            if (p.isVerified()) total = total.add(p.getAmount());
        }
        return total;
    }

    public int countByStatus(Payment.Status status){
        int count = 0;
        for (Payment p : paymentList){
            if (p.getStatus() == status) count++;
        }
        return count;
    }

    public void reload() {
        loadFromFile();
    }
}
