import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;

public class MainFrame extends JFrame {
    public MainFrame(String username) {
        super("Online Reservation System");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(660, 560);
        setMinimumSize(new java.awt.Dimension(600, 500));
        setLocationRelativeTo(null);
        getContentPane().setBackground(UiStyle.BG);
        setLayout(new BorderLayout());

        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setBackground(UiStyle.PRIMARY);
        topBar.setBorder(BorderFactory.createEmptyBorder(12, 20, 12, 16));

        JLabel title = new JLabel("Online Reservation System");
        title.setFont(new Font("Segoe UI", Font.BOLD, 17));
        title.setForeground(Color.WHITE);
        topBar.add(title, BorderLayout.WEST);

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 0));
        right.setOpaque(false);
        JLabel userLabel = new JLabel("Signed in as " + username);
        userLabel.setFont(UiStyle.SUBTITLE_FONT);
        userLabel.setForeground(new Color(226, 232, 240));
        JButton logoutButton = UiStyle.secondaryButton("Logout");
        logoutButton.addActionListener(e -> {
            dispose();
            new LoginFrame().setVisible(true);
        });
        right.add(userLabel);
        right.add(logoutButton);
        topBar.add(right, BorderLayout.EAST);

        JPanel content = new JPanel(new BorderLayout());
        content.setBackground(UiStyle.BG);
        content.setBorder(BorderFactory.createEmptyBorder(14, 18, 16, 18));

        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(new Font("Segoe UI", Font.BOLD, 13));
        tabs.setBackground(UiStyle.BG);
        tabs.addTab("  Book Ticket  ", new ReservationPanel());
        tabs.addTab("  Cancel Ticket  ", new CancelPanel());
        content.add(tabs, BorderLayout.CENTER);

        add(topBar, BorderLayout.NORTH);
        add(content, BorderLayout.CENTER);
    }
}
