import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.sql.SQLException;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;

public class LoginFrame extends JFrame {
    private final JTextField usernameField = new JTextField(18);
    private final JPasswordField passwordField = new JPasswordField(18);

    public LoginFrame() {
        super("Online Reservation System - Login");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(430, 330);
        setLocationRelativeTo(null);
        setResizable(false);
        getContentPane().setBackground(UiStyle.BG);
        setLayout(new BorderLayout());

        // Header banner
        JPanel banner = new JPanel(new GridLayout(2, 1, 0, 2));
        banner.setBackground(UiStyle.PRIMARY);
        banner.setBorder(BorderFactory.createEmptyBorder(18, 22, 18, 22));
        JLabel title = new JLabel("Online Reservation System");
        title.setFont(UiStyle.TITLE_FONT);
        title.setForeground(Color.WHITE);
        JLabel subtitle = new JLabel("Sign in to book or manage train tickets");
        subtitle.setFont(UiStyle.SUBTITLE_FONT);
        subtitle.setForeground(new Color(203, 213, 225));
        banner.add(title);
        banner.add(subtitle);
        add(banner, BorderLayout.NORTH);

        // Card wrapper
        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setBackground(UiStyle.BG);
        wrapper.setBorder(BorderFactory.createEmptyBorder(18, 24, 18, 24));

        JPanel form = UiStyle.cardPanel();
        form.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 4, 6, 4);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1;

        UiStyle.styleField(usernameField);
        UiStyle.styleField(passwordField);

        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.weightx = 0;
        form.add(UiStyle.label("Username"), gbc);
        gbc.gridx = 1;
        gbc.weightx = 1;
        form.add(usernameField, gbc);

        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.weightx = 0;
        form.add(UiStyle.label("Password"), gbc);
        gbc.gridx = 1;
        gbc.weightx = 1;
        form.add(passwordField, gbc);

        JButton loginButton = UiStyle.primaryButton("Sign In");
        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.gridwidth = 2;
        gbc.insets = new Insets(14, 4, 4, 4);
        form.add(loginButton, gbc);

        JLabel hint = UiStyle.mutedLabel("Demo login: admin / admin123");
        hint.setHorizontalAlignment(JLabel.CENTER);
        gbc.gridy = 3;
        gbc.insets = new Insets(4, 4, 0, 4);
        form.add(hint, gbc);

        wrapper.add(form, BorderLayout.CENTER);
        add(wrapper, BorderLayout.CENTER);

        loginButton.addActionListener(e -> handleLogin());
        getRootPane().setDefaultButton(loginButton);
    }

    private void handleLogin() {
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword());

        if (username.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Enter both username and password.",
                    "Missing Details", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            if (Database.authenticate(username, password)) {
                dispose();
                new MainFrame(username).setVisible(true);
            } else {
                JOptionPane.showMessageDialog(this, "Invalid username or password.",
                        "Access Denied", JOptionPane.ERROR_MESSAGE);
                passwordField.setText("");
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Database error: " + e.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
