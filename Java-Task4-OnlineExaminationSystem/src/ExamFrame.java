import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.Arrays;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.ButtonGroup;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JRadioButton;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.Timer;

public class ExamFrame extends JFrame {
    private static final String LOGIN_CARD = "LOGIN";
    private static final String PROFILE_CARD = "PROFILE";
    private static final String EXAM_CARD = "EXAM";
    private static final String RESULT_CARD = "RESULT";
    private static final int TOTAL_SECONDS = 30 * 60;

    private final User user = new User("student", "Student", "pass123");
    private final List<Question> questions = ExamData.getQuestions();
    private final int[] selectedAnswers = new int[questions.size()];

    private final CardLayout cardLayout = new CardLayout();
    private final JPanel container = new JPanel(cardLayout);

    // Login controls
    private final JTextField loginUserField = new JTextField(16);
    private final JPasswordField loginPassField = new JPasswordField(16);

    // Profile controls
    private final JLabel welcomeLabel = new JLabel("", JLabel.CENTER);
    private final JTextField displayNameField = new JTextField(18);
    private final JPasswordField newPasswordField = new JPasswordField(18);

    // Exam controls
    private final JLabel studentHeaderLabel = new JLabel();
    private final JLabel progressLabel = new JLabel();
    private final JLabel timerLabel = new JLabel();
    private final JLabel questionLabel = new JLabel();
    private final JRadioButton[] optionButtons = new JRadioButton[4];
    private final ButtonGroup optionGroup = new ButtonGroup();
    private final JButton prevButton = new JButton("Previous");
    private final JButton nextButton = new JButton("Next");

    // Result controls
    private final JLabel scoreLabel = new JLabel("", JLabel.CENTER);
    private final JLabel timeTakenLabel = new JLabel("", JLabel.CENTER);
    private final JTextArea breakdownArea = new JTextArea(14, 52);

    private Timer countdownTimer;
    private int remainingSeconds = TOTAL_SECONDS;
    private int currentQuestion = 0;
    private boolean examRunning = false;

