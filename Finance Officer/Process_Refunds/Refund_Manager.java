package Process_Refunds;

import Review_Verify_Payment.Payment;
import Review_Verify_Payment.Payment_Manager;

import java.io.File;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class Refund_Manager {

    private static final String DELIMITER = "\\|";
    private final String filePath;
    private final ArrayList<Refund> refundList;
    private final Payment_Manager paymentManager;

    public Refund_Manager(String filePath, Payment_Manager paymentManager) {
        this.filePath = filePath;
        this.paymentManager = paymentManager;
        this.refundList = new ArrayList<>();
        loadFromFile();
    }

    private void loadFromFile() {
        refundList.clear();
        File file = new File(filePath);
        if (!file.exists()) return;

        try {
            List<String> lines = Files.readAllLines(Paths.get(filePath));
            for (String line : lines) {
                if (line.trim().isEmpty()) continue;
                Refund r = parseLine(line);
                if (r != null) refundList.add(r);
            }
        } catch (IOException e) {
            System.err.println("Failed to load refunds: " + e.getMessage());
        }
    }

    private Refund parseLine(String line) {
        String[] parts = line.split(DELIMITER, -1);
        if (parts.length < 10) {
            System.err.println("Skipping malformed refund line: " + line);
            return null;
        }

        try {
            String refundId     = parts[0].trim();
            String paymentId    = parts[1].trim();
            String eventId      = parts[2].trim();
            String eventName    = parts[3].trim();
            String payerName    = parts[4].trim();
            BigDecimal amount   = new BigDecimal(parts[5].trim());
            LocalDate reqDate   = LocalDate.parse(parts[6].trim());
            String reason       = parts[7].trim();
            Refund.Status status =
                    Refund.Status.valueOf(parts[8].trim().toUpperCase());
            String rejectReason = parts[9].trim();

            Refund r = new Refund(refundId, paymentId, eventId, eventName,
                    payerName, amount, reqDate, reason);
            r.setStatus(status);
            r.setRejectReason(rejectReason);
            return r;
        } catch (Exception ex) {
            System.err.println("Skipping bad refund line: " + line
                    + " (" + ex.getMessage() + ")");
            return null;
        }
    }

    private void saveToFile() {
        List<String> lines = new ArrayList<>();
        for (Refund r : refundList) {
            lines.add(String.join("|",
                    r.getRefundId(),
                    r.getPaymentId(),
                    r.getEventId(),
                    r.getEventName(),
                    r.getPayerName(),
                    r.getAmount().toPlainString(),
                    r.getRequestDate().toString(),
                    r.getReason(),
                    r.getStatus().name(),
                    r.getRejectReason()
            ));
        }
        try {
            Files.write(Paths.get(filePath), lines);
        } catch (IOException e) {
            System.err.println("Failed to save refunds: " + e.getMessage());
        }
    }

    public void addRefund(Refund refund) {
        if (refund == null) throw new IllegalArgumentException("Refund cannot be null");
        if (getRefundById(refund.getRefundId()) != null) {
            throw new IllegalArgumentException(
                    "Duplicate refund ID: " + refund.getRefundId());
        }
        refundList.add(refund);
        saveToFile();
    }

    public List<Refund> getAllRefunds() { return new ArrayList<>(refundList); }

    public Refund getRefundById(String refundId) {
        for (Refund r : refundList) {
            if (r.getRefundId().equals(refundId)) return r;
        }
        return null;
    }

    public List<Refund> getRefundsByStatus(Refund.Status status) {
        List<Refund> out = new ArrayList<>();
        for (Refund r : refundList) {
            if (r.getStatus() == status) out.add(r);
        }
        return out;
    }

    public List<Refund> getRefundsByEvent(String eventId) {
        List<Refund> out = new ArrayList<>();
        for (Refund r : refundList) {
            if (r.getEventId().equals(eventId)) out.add(r);
        }
        return out;
    }

    public Payment getOriginalPayment(String paymentId) {
        return paymentManager.getPaymentByID(paymentId);
    }

    public String checkEligibility(Refund r) {
        if (r == null) return "Refund record is missing";
        if (!r.isPending())
            return "Refund already processed (" + r.getStatus() + ")";

        Payment p = paymentManager.getPaymentByID(r.getPaymentId());
        if (p == null)
            return "Original payment not found (" + r.getPaymentId() + ")";
        if (!p.isVerified())
            return "Original payment is not VERIFIED (current: "
                    + p.getStatus().name() + ")";
        if (r.getAmount().compareTo(p.getAmount()) > 0)
            return "Refund amount exceeds paid amount ("
                    + r.getAmount().toPlainString() + " > "
                    + p.getAmount().toPlainString() + ")";

        for (Refund other : refundList) {
            if (other != r
                    && other.getPaymentId().equals(r.getPaymentId())
                    && other.isApproved()) {
                return "Payment already refunded (refund "
                        + other.getRefundId() + " is APPROVED)";
            }
        }
        return null;
    }

    public void approveRefund(String refundId) {
        Refund r = getRefundById(refundId);
        if (r == null) throw new IllegalArgumentException("Refund not found: " + refundId);

        String ineligible = checkEligibility(r);
        if (ineligible != null)
            throw new IllegalStateException("Not eligible: " + ineligible);

        r.setStatus(Refund.Status.APPROVED);
        r.setRejectReason("");
        saveToFile();
    }

    public void approveRefund(String refundId, BigDecimal approvedAmount) {
        Refund r = getRefundById(refundId);
        if (r == null) throw new IllegalArgumentException("Refund not found: " + refundId);
        if (approvedAmount == null
                || approvedAmount.compareTo(BigDecimal.ZERO) <= 0)
            throw new IllegalArgumentException("Approved amount must be > 0");

        String ineligible = checkEligibility(r);
        if (ineligible != null)
            throw new IllegalStateException("Not eligible: " + ineligible);

        Payment p = paymentManager.getPaymentByID(r.getPaymentId());
        if (p != null && approvedAmount.compareTo(p.getAmount()) > 0)
            throw new IllegalArgumentException(
                    "Approved amount exceeds paid amount: "
                            + p.getAmount().toPlainString());

        r.setAmount(approvedAmount);
        r.setStatus(Refund.Status.APPROVED);
        r.setRejectReason("");
        saveToFile();
    }

    public void rejectRefund(String refundId, String reason) {
        Refund r = getRefundById(refundId);
        if (r == null) throw new IllegalArgumentException("Refund not found: " + refundId);
        if (!r.isPending())
            throw new IllegalStateException(
                    "Cannot reject refund in status: " + r.getStatus());
        if (reason == null || reason.trim().isEmpty())
            throw new IllegalArgumentException("Reject reason cannot be empty");

        r.setStatus(Refund.Status.REJECTED);
        r.setRejectReason(reason.trim());
        saveToFile();
    }

    public BigDecimal getTotalApprovedAmountForEvent(String eventId) {
        BigDecimal total = BigDecimal.ZERO;
        for (Refund r : refundList) {
            if (r.getEventId().equals(eventId) && r.isApproved()) {
                total = total.add(r.getAmount());
            }
        }
        return total;
    }

    public BigDecimal getTotalApprovedAmount() {
        BigDecimal total = BigDecimal.ZERO;
        for (Refund r : refundList) {
            if (r.isApproved()) total = total.add(r.getAmount());
        }
        return total;
    }

    public int countByStatus(Refund.Status status) {
        int count = 0;
        for (Refund r : refundList) {
            if (r.getStatus() == status) count++;
        }
        return count;
    }

    public void reload() { loadFromFile(); }
}