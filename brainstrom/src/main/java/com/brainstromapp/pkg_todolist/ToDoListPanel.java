package com.brainstromapp.pkg_todolist;

import com.formdev.flatlaf.FlatDarkLaf;
import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class ToDoListPanel extends JPanel { 
    // Task Model Object     
    public static class Task {         
        private String description;         
        private boolean completed;

        public Task(String description) {             
            this.description = description;             
            this.completed = false;         
        }

        public String getDescription() { return description; }         
        public void setDescription(String description) { this.description = description; }         
        public boolean isCompleted() { return completed; }         
        public void setCompleted(boolean completed) { this.completed = completed; }

        @Override         
        public String toString() {             
            return (completed ? "[✓] " : "[ ] ") + description;         
        }     
    }

    private final List<Task> taskList = new ArrayList<>();     
    private final DefaultListModel<Task> listModel = new DefaultListModel<>();         
    private JTextField taskInputField;     
    private JList<Task> jTaskContainer;

    public ToDoListPanel() {         
        setLayout(new BorderLayout(10, 10));         
        setBorder(BorderFactory.createTitledBorder("To-Do List"));
        initUI();     
    }

    private void initUI() {         
        JPanel inputPanel = new JPanel(new BorderLayout(5, 5));     
        taskInputField = new JTextField();     
        taskInputField.putClientProperty("JTextField.placeholderText", "Add Task...");                 
        JButton addButton = new JButton("Add");     
        addButton.putClientProperty("JButton.buttonType", "accent");

        inputPanel.add(taskInputField, BorderLayout.CENTER);     
        inputPanel.add(addButton, BorderLayout.EAST);     
        add(inputPanel, BorderLayout.NORTH);

        jTaskContainer = new JList<>(listModel);     
        jTaskContainer.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);     
        JScrollPane scrollPane = new JScrollPane(jTaskContainer);     
        add(scrollPane, BorderLayout.CENTER);

        JPanel actionPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 5, 5));     
        JButton toggleButton = new JButton("Toggle Done");     
        JButton editButton = new JButton("Edit");     
        JButton deleteButton = new JButton("Delete");

        actionPanel.add(toggleButton);     
        actionPanel.add(editButton);     
        actionPanel.add(deleteButton);     
        add(actionPanel, BorderLayout.SOUTH);

        addButton.addActionListener(e -> addTask());     
        taskInputField.addActionListener(e -> addTask());     
        toggleButton.addActionListener(e -> toggleTaskStatus());     
        editButton.addActionListener(e -> updateTask());     
        deleteButton.addActionListener(e -> deleteTask());     
    }

    private void addTask() {         
        String text = taskInputField.getText().trim();         
        if (!text.isEmpty()) {             
            Task task = new Task(text);             
            taskList.add(task);             
            listModel.addElement(task);             
            taskInputField.setText("");         
        }     
    }

    private void updateTask() {         
        int selectedIndex = jTaskContainer.getSelectedIndex();         
        if (selectedIndex != -1) {             
            Task task = taskList.get(selectedIndex);             
            String newText = JOptionPane.showInputDialog(this, "Edit Task:", task.getDescription());             
            if (newText != null && !newText.trim().isEmpty()) {                 
                task.setDescription(newText.trim());                 
                listModel.set(selectedIndex, task);             
            }         
        } else {             
            showSelectWarning();         
        }     
    }

    private void toggleTaskStatus() {         
        int selectedIndex = jTaskContainer.getSelectedIndex();         
        if (selectedIndex != -1) {             
            Task task = taskList.get(selectedIndex);           
            task.setCompleted(!task.isCompleted());             
            listModel.set(selectedIndex, task);         
        } else {             
            showSelectWarning();         
        }     
    }

    private void deleteTask() {         
        int selectedIndex = jTaskContainer.getSelectedIndex();         
        if (selectedIndex != -1) {             
            taskList.remove(selectedIndex);             
            listModel.remove(selectedIndex);         
        } else {             
            showSelectWarning();         
        }     
    }

    private void showSelectWarning() {         
        JOptionPane.showMessageDialog(this, "Please select a task first.", "No Selection", JOptionPane.WARNING_MESSAGE);     
    }

    public static void main(String[] args) {         
        FlatDarkLaf.setup();         
        SwingUtilities.invokeLater(() -> {           
            JFrame frame = new JFrame("To-Do Module Test");           
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);           
            frame.setSize(400, 400);           
            frame.setLocationRelativeTo(null);           
            frame.setContentPane(new ToDoListPanel());           
            frame.setVisible(true);         
        });     
    } 
}
