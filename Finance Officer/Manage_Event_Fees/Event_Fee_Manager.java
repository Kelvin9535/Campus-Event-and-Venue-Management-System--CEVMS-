package Manage_Event_Fees;

import java.io.File;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

public class Event_Fee_Manager {

    private static final String DELIMITER = "\\|";
    private final String filePath;
    private final ArrayList<Event_Fees> eventFeeList;
    private EventLookup eventLookup;

    public interface EventLookup {
        ApprovedEventInfo getApprovedEvent(String eventId);
    }

    public static class ApprovedEventInfo {
        public final String eventId;
        public final String eventName;
        public final BigDecimal fee;

        public ApprovedEventInfo(String eventId, String eventName, BigDecimal fee) {
            this.eventId   = eventId;
            this.eventName = eventName;
            this.fee       = fee;
        }
    }

    /** In-memory only (no file persistence). */
    public Event_Fee_Manager() {
        this.filePath = null;
        this.eventFeeList = new ArrayList<>();
    }

    /** With file persistence — loads existing fees on construction. */
    public Event_Fee_Manager(String filePath) {
        this.filePath = filePath;
        this.eventFeeList = new ArrayList<>();
        loadFromFile();
    }

    /** With file persistence + Event_Manager lookup. */
    public Event_Fee_Manager(String filePath, EventLookup lookup) {
        this.filePath = filePath;
        this.eventFeeList = new ArrayList<>();
        this.eventLookup = lookup;
        loadFromFile();
    }

    public void setEventLookup(EventLookup lookup) {
        this.eventLookup = lookup;
    }

    private void loadFromFile() {
        eventFeeList.clear();
        if (filePath == null) return;
        File file = new File(filePath);
        if (!file.exists()) return;

        try {
            List<String> lines = Files.readAllLines(Paths.get(filePath));
            for (String line : lines) {
                if (line.trim().isEmpty()) continue;
                Event_Fees fee = parseLine(line);
                if (fee != null) eventFeeList.add(fee);
            }
        } catch (IOException e) {
            System.err.println("Failed to load event fees: " + e.getMessage());
        }
    }

    private Event_Fees parseLine(String line) {
        String[] parts = line.split(DELIMITER, -1);
        if (parts.length < 3) {
            System.err.println("Skipping malformed fee line: " + line);
            return null;
        }
        try {
            String eventId   = parts[0].trim();
            String eventName = parts[1].trim();
            BigDecimal fee   = new BigDecimal(parts[2].trim());

            Event_Fees f = new Event_Fees();
            f.setEventId(eventId);
            f.setEventName(eventName);
            f.setRegistrationFee(fee);
            return f;
        } catch (Exception ex) {
            System.err.println("Skipping bad fee line: " + line
                    + " (" + ex.getMessage() + ")");
            return null;
        }
    }

    private void saveToFile() {
        if (filePath == null) return;
        List<String> lines = new ArrayList<>();
        for (Event_Fees f : eventFeeList) {
            lines.add(String.join("|",
                    f.getEventId(),
                    f.getEventName(),
                    f.getRegistrationFee() == null
                            ? "0"
                            : f.getRegistrationFee().toPlainString()
            ));
        }
        try {
            Files.write(Paths.get(filePath), lines);
        } catch (IOException e) {
            System.err.println("Failed to save event fees: " + e.getMessage());
        }
    }

    /** Create a fee from an approved event (uses EventLookup). */
    public void setEventFee(String eventId) {
        if (eventId == null || eventId.isBlank())
            throw new IllegalArgumentException("Event ID cannot be null or blank");
        if (eventLookup == null)
            throw new IllegalStateException(
                    "Event lookup not configured. Use setEventLookup(...) or " +
                            "setEventFee(Event_Fees) directly.");

        ApprovedEventInfo ev = eventLookup.getApprovedEvent(eventId);
        if (ev == null)
            throw new IllegalArgumentException(
                    "Event not found or not approved: " + eventId);

        for (Event_Fees current : eventFeeList) {
            if (current.getEventId().equals(eventId))
                throw new IllegalStateException(
                        "Fee already set for event: " + eventId);
        }

        Event_Fees newFee = new Event_Fees();
        newFee.setEventId(ev.eventId);
        newFee.setEventName(ev.eventName);
        newFee.setRegistrationFee(ev.fee);
        eventFeeList.add(newFee);
        saveToFile();
    }

    /** Add a fully-built fee directly. */
    public void setEventFee(Event_Fees fee) {
        if (fee == null)
            throw new IllegalArgumentException("Fee cannot be null");
        if (fee.getEventId() == null || fee.getEventId().isBlank())
            throw new IllegalArgumentException("Event ID cannot be blank");
        if (fee.getRegistrationFee() == null
                || fee.getRegistrationFee().compareTo(BigDecimal.ZERO) < 0)
            throw new IllegalArgumentException("Fee amount must be >= 0");

        for (Event_Fees current : eventFeeList) {
            if (current.getEventId().equals(fee.getEventId()))
                throw new IllegalStateException(
                        "Fee already set for event: " + fee.getEventId());
        }
        eventFeeList.add(fee);
        saveToFile();
    }

    public void updateEventFee(String eventId, BigDecimal newAmount) {
        if (eventId == null || eventId.trim().isEmpty())
            throw new IllegalArgumentException("Event ID cannot be empty");
        if (newAmount == null || newAmount.compareTo(BigDecimal.ZERO) < 0)
            throw new IllegalArgumentException("Fee amount cannot be negative");

        for (Event_Fees current : eventFeeList) {
            if (current.getEventId().equals(eventId)) {
                current.setRegistrationFee(newAmount);
                saveToFile();
                return;
            }
        }
        throw new IllegalArgumentException(
                "No fee found for event '" + eventId + "'");
    }

    public ArrayList<Event_Fees> getEventFeeList() {
        return new ArrayList<>(eventFeeList);
    }

    public Event_Fees getFeeByEventId(String eventId) {
        if (eventId == null) return null;
        for (Event_Fees f : eventFeeList) {
            if (f.getEventId().equals(eventId)) return f;
        }
        return null;
    }

    public BigDecimal getFeeAmountByEventId(String eventId) {
        Event_Fees f = getFeeByEventId(eventId);
        if (f == null || f.getRegistrationFee() == null) return BigDecimal.ZERO;
        return f.getRegistrationFee();
    }

    public boolean containsEvent(String eventId) {
        return getFeeByEventId(eventId) != null;
    }

    public int size() { return eventFeeList.size(); }

    public boolean removeEventFee(String eventId) {
        boolean removed = eventFeeList.removeIf(
                f -> f.getEventId().equals(eventId));
        if (removed) saveToFile();
        return removed;
    }

    public BigDecimal getAllFeesTotal() {
        BigDecimal total = BigDecimal.ZERO;
        for (Event_Fees f : eventFeeList) {
            if (f.getRegistrationFee() != null)
                total = total.add(f.getRegistrationFee());
        }
        return total;
    }

    public void reload() { loadFromFile(); }
}