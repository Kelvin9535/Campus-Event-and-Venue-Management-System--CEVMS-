/**
 * Base domain model for an authenticated CEVMS user.
 * Subclasses represent each role so role-specific greeting behavior can be overridden polymorphically.
 */
public abstract class User {

    private final String username;
    private final Role role;

    /**
     * Validates core user identity fields before constructing any role-specific subclass.
     */
    protected User(String username, Role role) {
        if (username == null || username.isBlank()) {
            throw new IllegalArgumentException("Username must not be blank.");
        }
        if (role == null) {
            throw new IllegalArgumentException("Role must not be null.");
        }
        this.username = username.trim();
        this.role = role;
    }

    public String getUsername() {
        return username;
    }

    public Role getRole() {
        return role;
    }

    /**
     * Produces the greeting displayed once a user enters their session view.
     */
    public abstract String getGreetingText();

    /**
     * Instantiates the matching role user object so callers work against the User abstraction.
     */
    public static User createForRole(Role role) {
        if (role == null) {
            throw new IllegalArgumentException("Role must not be null.");
        }
        switch (role) {
            case EVENT_MANAGER:
                return new EventManagerUser();
            case EVENT_ORGANISER:
                return new EventOrganiserUser();
            case PARTICIPANT:
                return new ParticipantUser();
            case VENUE_OFFICER:
                return new VenueOfficerUser();
            case FINANCE_OFFICER:
                return new FinanceOfficerUser();
            default:
                throw new IllegalArgumentException("Unsupported role: " + role);
        }
    }
}

/**
 * User model for the Event Manager role.
 */
class EventManagerUser extends User {

    EventManagerUser() {
        super("event_manager", Role.EVENT_MANAGER);
    }

    @Override
    public String getGreetingText() {
        return "hello event manager";
    }
}

/**
 * User model for the Event Organiser role.
 */
class EventOrganiserUser extends User {

    EventOrganiserUser() {
        super("event_organiser", Role.EVENT_ORGANISER);
    }

    @Override
    public String getGreetingText() {
        return "hello event organiser";
    }
}

/**
 * User model for the Participant role.
 */
class ParticipantUser extends User {

    ParticipantUser() {
        super("participant", Role.PARTICIPANT);
    }

    @Override
    public String getGreetingText() {
        return "hello participant";
    }
}

/**
 * User model for the Venue Officer role.
 */
class VenueOfficerUser extends User {

    VenueOfficerUser() {
        super("venue_officer", Role.VENUE_OFFICER);
    }

    @Override
    public String getGreetingText() {
        return "hello venue officer";
    }
}

/**
 * User model for the Finance Officer role.
 */
class FinanceOfficerUser extends User {

    FinanceOfficerUser() {
        super("finance_officer", Role.FINANCE_OFFICER);
    }

    @Override
    public String getGreetingText() {
        return "hello finance officer";
    }
}