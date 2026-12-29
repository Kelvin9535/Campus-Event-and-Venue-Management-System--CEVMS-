package Manage_Event_Fees;

import java.math.BigDecimal;

public class Event_Fees {
    private String eventId;
    private String eventName;
    private BigDecimal registrationFee;

    public void setEventId(String eventId) {
        if (eventId == null || eventId.isBlank()) {
            throw new IllegalArgumentException("Event ID cannot be null or blank");
        }
        this.eventId = eventId;
    }

    public String getEventId() {
        return eventId;
    }

    public void setEventName(String eventName) {
        if (eventName == null || eventName.isBlank()) {
            throw new IllegalArgumentException("Event name cannot be null or blank");
        }
        this.eventName = eventName;
    }

    public String getEventName() {
        return eventName;
    }

    public void setRegistrationFee(BigDecimal registrationFee) {
        if (registrationFee == null ||
                registrationFee.compareTo(BigDecimal.ZERO) < 0) {

            throw new IllegalArgumentException(
                    "Registration fee cannot be negative or null"
            );
        }
        this.registrationFee = registrationFee;
    }

    public BigDecimal getRegistrationFee() {
        return registrationFee;
    }

    public String getEventType() {
        if (registrationFee.compareTo(BigDecimal.ZERO) == 0) {
            return "FREE";
        } else {
            return "PAID";
        }
    }
}
