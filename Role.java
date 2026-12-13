/**
 * Represents the five system roles defined in the CEVMS specification.
 */
public enum Role {
    EVENT_MANAGER("Event Manager"),
    EVENT_ORGANISER("Event Organiser"),
    PARTICIPANT("Participant"),
    VENUE_OFFICER("Venue Officer"),
    FINANCE_OFFICER("Finance Officer");

    private final String displayName;

    Role(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }

    /**
     * Returns the human-readable role label so JComboBox renders clean text automatically.
     */
    @Override
    public String toString() {
        return displayName;
    }
}