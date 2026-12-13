/**
 * Manages active login and logout session state outside of Swing UI listeners.
 */
public class AuthService {

    private User currentUser;

    /**
     * Starts a session for the selected role and stores the active user in memory.
     */
    public User login(Role role) {
        User user = User.createForRole(role);
        this.currentUser = user;
        return user;
    }

    /**
     * Clears the active session so returning to the login screen does not retain stale user state.
     */
    public void logout() {
        this.currentUser = null;
    }

    public User getCurrentUser() {
        return currentUser;
    }

    public boolean isLoggedIn() {
        return currentUser != null;
    }
}