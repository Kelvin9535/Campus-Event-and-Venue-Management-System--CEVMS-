import java.awt.CardLayout;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;

/**
 * Application entry point for CEVMS that coordinates the login and session
 * views.
 */
public class CEVMS {

    private static final String LOGIN_CARD = "LOGIN";
    private static final String SESSION_CARD = "SESSION";

    /**
     * Launches the Swing UI on the Event Dispatch Thread using CardLayout to switch
     * screens.
     */
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            AuthService authService = new AuthService();

            JFrame frame = new JFrame("CEVMS");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setSize(440, 200);
            frame.setLocationRelativeTo(null);

            // CardLayout keeps a single window while swapping between login and logged-in
            // views.
            CardLayout cardLayout = new CardLayout();
            JPanel cardsPanel = new JPanel(cardLayout);

            /**
             * Builds the session view and resets authentication state when the user logs out.
             */
            UserSessionView sessionView = new UserSessionView(() -> {
                authService.logout();
                cardLayout.show(cardsPanel, LOGIN_CARD);
            });

            LoginView loginView = new LoginView(selectedRole -> {
                try {
                    User loggedInUser = authService.login(selectedRole);
                    sessionView.setUser(loggedInUser);
                    cardLayout.show(cardsPanel, SESSION_CARD);
                } catch (IllegalArgumentException ex) {
                    JOptionPane.showMessageDialog(
                            frame,
                            ex.getMessage(),
                            "Login Error",
                            JOptionPane.ERROR_MESSAGE);
                }
            });

            cardsPanel.add(loginView, LOGIN_CARD);
            cardsPanel.add(sessionView, SESSION_CARD);

            frame.setContentPane(cardsPanel);
            cardLayout.show(cardsPanel, LOGIN_CARD);
            frame.setVisible(true);
        });
    }
}