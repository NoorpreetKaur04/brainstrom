package com.brainstromapp.pkg_journal;

import com.formdev.flatlaf.FlatDarkLaf;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class JournalUI extends JPanel {

    private final DefaultListModel<JournalEntryItem> entryListModel = new DefaultListModel<>();
    private final JList<JournalEntryItem> entryList = new JList<>(entryListModel);

    private final JTabbedPane rightTabs = new JTabbedPane();
    private final JTextField titleField = new JTextField();
    private final JTextArea contentArea = new JTextArea();
    private final JTable archiveTable = new JTable();

    private final JButton addEntryBtn = new JButton("Add Entry");
    private final JButton viewEntryBtn = new JButton("View Entry");
    private final JButton saveEntryBtn = new JButton("Save Entry");

    public JournalUI() {
        Database.initializeDatabase();
        initComponents();
        refreshEntries();
    }

    private void initComponents() {
        setLayout(new BorderLayout(10, 10));
        setBorder(new EmptyBorder(10, 10, 10, 10));

        TitledBorder panelBorder = BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(new Color(85, 90, 98), 1, true),
                "Journal Entries",
                TitledBorder.LEFT,
                TitledBorder.TOP,
                getFont().deriveFont(Font.BOLD, 15f)
        );
        setBorder(BorderFactory.createCompoundBorder(panelBorder, new EmptyBorder(8, 8, 8, 8)));

        // Left side: Entry list + Add/View buttons
        JPanel leftPanel = new JPanel(new BorderLayout(0, 8));
        leftPanel.setPreferredSize(new Dimension(210, 0));

        entryList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        entryList.setFixedCellHeight(30);
        entryList.setBorder(new EmptyBorder(4, 6, 4, 6));
        entryList.addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                JournalEntryItem selected = entryList.getSelectedValue();
                if (selected != null) {
                    titleField.setText(selected.title);
                    contentArea.setText(selected.content);
                }
            }
        });

        JScrollPane listScroll = new JScrollPane(entryList);
        leftPanel.add(listScroll, BorderLayout.CENTER);

        JPanel leftButtonRow = new JPanel(new GridLayout(1, 2, 8, 0));
        leftButtonRow.add(addEntryBtn);
        leftButtonRow.add(viewEntryBtn);
        leftPanel.add(leftButtonRow, BorderLayout.SOUTH);

        // Right side: Editor & Archive tabs
        JPanel editorPanel = new JPanel(new BorderLayout(0, 8));
        editorPanel.setBorder(new EmptyBorder(10, 10, 10, 10));

        JPanel titleRow = new JPanel(new BorderLayout(8, 0));
        JLabel titleLabel = new JLabel("Title:");
        titleLabel.setFont(titleLabel.getFont().deriveFont(Font.BOLD));
        titleField.putClientProperty("JTextField.placeholderText", "Enter entry title...");
        titleRow.add(titleLabel, BorderLayout.WEST);
        titleRow.add(titleField, BorderLayout.CENTER);

        contentArea.setLineWrap(true);
        contentArea.setWrapStyleWord(true);
        contentArea.setBorder(new EmptyBorder(6, 6, 6, 6));
        JScrollPane contentScroll = new JScrollPane(contentArea);

        JPanel editorFooter = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        saveEntryBtn.putClientProperty("JButton.buttonType", "roundRect");
        editorFooter.add(saveEntryBtn);

        editorPanel.add(titleRow, BorderLayout.NORTH);
        editorPanel.add(contentScroll, BorderLayout.CENTER);
        editorPanel.add(editorFooter, BorderLayout.SOUTH);

        // Archive tab with full table view
        JPanel archivePanel = new JPanel(new BorderLayout());
        archivePanel.setBorder(new EmptyBorder(8, 8, 8, 8));
        archiveTable.setFillsViewportHeight(true);
        archiveTable.setRowHeight(24);
        JScrollPane tableScroll = new JScrollPane(archiveTable);
        archivePanel.add(tableScroll, BorderLayout.CENTER);

        rightTabs.addTab("Editor", editorPanel);
        rightTabs.addTab("Archive", archivePanel);

        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, leftPanel, rightTabs);
        splitPane.setDividerLocation(215);
        splitPane.setResizeWeight(0.35);

        add(splitPane, BorderLayout.CENTER);

        // Actions
        addEntryBtn.addActionListener(e -> {
            entryList.clearSelection();
            titleField.setText("");
            contentArea.setText("");
            rightTabs.setSelectedIndex(0);
            titleField.requestFocusInWindow();
        });

        viewEntryBtn.addActionListener(e -> {
            refreshEntries();
            JournalEntryItem selected = entryList.getSelectedValue();
            if (selected != null) {
                titleField.setText(selected.title);
                contentArea.setText(selected.content);
                rightTabs.setSelectedIndex(0);
            } else {
                rightTabs.setSelectedIndex(1);
            }
        });

        saveEntryBtn.addActionListener(e -> handleSaveEntry());
    }

    private void handleSaveEntry() {
        String title = titleField.getText().trim();
        String content = contentArea.getText().trim();

        if (title.isEmpty() || content.isEmpty()) {
            JOptionPane.showMessageDialog(
                    this,
                    "Please enter both a title and content before saving.",
                    "Missing Fields",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        boolean saved = Database.saveEntry(title, content);
        if (saved) {
            refreshEntries();
            JOptionPane.showMessageDialog(
                    this,
                    "Journal entry saved!",
                    "Success",
                    JOptionPane.INFORMATION_MESSAGE
            );
        } else {
            JOptionPane.showMessageDialog(
                    this,
                    "Failed to save entry. Check your MySQL connection.",
                    "Database Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    public void refreshEntries() {
        DefaultTableModel model = Database.loadEntriesToTableModel();
        archiveTable.setModel(model);

        List<JournalEntryItem> items = new ArrayList<>();
        for (int row = 0; row < model.getRowCount(); row++) {
            int id = Integer.parseInt(String.valueOf(model.getValueAt(row, 0)));
            String title = String.valueOf(model.getValueAt(row, 1));
            String content = String.valueOf(model.getValueAt(row, 2));
            String date = String.valueOf(model.getValueAt(row, 3));
            items.add(new JournalEntryItem(id, title, content, date));
        }

        JournalEntryItem previouslySelected = entryList.getSelectedValue();
        entryListModel.clear();
        for (JournalEntryItem item : items) {
            entryListModel.addElement(item);
        }

        if (previouslySelected != null) {
            for (int i = 0; i < entryListModel.size(); i++) {
                if (entryListModel.get(i).id == previouslySelected.id) {
                    entryList.setSelectedIndex(i);
                    break;
                }
            }
        }
    }

    private static class JournalEntryItem {
        final int id;
        final String title;
        final String content;
        final String date;

        JournalEntryItem(int id, String title, String content, String date) {
            this.id = id;
            this.title = title;
            this.content = content;
            this.date = date;
        }

        @Override
        public String toString() {
            String shortDate = date.length() >= 10 ? date.substring(0, 10) : date;
            return shortDate + ": " + title;
        }
    }

    public static void main(String[] args) {
        FlatDarkLaf.setup();
        SwingUtilities.invokeLater(() -> {
            JFrame frame = new JFrame("Journal Preview");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setSize(720, 420);
            frame.setLocationRelativeTo(null);
            frame.add(new JournalUI());
            frame.setVisible(true);
        });
    }
}