import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Dimension;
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
import javax.swing.JProgressBar;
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
    private final JTextField loginUserField = new JTextField(18);
    private final JPasswordField loginPassField = new JPasswordField(18);

    // Profile controls
    private final JLabel welcomeLabel = new JLabel("");
    private final JTextField displayNameField = new JTextField(18);
    private final JPasswordField newPasswordField = new JPasswordField(18);

    // Exam controls
    private final JLabel studentHeaderLabel = new JLabel();
    private final JLabel progressLabel = new JLabel();
    private final JLabel timerLabel = new JLabel();
    private final JProgressBar progressBar = new JProgressBar(0, questions.size());
    private final JLabel questionLabel = new JLabel();
    private final JRadioButton[] optionButtons = new JRadioButton[4];
    private final ButtonGroup optionGroup = new ButtonGroup();
    private final JButton prevButton = UiStyle.secondaryButton("Previous");
    private final JButton nextButton = UiStyle.primaryButton("Next");

    // Result controls
    private final JLabel scoreLabel = new JLabel("", JLabel.CENTER);
    private final JLabel timeTakenLabel = new JLabel("", JLabel.CENTER);
    private final JTextArea breakdownArea = new JTextArea(14, 58);

    private Timer countdownTimer;
    private int remainingSeconds = TOTAL_SECONDS;
    private int currentQuestion = 0;
    private boolean examRunning = false;

    public ExamFrame() {
        super("Online Examination System");
        setSize(740, 540);
        setMinimumSize(new Dimension(660, 480));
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

    private JPanel banner(String titleText, String subtitleText) {
        JPanel bar = new JPanel(new GridLayout(2, 1, 0, 2));
        bar.setBackground(UiStyle.PRIMARY);
        bar.setBorder(BorderFactory.createEmptyBorder(16, 22, 16, 22));
        JLabel title = new JLabel(titleText);
        title.setFont(UiStyle.TITLE_FONT);
        title.setForeground(Color.WHITE);
        JLabel sub = new JLabel(subtitleText);
        sub.setFont(UiStyle.SUBTITLE_FONT);
        sub.setForeground(new Color(203, 213, 225));
        bar.add(title);
        bar.add(sub);
        return bar;
    }

    private JPanel buildLoginPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(UiStyle.BG);
        panel.add(banner("Online Examination Portal", "Sign in to update your profile and start the exam"),
                BorderLayout.NORTH);

        JPanel center = new JPanel(new GridBagLayout());
        center.setBackground(UiStyle.BG);

        JPanel card = UiStyle.cardPanel();
        card.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(7, 6, 7, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        UiStyle.styleField(loginUserField);
        UiStyle.styleField(loginPassField);

        gbc.gridx = 0;
        gbc.gridy = 0;
        card.add(UiStyle.label("Username"), gbc);
        gbc.gridx = 1;
        card.add(loginUserField, gbc);

        gbc.gridx = 0;
        gbc.gridy = 1;
        card.add(UiStyle.label("Password"), gbc);
        gbc.gridx = 1;
        card.add(loginPassField, gbc);

        JButton loginButton = UiStyle.primaryButton("Sign In");
        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.gridwidth = 2;
        gbc.insets = new Insets(14, 6, 4, 6);
        card.add(loginButton, gbc);

        JLabel hint = UiStyle.mutedLabel("Demo login: student / pass123");
        hint.setHorizontalAlignment(JLabel.CENTER);
        gbc.gridy = 3;
        gbc.insets = new Insets(4, 6, 0, 6);
        card.add(hint, gbc);

        center.add(card);
        panel.add(center, BorderLayout.CENTER);

        loginButton.addActionListener(e -> handleLogin());
        loginPassField.addActionListener(e -> handleLogin());
        return panel;
    }

    private JPanel buildProfilePanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(UiStyle.BG);
        panel.add(banner("Candidate Profile", "Confirm your details before starting the timed exam"),
                BorderLayout.NORTH);

        JPanel wrapper = new JPanel(new BorderLayout(0, 14));
        wrapper.setBackground(UiStyle.BG);
        wrapper.setBorder(BorderFactory.createEmptyBorder(22, 28, 18, 28));

        JPanel card = UiStyle.cardPanel();
        card.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(7, 6, 7, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        welcomeLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
        welcomeLabel.setForeground(UiStyle.PRIMARY);
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        card.add(welcomeLabel, gbc);
        gbc.gridwidth = 1;

        UiStyle.styleField(displayNameField);
        UiStyle.styleField(newPasswordField);

        gbc.gridx = 0;
        gbc.gridy = 1;
        card.add(UiStyle.label("Display Name"), gbc);
        gbc.gridx = 1;
        card.add(displayNameField, gbc);

        gbc.gridx = 0;
        gbc.gridy = 2;
        card.add(UiStyle.label("New Password (optional)"), gbc);
        gbc.gridx = 1;
        card.add(newPasswordField, gbc);

        JButton saveButton = UiStyle.secondaryButton("Save Profile");
        gbc.gridx = 1;
        gbc.gridy = 3;
        card.add(saveButton, gbc);

        JLabel info = UiStyle.mutedLabel(
                "Exam: " + questions.size() + " multiple-choice questions • 30-minute timer (auto-submits at 00:00).");
        gbc.gridx = 0;
        gbc.gridy = 4;
        gbc.gridwidth = 2;
        gbc.insets = new Insets(16, 6, 2, 6);
        card.add(info, gbc);

        wrapper.add(card, BorderLayout.CENTER);

        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        footer.setBackground(UiStyle.BG);
        JButton logoutButton = UiStyle.secondaryButton("Logout");
        JButton startButton = UiStyle.accentButton("Start Exam");
        footer.add(logoutButton);
        footer.add(startButton);
        wrapper.add(footer, BorderLayout.SOUTH);

        panel.add(wrapper, BorderLayout.CENTER);

        saveButton.addActionListener(e -> handleProfileUpdate());
        logoutButton.addActionListener(e -> logout());
        startButton.addActionListener(e -> startExam());
        return panel;
    }

    private JPanel buildExamPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(UiStyle.BG);

        // Top exam header
        JPanel header = new JPanel(new BorderLayout(12, 6));
        header.setBackground(UiStyle.PRIMARY);
        header.setBorder(BorderFactory.createEmptyBorder(12, 20, 12, 20));

        JPanel topRow = new JPanel(new BorderLayout());
        topRow.setOpaque(false);
        studentHeaderLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        studentHeaderLabel.setForeground(Color.WHITE);
        progressLabel.setFont(UiStyle.SUBTITLE_FONT);
        progressLabel.setForeground(new Color(226, 232, 240));
        progressLabel.setHorizontalAlignment(JLabel.CENTER);

        timerLabel.setFont(UiStyle.TIMER_FONT);
        timerLabel.setForeground(Color.WHITE);
        timerLabel.setOpaque(true);
        timerLabel.setBackground(new Color(43, 122, 91));
        timerLabel.setBorder(BorderFactory.createEmptyBorder(4, 12, 4, 12));

        topRow.add(studentHeaderLabel, BorderLayout.WEST);
        topRow.add(progressLabel, BorderLayout.CENTER);
        topRow.add(timerLabel, BorderLayout.EAST);

        progressBar.setForeground(new Color(56, 189, 148));
        progressBar.setBackground(new Color(30, 58, 76));
        progressBar.setBorderPainted(false);
        progressBar.setPreferredSize(new Dimension(100, 6));

        header.add(topRow, BorderLayout.NORTH);
        header.add(progressBar, BorderLayout.SOUTH);
        panel.add(header, BorderLayout.NORTH);

        // Question card
        JPanel wrapper = new JPanel(new BorderLayout(0, 14));
        wrapper.setBackground(UiStyle.BG);
        wrapper.setBorder(BorderFactory.createEmptyBorder(18, 22, 16, 22));

        JPanel card = UiStyle.cardPanel();
        card.setLayout(new BorderLayout(0, 18));
        questionLabel.setFont(UiStyle.QUESTION_FONT);
        questionLabel.setForeground(UiStyle.TEXT);
        card.add(questionLabel, BorderLayout.NORTH);

        JPanel optionsPanel = new JPanel(new GridLayout(4, 1, 0, 10));
        optionsPanel.setBackground(UiStyle.CARD);
        for (int i = 0; i < 4; i++) {
            final int optionIndex = i;
            JRadioButton btn = new JRadioButton();
            btn.setFont(new Font("Segoe UI", Font.PLAIN, 14));
            btn.setForeground(UiStyle.TEXT);
            btn.setBackground(new Color(248, 250, 252));
            btn.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(UiStyle.BORDER, 1, true),
                    BorderFactory.createEmptyBorder(10, 12, 10, 12)
            ));
            btn.setBorderPainted(true);
            btn.setFocusPainted(false);
            btn.addActionListener(e -> selectedAnswers[currentQuestion] = optionIndex);
            optionButtons[i] = btn;
            optionGroup.add(btn);
            optionsPanel.add(btn);
        }
        card.add(optionsPanel, BorderLayout.CENTER);
        wrapper.add(card, BorderLayout.CENTER);

        JPanel bottomBar = new JPanel(new BorderLayout());
        bottomBar.setBackground(UiStyle.BG);
        JPanel navButtons = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        navButtons.setBackground(UiStyle.BG);
        navButtons.add(prevButton);
        navButtons.add(nextButton);
        bottomBar.add(navButtons, BorderLayout.WEST);

        JButton submitButton = UiStyle.accentButton("Submit Exam");
        bottomBar.add(submitButton, BorderLayout.EAST);
        wrapper.add(bottomBar, BorderLayout.SOUTH);

        panel.add(wrapper, BorderLayout.CENTER);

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
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(UiStyle.BG);
        panel.add(banner("Exam Results", "Review your score and answer breakdown below"),
                BorderLayout.NORTH);

        JPanel wrapper = new JPanel(new BorderLayout(0, 12));
        wrapper.setBackground(UiStyle.BG);
        wrapper.setBorder(BorderFactory.createEmptyBorder(16, 22, 16, 22));

        JPanel scoreCard = UiStyle.cardPanel();
        scoreCard.setLayout(new GridLayout(2, 1, 0, 4));
        scoreLabel.setFont(new Font("Segoe UI", Font.BOLD, 22));
        scoreLabel.setForeground(UiStyle.PRIMARY);
        timeTakenLabel.setFont(UiStyle.BODY_FONT);
        timeTakenLabel.setForeground(UiStyle.MUTED);
        scoreCard.add(scoreLabel);
        scoreCard.add(timeTakenLabel);
        wrapper.add(scoreCard, BorderLayout.NORTH);

        breakdownArea.setEditable(false);
        breakdownArea.setFont(new Font("Consolas", Font.PLAIN, 12));
        breakdownArea.setForeground(UiStyle.TEXT);
        breakdownArea.setBackground(Color.WHITE);
        breakdownArea.setBorder(BorderFactory.createEmptyBorder(10, 12, 10, 12));
        JScrollPane scroll = new JScrollPane(breakdownArea);
        scroll.setBorder(BorderFactory.createLineBorder(UiStyle.BORDER, 1, true));
        wrapper.add(scroll, BorderLayout.CENTER);

        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        footer.setBackground(UiStyle.BG);
        JButton logoutButton = UiStyle.primaryButton("Logout");
        footer.add(logoutButton);
        wrapper.add(footer, BorderLayout.SOUTH);

        panel.add(wrapper, BorderLayout.CENTER);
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
        updateTimerLabel();
        showQuestion(currentQuestion);

        if (countdownTimer != null) {
            countdownTimer.stop();
        }
        countdownTimer = new Timer(1000, e -> {
            remainingSeconds--;
            updateTimerLabel();
            if (remainingSeconds <= 0) {
                submitExam(true);
            }
        });
        countdownTimer.start();

        cardLayout.show(container, EXAM_CARD);
    }

    private void updateTimerLabel() {
        timerLabel.setText("Time Left: " + formatTime(remainingSeconds));
        timerLabel.setBackground(remainingSeconds <= 300 ? UiStyle.WARN : UiStyle.ACCENT);
    }

    private void showQuestion(int index) {
        Question q = questions.get(index);
        progressLabel.setText("Question " + (index + 1) + " of " + questions.size());
        progressBar.setValue(index + 1);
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
                + "  •  Time Taken: " + formatTime(elapsedSeconds));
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
