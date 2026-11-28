package com.brainstromapp;

import com.brainstromapp.pkg_journal.JournalUI;
import com.brainstromapp.pkg_pomodoro.PomodoroPanel;
import com.brainstromapp.pkg_todolist.ToDoListPanel;
import com.formdev.flatlaf.FlatDarkLaf;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class App {

    public static void main(String[] args) {
        FlatDarkLaf.setup();
        SwingUtilities.invokeLater(() -> {
            JFrame frame = new JFrame("Productivity Suite");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setSize(1180, 760);
            frame.setLocationRelativeTo(null);

            ToDoListPanel toDoListPanel = new ToDoListPanel();
            JournalUI journalUI = new JournalUI();
            PomodoroPanel pomodoroPanel = new PomodoroPanel();

            JSplitPane leftSplit = new JSplitPane(
                    JSplitPane.VERTICAL_SPLIT,
                    toDoListPanel,
                    journalUI
            );
            leftSplit.setResizeWeight(0.5);
            leftSplit.setDividerLocation(320);

            JSplitPane mainSplit = new JSplitPane(
                    JSplitPane.HORIZONTAL_SPLIT,
                    leftSplit,
                    pomodoroPanel
            );
            mainSplit.setResizeWeight(0.7);
            mainSplit.setDividerLocation(780);

            JPanel container = new JPanel(new BorderLayout());
            container.setBorder(new EmptyBorder(10, 10, 10, 10));
            container.add(mainSplit, BorderLayout.CENTER);

            frame.setContentPane(container);
            frame.setVisible(true);
        });
    }
}