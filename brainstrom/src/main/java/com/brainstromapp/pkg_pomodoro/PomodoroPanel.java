package com.brainstromapp.pkg_pomodoro;
//Pomodor Timer Module
import javax.swing.*;
//import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.ActionEvent;

public class PomodoroPanel extends JPanel {
    private static final int WORK_TIME_SECONDS = 25 * 60;
    
    private int remainingSeconds = WORK_TIME_SECONDS;
    private Timer timer;
    private boolean isRunning = false;

    private JLabel timerLabel;
    private JProgressBar progressBar;
    private JButton startPauseButton;
    private JButton resetButton;

    public PomodoroPanel() {
        setLayout(new BorderLayout());
        setBorder(BorderFactory.createTitledBorder("Pomodoro: Focus"));
        initUI();
        initTimer();
    }

    private void initUI() {
        JPanel mainPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Display area for the timer digits
        timerLabel = new JLabel(formatTime(remainingSeconds), SwingConstants.CENTER);
        timerLabel.setFont(new Font("SansSerif", Font.BOLD, 42));
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        mainPanel.add(timerLabel, gbc);

        // Progress bar visual tracker
        progressBar = new JProgressBar(0, WORK_TIME_SECONDS);
        progressBar.setValue(WORK_TIME_SECONDS);
        progressBar.putClientProperty("JComponent.roundRect", true); 
        gbc.gridy = 1;
        mainPanel.add(progressBar, gbc);

        // Control Buttons
        startPauseButton = new JButton("Start Focus");
        startPauseButton.putClientProperty("JButton.buttonType", "accent");
        gbc.gridy = 2;
        gbc.gridwidth = 1;
        mainPanel.add(startPauseButton, gbc);

        resetButton = new JButton("Reset");
        gbc.gridx = 1;
        mainPanel.add(resetButton, gbc);

        add(mainPanel, BorderLayout.CENTER);

        // Event Listeners
        startPauseButton.addActionListener((ActionEvent e) -> toggleTimer());
        resetButton.addActionListener((ActionEvent e) -> resetTimer());
    }

    private void initTimer() {
        timer = new Timer(1000, (ActionEvent e) -> {
            if (remainingSeconds > 0) {
                remainingSeconds--;
                updateDisplay();
            } else {
                timer.stop();
                isRunning = false;
                startPauseButton.setText("Start Focus");
                JOptionPane.showMessageDialog(this, "Session Complete! Take a break.");
            }
        });
    }

    private void toggleTimer() {
        if (isRunning) {
            timer.stop();
            startPauseButton.setText("Start Focus");
        } else {
            timer.start();
            startPauseButton.setText("Pause");
        }
        isRunning = !isRunning;
    }

    private void resetTimer() {
        timer.stop();
        isRunning = false;
        remainingSeconds = WORK_TIME_SECONDS;
        startPauseButton.setText("Start Focus");
        updateDisplay();
    }

    private void updateDisplay() {
        timerLabel.setText(formatTime(remainingSeconds));
        progressBar.setValue(remainingSeconds);
    }

    private String formatTime(int totalSeconds) {
        int minutes = totalSeconds / 60;
        int seconds = totalSeconds % 60;
        return String.format("%02d:%02d", minutes, seconds);
    }

    // Standalone test runner for independent testing
    public static void main(String[] args) {
        com.formdev.flatlaf.FlatDarkLaf.setup();
        SwingUtilities.invokeLater(() -> {
            JFrame frame = new JFrame("Pomodoro Module Test");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setSize(300, 350);
            frame.setLocationRelativeTo(null);
            frame.setContentPane(new PomodoroPanel());
            frame.setVisible(true);
        });
    }
}
