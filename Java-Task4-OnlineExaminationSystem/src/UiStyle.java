import java.awt.Color;
import java.awt.Cursor;
import java.awt.Font;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.border.Border;

public class UiStyle {
    public static final Color PRIMARY = new Color(15, 76, 92);      // Deep teal
    public static final Color ACCENT = new Color(43, 122, 91);      // Forest green
    public static final Color WARN = new Color(180, 35, 24);        // Alert red
    public static final Color BG = new Color(243, 246, 249);
    public static final Color CARD = Color.WHITE;
    public static final Color BORDER = new Color(209, 218, 228);
    public static final Color TEXT = new Color(30, 41, 59);
    public static final Color MUTED = new Color(100, 116, 139);

    public static final Font TITLE_FONT = new Font("Segoe UI", Font.BOLD, 19);
    public static final Font SUBTITLE_FONT = new Font("Segoe UI", Font.PLAIN, 12);
    public static final Font LABEL_FONT = new Font("Segoe UI", Font.BOLD, 13);
    public static final Font BODY_FONT = new Font("Segoe UI", Font.PLAIN, 13);
    public static final Font QUESTION_FONT = new Font("Segoe UI", Font.BOLD, 16);
    public static final Font TIMER_FONT = new Font("Consolas", Font.BOLD, 14);

    public static Border cardBorder() {
        return BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER, 1, true),
                BorderFactory.createEmptyBorder(18, 22, 18, 22)
        );
    }

    public static JPanel cardPanel() {
        JPanel p = new JPanel();
        p.setBackground(CARD);
        p.setBorder(cardBorder());
        return p;
    }

    public static void styleField(JTextField field) {
        field.setFont(BODY_FONT);
        field.setForeground(TEXT);
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER, 1, true),
                BorderFactory.createEmptyBorder(6, 10, 6, 10)
        ));
    }

    public static void styleField(JPasswordField field) {
        field.setFont(BODY_FONT);
        field.setForeground(TEXT);
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER, 1, true),
                BorderFactory.createEmptyBorder(6, 10, 6, 10)
        ));
    }

    public static JButton primaryButton(String text) {
        return buildButton(text, PRIMARY, Color.WHITE);
    }

    public static JButton accentButton(String text) {
        return buildButton(text, ACCENT, Color.WHITE);
    }

    public static JButton secondaryButton(String text) {
        return buildButton(text, new Color(226, 232, 240), TEXT);
    }

    private static JButton buildButton(String text, Color bg, Color fg) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btn.setBackground(bg);
        btn.setForeground(fg);
        btn.setOpaque(true);
        btn.setContentAreaFilled(true);
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setBorder(BorderFactory.createEmptyBorder(8, 16, 8, 16));
        return btn;
    }

    public static JLabel label(String text) {
        JLabel l = new JLabel(text);
        l.setFont(LABEL_FONT);
        l.setForeground(TEXT);
        return l;
    }

    public static JLabel mutedLabel(String text) {
        JLabel l = new JLabel(text);
        l.setFont(SUBTITLE_FONT);
        l.setForeground(MUTED);
        return l;
    }
}
