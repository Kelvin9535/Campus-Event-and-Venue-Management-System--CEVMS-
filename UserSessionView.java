import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;

/**
 * Swing panel displaying the active user's greeting and a logout button.
 */
public class UserSessionView extends JPanel {

    private final JLabel greetingLabel;
    private final JLabel userMetaLabel;
    private final JButton logoutButton;

    /**
     * Creates the logged-in view and wires logout navigation back to the coordinator callback.
     */
    public UserSessionView(Runnable onLogoutSelected) {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));

        JPanel centerPanel = new JPanel(new GridLayout(2, 1, 4, 4));
        this.greetingLabel = new JLabel("", JLabel.CENTER);
        this.greetingLabel.setFont(greetingLabel.getFont().deriveFont(Font.BOLD, 16f));

        this.userMetaLabel = new JLabel("", JLabel.CENTER);

        centerPanel.add(greetingLabel);
        centerPanel.add(userMetaLabel);
        add(centerPanel, BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        this.logoutButton = new JButton("Logout");
        logoutButton.addActionListener(e -> {
            if (onLogoutSelected != null) {
                onLogoutSelected.run();
            }
        });
        buttonPanel.add(logoutButton);
        add(buttonPanel, BorderLayout.SOUTH);
    }

    /**
     * Populates labels from the active User instance, or clears them on logout.
     */
    public void setUser(User user) {
        if (user == null) {
            greetingLabel.setText("");
            userMetaLabel.setText("");
            return;
        }
        greetingLabel.setText(user.getGreetingText());
        userMetaLabel.setText("Active user: " + user.getUsername() + " (" + user.getRole().getDisplayName() + ")");
    }
}