    public ExamFrame() {
        super("Online Examination System");
        setSize(680, 480);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);

        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                handleWindowClose();
            }
        });

        container.add(buildLoginPanel(), LOGIN_CARD);
        container.add(buildProfilePanel(), PROFILE_CARD);
        container.add(buildExamPanel(), EXAM_CARD);
        container.add(buildResultPanel(), RESULT_CARD);

        add(container);
        Arrays.fill(selectedAnswers, -1);
        cardLayout.show(container, LOGIN_CARD);
    }

    private JPanel buildLoginPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        JLabel title = new JLabel("Online Examination Portal", JLabel.CENTER);
        title.setFont(new Font("SansSerif", Font.BOLD, 18));
        title.setBorder(BorderFactory.createEmptyBorder(28, 10, 10, 10));
        panel.add(title, BorderLayout.NORTH);

        JPanel form = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 6, 6, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        gbc.gridx = 0;
        gbc.gridy = 0;
        form.add(new JLabel("Username:"), gbc);
        gbc.gridx = 1;
        form.add(loginUserField, gbc);

        gbc.gridx = 0;
        gbc.gridy = 1;
        form.add(new JLabel("Password:"), gbc);
        gbc.gridx = 1;
        form.add(loginPassField, gbc);

        JLabel hint = new JLabel("Default login: student / pass123", JLabel.CENTER);
        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.gridwidth = 2;
        form.add(hint, gbc);

        JButton loginButton = new JButton("Login");
        gbc.gridy = 3;
        gbc.insets = new Insets(12, 6, 6, 6);
        form.add(loginButton, gbc);

        panel.add(form, BorderLayout.CENTER);

        loginButton.addActionListener(e -> handleLogin());
        loginPassField.addActionListener(e -> handleLogin());
        return panel;
    }

    private JPanel buildProfilePanel() {
        JPanel panel = new JPanel(new BorderLayout());
        welcomeLabel.setFont(new Font("SansSerif", Font.BOLD, 16));
        welcomeLabel.setBorder(BorderFactory.createEmptyBorder(22, 10, 8, 10));
        panel.add(welcomeLabel, BorderLayout.NORTH);

        JPanel form = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(7, 7, 7, 7);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        gbc.gridx = 0;
        gbc.gridy = 0;
        form.add(new JLabel("Display Name:"), gbc);
        gbc.gridx = 1;
        form.add(displayNameField, gbc);

        gbc.gridx = 0;
        gbc.gridy = 1;
        form.add(new JLabel("New Password (optional):"), gbc);
        gbc.gridx = 1;
        form.add(newPasswordField, gbc);

        JButton saveButton = new JButton("Update Profile");
        gbc.gridx = 1;
        gbc.gridy = 2;
        form.add(saveButton, gbc);

        JLabel info = new JLabel(
                "Exam details: " + questions.size() + " MCQs, 30-minute timer (auto-submits at 00:00).",
                JLabel.CENTER
        );
        gbc.gridx = 0;
        gbc.gridy = 3;
        gbc.gridwidth = 2;
        gbc.insets = new Insets(18, 7, 7, 7);
        form.add(info, gbc);

        panel.add(form, BorderLayout.CENTER);

        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton logoutButton = new JButton("Logout");
        JButton startButton = new JButton("Start Exam");
        footer.add(logoutButton);
        footer.add(startButton);
        footer.setBorder(BorderFactory.createEmptyBorder(0, 12, 12, 12));
        panel.add(footer, BorderLayout.SOUTH);

        saveButton.addActionListener(e -> handleProfileUpdate());
        logoutButton.addActionListener(e -> logout());
        startButton.addActionListener(e -> startExam());
        return panel;
    }

    private JPanel buildExamPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(14, 18, 14, 18));

        JPanel topBar = new JPanel(new BorderLayout());
        topBar.add(studentHeaderLabel, BorderLayout.WEST);
        progressLabel.setHorizontalAlignment(JLabel.CENTER);
        topBar.add(progressLabel, BorderLayout.CENTER);
        timerLabel.setFont(new Font("Monospaced", Font.BOLD, 14));
        topBar.add(timerLabel, BorderLayout.EAST);
        panel.add(topBar, BorderLayout.NORTH);

        JPanel center = new JPanel(new BorderLayout(10, 14));
        center.setBorder(BorderFactory.createEmptyBorder(18, 8, 10, 8));
        questionLabel.setFont(new Font("SansSerif", Font.BOLD, 15));
        center.add(questionLabel, BorderLayout.NORTH);

        JPanel optionsPanel = new JPanel(new GridLayout(4, 1, 6, 8));
        for (int i = 0; i < 4; i++) {
            final int optionIndex = i;
            JRadioButton btn = new JRadioButton();
            btn.setFont(new Font("SansSerif", Font.PLAIN, 14));
            btn.addActionListener(e -> selectedAnswers[currentQuestion] = optionIndex);
            optionButtons[i] = btn;
            optionGroup.add(btn);
            optionsPanel.add(btn);
        }
        center.add(optionsPanel, BorderLayout.CENTER);
        panel.add(center, BorderLayout.CENTER);

        JPanel bottomBar = new JPanel(new BorderLayout());
        JPanel navButtons = new JPanel(new FlowLayout(FlowLayout.LEFT));
        navButtons.add(prevButton);
        navButtons.add(nextButton);
        bottomBar.add(navButtons, BorderLayout.WEST);

        JButton submitButton = new JButton("Submit Exam");
        bottomBar.add(submitButton, BorderLayout.EAST);
        panel.add(bottomBar, BorderLayout.SOUTH);

        prevButton.addActionListener(e -> {
            if (currentQuestion > 0) {
                currentQuestion--;
                showQuestion(currentQuestion);
            }
        });

        nextButton.addActionListener(e -> {
            if (currentQuestion < questions.size() - 1) {
                currentQuestion++;
                showQuestion(currentQuestion);
            }
        });

        submitButton.addActionListener(e -> confirmManualSubmit());
        return panel;
    }

    private JPanel buildResultPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(16, 18, 14, 18));

        JPanel header = new JPanel(new GridLayout(2, 1, 4, 4));
        scoreLabel.setFont(new Font("SansSerif", Font.BOLD, 18));
        timeTakenLabel.setFont(new Font("SansSerif", Font.PLAIN, 14));
        header.add(scoreLabel);
        header.add(timeTakenLabel);
        panel.add(header, BorderLayout.NORTH);

        breakdownArea.setEditable(false);
        breakdownArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
        panel.add(new JScrollPane(breakdownArea), BorderLayout.CENTER);

        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton logoutButton = new JButton("Logout");
        footer.add(logoutButton);
        panel.add(footer, BorderLayout.SOUTH);

        logoutButton.addActionListener(e -> logout());
        return panel;
    }

    private void handleLogin() {
        String username = loginUserField.getText().trim();
        String password = new String(loginPassField.getPassword());

        if (!user.getUsername().equals(username) || !user.checkPassword(password)) {
            JOptionPane.showMessageDialog(this, "Invalid username or password.",
                    "Login Failed", JOptionPane.ERROR_MESSAGE);
            loginPassField.setText("");
            return;
        }

        welcomeLabel.setText("Welcome, " + user.getDisplayName());
        displayNameField.setText(user.getDisplayName());
        newPasswordField.setText("");
        cardLayout.show(container, PROFILE_CARD);
    }

    private void handleProfileUpdate() {
        String newName = displayNameField.getText().trim();
        String newPass = new String(newPasswordField.getPassword());

        if (newName.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Display name cannot be empty.",
                    "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (!newPass.isEmpty() && newPass.length() < 4) {
            JOptionPane.showMessageDialog(this, "New password must be at least 4 characters.",
                    "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }

        user.setDisplayName(newName);
        if (!newPass.isEmpty()) {
            user.setPassword(newPass);
            newPasswordField.setText("");
        }

        welcomeLabel.setText("Welcome, " + user.getDisplayName());
        JOptionPane.showMessageDialog(this, "Profile updated.",
                "Saved", JOptionPane.INFORMATION_MESSAGE);
    }

    private void startExam() {
        Arrays.fill(selectedAnswers, -1);
        currentQuestion = 0;
        remainingSeconds = TOTAL_SECONDS;
        examRunning = true;

        studentHeaderLabel.setText("Candidate: " + user.getDisplayName());
        timerLabel.setText("Time Left: " + formatTime(remainingSeconds));
        showQuestion(currentQuestion);

        if (countdownTimer != null) {
            countdownTimer.stop();
        }
        countdownTimer = new Timer(1000, e -> {
            remainingSeconds--;
            timerLabel.setText("Time Left: " + formatTime(remainingSeconds));
            if (remainingSeconds <= 0) {
                submitExam(true);
            }
        });
        countdownTimer.start();

        cardLayout.show(container, EXAM_CARD);
    }

    private void showQuestion(int index) {
        Question q = questions.get(index);
        progressLabel.setText("Question " + (index + 1) + " of " + questions.size());
        questionLabel.setText("<html>" + (index + 1) + ". " + q.getText() + "</html>");

        optionGroup.clearSelection();
        String[] options = q.getOptions();
        for (int i = 0; i < 4; i++) {
            optionButtons[i].setText(options[i]);
        }

        int saved = selectedAnswers[index];
        if (saved >= 0 && saved < 4) {
            optionButtons[saved].setSelected(true);
        }

        prevButton.setEnabled(index > 0);
        nextButton.setEnabled(index < questions.size() - 1);
    }

    private void confirmManualSubmit() {
        int unanswered = 0;
        for (int ans : selectedAnswers) {
            if (ans == -1) {
                unanswered++;
            }
        }

        String msg = unanswered > 0
                ? "You have " + unanswered + " unanswered question(s). Submit exam now?"
                : "Are you sure you want to submit your exam?";

        int choice = JOptionPane.showConfirmDialog(this, msg,
                "Confirm Submit", JOptionPane.YES_NO_OPTION);
        if (choice == JOptionPane.YES_OPTION) {
            submitExam(false);
        }
    }

    private void submitExam(boolean timedOut) {
        if (countdownTimer != null) {
            countdownTimer.stop();
        }
        examRunning = false;

        int score = 0;
        StringBuilder breakdown = new StringBuilder();
        for (int i = 0; i < questions.size(); i++) {
            Question q = questions.get(i);
            int picked = selectedAnswers[i];
            int correct = q.getCorrectIndex();
            boolean right = (picked == correct);
            if (right) {
                score++;
            }

            String pickedText = picked == -1 ? "Not answered" : q.getOptions()[picked];
            String correctText = q.getOptions()[correct];
            breakdown.append(i + 1).append(". ").append(right ? "[CORRECT]   " : "[INCORRECT] ")
                    .append(q.getText()).append("\n")
                    .append("   Your answer: ").append(pickedText)
                    .append(" | Correct: ").append(correctText).append("\n\n");
        }

        int elapsedSeconds = TOTAL_SECONDS - Math.max(0, remainingSeconds);
        scoreLabel.setText("Score: " + score + " / " + questions.size()
                + (timedOut ? " (Auto-submitted)" : ""));
        timeTakenLabel.setText("Candidate: " + user.getDisplayName()
                + "   |   Time Taken: " + formatTime(elapsedSeconds));
        breakdownArea.setText(breakdown.toString());
        breakdownArea.setCaretPosition(0);

        cardLayout.show(container, RESULT_CARD);
    }

    private void logout() {
        if (countdownTimer != null) {
            countdownTimer.stop();
        }
        examRunning = false;
        loginUserField.setText("");
        loginPassField.setText("");
        cardLayout.show(container, LOGIN_CARD);
    }

    private void handleWindowClose() {
        if (!examRunning) {
            dispose();
            return;
        }
        int choice = JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to quit? Your exam progress will be lost.",
                "Quit Exam",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE
        );
        if (choice == JOptionPane.YES_OPTION) {
            if (countdownTimer != null) {
                countdownTimer.stop();
            }
            dispose();
        }
    }

    private String formatTime(int seconds) {
        int mins = seconds / 60;
        int secs = seconds % 60;
        return String.format("%02d:%02d", mins, secs);
    }
}
