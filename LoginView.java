import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.util.function.Consumer;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;

/**
 * Swing panel that lets the user choose a role from a dropdown and trigger login.
 */
public class LoginView extends JPanel {

    private final JComboBox<Role> roleDropdown;
    private final JButton loginButton;

    /**
     * Builds the login form and delegates the chosen role upward instead of handling auth state here.
     */
    public LoginView(Consumer<Role> onLoginSelected) {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));

        JLabel titleLabel = new JLabel("Campus Event and Venue Management System", JLabel.CENTER);
        add(titleLabel, BorderLayout.NORTH);

        JPanel formPanel = new JPanel(new GridLayout(1, 2, 8, 8));
        JLabel roleLabel = new JLabel("Select Role:");
        this.roleDropdown = new JComboBox<>(Role.values());
        formPanel.add(roleLabel);
        formPanel.add(roleDropdown);
        add(formPanel, BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        this.loginButton = new JButton("Login");
        loginButton.addActionListener(e -> {
            Role selectedRole = (Role) roleDropdown.getSelectedItem();
            if (selectedRole != null && onLoginSelected != null) {
                onLoginSelected.accept(selectedRole);
            }
        });
        buttonPanel.add(loginButton);
        add(buttonPanel, BorderLayout.SOUTH);
    }
}
