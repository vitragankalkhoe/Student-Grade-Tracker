package com.studenttracker;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.IOException;
import java.util.List;

public class MainFrame extends JFrame {
    private final StudentService service;

    private final Color background = new Color(245, 247, 250);
    private final Color sidebar = new Color(31, 41, 55);
    private final Color primary = new Color(37, 99, 235);
    private final Color success = new Color(22, 163, 74);
    private final Color danger = new Color(220, 38, 38);
    private final Color text = new Color(31, 41, 55);

    private final JLabel totalStudentsValue = new JLabel("0");
    private final JLabel classAverageValue = new JLabel("0.00%");
    private final JLabel highestValue = new JLabel("-");
    private final JLabel passRateValue = new JLabel("0.00%");

    private final DefaultTableModel tableModel = new DefaultTableModel(
            new Object[]{"Roll No.", "Student Name", "Average", "Grade", "Status"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };

    public MainFrame(StudentService service) {
        this.service = service;
        setTitle("Student Grade Tracker");
        setSize(1150, 720);
        setMinimumSize(new Dimension(980, 620));
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);

        addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowClosing(java.awt.event.WindowEvent e) {
                saveAndExit();
            }
        });

        buildUI();
        refreshDashboard();
    }

    private void buildUI() {
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(background);

        root.add(createSidebar(), BorderLayout.WEST);
        root.add(createContent(), BorderLayout.CENTER);

        setContentPane(root);
    }

    private JPanel createSidebar() {
        JPanel panel = new JPanel();
        panel.setPreferredSize(new Dimension(230, 0));
        panel.setBackground(sidebar);
        panel.setBorder(new EmptyBorder(25, 16, 25, 16));
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));

        JLabel logo = new JLabel("<html><div style='font-size:18px; color:white;'><b>STUDENT</b></div>" +
                "<div style='font-size:18px; color:#60A5FA;'><b>GRADE TRACKER</b></div></html>");
        logo.setAlignmentX(Component.LEFT_ALIGNMENT);
        panel.add(logo);
        panel.add(Box.createVerticalStrut(35));

        panel.add(sideButton("Dashboard", e -> refreshDashboard()));
        panel.add(sideButton("Add Student", e -> showAddStudentDialog()));
        panel.add(sideButton("Manage Grades", e -> showGradeDialog()));
        panel.add(sideButton("View Students", e -> showStudentTable()));
        panel.add(sideButton("Search Student", e -> showSearchDialog()));
        panel.add(sideButton("Class Report", e -> showReportDialog()));

        panel.add(Box.createVerticalGlue());

        JButton save = sideButton("Save Data", e -> saveData());
        panel.add(save);
        panel.add(Box.createVerticalStrut(8));

        JButton exit = sideButton("Exit", e -> saveAndExit());
        panel.add(exit);

        return panel;
    }

    private JButton sideButton(String title, java.awt.event.ActionListener listener) {
        JButton button = new JButton(title);
        button.setAlignmentX(Component.LEFT_ALIGNMENT);
        button.setMaximumSize(new Dimension(Integer.MAX_VALUE, 46));
        button.setPreferredSize(new Dimension(195, 46));
        button.setHorizontalAlignment(SwingConstants.LEFT);
        button.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        button.setForeground(Color.WHITE);
        button.setBackground(sidebar);
        button.setBorder(BorderFactory.createEmptyBorder(10, 14, 10, 10));
        button.setFocusPainted(false);
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        button.addActionListener(listener);

        button.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseEntered(java.awt.event.MouseEvent e) {
                button.setBackground(new Color(55, 65, 81));
            }

            @Override
            public void mouseExited(java.awt.event.MouseEvent e) {
                button.setBackground(sidebar);
            }
        });
        return button;
    }

    private JPanel createContent() {
        JPanel content = new JPanel(new BorderLayout(0, 18));
        content.setBackground(background);
        content.setBorder(new EmptyBorder(25, 28, 25, 28));

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);

        JLabel title = new JLabel("Student Dashboard");
        title.setFont(new Font("Segoe UI", Font.BOLD, 28));
        title.setForeground(text);

        JLabel subtitle = new JLabel("Manage students, grades, performance and reports");
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        subtitle.setForeground(new Color(107, 114, 128));

        JPanel heading = new JPanel();
        heading.setOpaque(false);
        heading.setLayout(new BoxLayout(heading, BoxLayout.Y_AXIS));
        heading.add(title);
        heading.add(Box.createVerticalStrut(5));
        heading.add(subtitle);

        header.add(heading, BorderLayout.WEST);
        content.add(header, BorderLayout.NORTH);

        JPanel center = new JPanel(new BorderLayout(0, 18));
        center.setOpaque(false);

        JPanel cards = new JPanel(new GridLayout(1, 4, 15, 15));
        cards.setOpaque(false);
        cards.add(createCard("Total Students", totalStudentsValue, primary));
        cards.add(createCard("Class Average", classAverageValue, new Color(124, 58, 237)));
        cards.add(createCard("Highest Scorer", highestValue, success));
        cards.add(createCard("Pass Rate", passRateValue, new Color(234, 88, 12)));

        center.add(cards, BorderLayout.NORTH);

        JPanel tablePanel = new JPanel(new BorderLayout(0, 12));
        tablePanel.setBackground(Color.WHITE);
        tablePanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(229, 231, 235)),
                new EmptyBorder(14, 14, 14, 14)
        ));

        JPanel tableHeader = new JPanel(new BorderLayout());
        tableHeader.setOpaque(false);

        JLabel tableTitle = new JLabel("Student Performance");
        tableTitle.setFont(new Font("Segoe UI", Font.BOLD, 18));
        tableTitle.setForeground(text);

        JButton viewAll = new JButton("Refresh");
        viewAll.addActionListener(e -> refreshDashboard());

        tableHeader.add(tableTitle, BorderLayout.WEST);
        tableHeader.add(viewAll, BorderLayout.EAST);

        JTable table = new JTable(tableModel);
        table.setRowHeight(30);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 13));
        table.getTableHeader().setBackground(new Color(243, 244, 246));
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(229, 231, 235)));

        tablePanel.add(tableHeader, BorderLayout.NORTH);
        tablePanel.add(scrollPane, BorderLayout.CENTER);

        center.add(tablePanel, BorderLayout.CENTER);
        content.add(center, BorderLayout.CENTER);

        return content;
    }

    private JPanel createCard(String title, JLabel value, Color accent) {
        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 4, 0, 0, accent),
                new EmptyBorder(16, 18, 16, 18)
        ));

        JLabel label = new JLabel(title);
        label.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        label.setForeground(new Color(107, 114, 128));

        value.setFont(new Font("Segoe UI", Font.BOLD, 24));
        value.setForeground(text);

        card.add(label, BorderLayout.NORTH);
        card.add(value, BorderLayout.CENTER);

        return card;
    }

    private void refreshDashboard() {
        totalStudentsValue.setText(String.valueOf(service.getStudents().size()));
        classAverageValue.setText(String.format("%.2f%%", service.classAverage()));
        passRateValue.setText(String.format("%.2f%%", service.passRate()));

        service.highestScorer().ifPresentOrElse(
                s -> highestValue.setText(
                        "<html>" + escape(s.getName()) +
                                "<br><small>" + String.format("%.2f%%", s.getAverage()) + "</small></html>"),
                () -> highestValue.setText("-")
        );

        showStudentsInTable(service.sortedByAverageDescending());
    }

    private void showStudentsInTable(List<Student> students) {
        tableModel.setRowCount(0);

        for (Student student : students) {
            tableModel.addRow(new Object[]{
                    student.getRollNumber(),
                    student.getName(),
                    String.format("%.2f%%", student.getAverage()),
                    student.getOverallGrade(),
                    student.isPassed() ? "PASS" : "FAIL"
            });
        }
    }

    private void showAddStudentDialog() {
        JTextField rollField = new JTextField();
        JTextField nameField = new JTextField();
        JTextField emailField = new JTextField();

        JPanel panel = new JPanel(new GridLayout(0, 1, 8, 8));
        panel.add(new JLabel("Roll Number"));
        panel.add(rollField);
        panel.add(new JLabel("Student Name"));
        panel.add(nameField);
        panel.add(new JLabel("Email"));
        panel.add(emailField);

        int result = JOptionPane.showConfirmDialog(
                this, panel, "Add New Student",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);

        if (result == JOptionPane.OK_OPTION) {
            try {
                int roll = Integer.parseInt(rollField.getText().trim());
                String name = nameField.getText().trim();
                String email = emailField.getText().trim();

                if (name.isBlank()) {
                    throw new IllegalArgumentException("Student name is required.");
                }

                Student student = new Student(roll, name, email);
                service.addStudent(student);

                JOptionPane.showMessageDialog(
                        this,
                        "Student added successfully.",
                        "Success",
                        JOptionPane.INFORMATION_MESSAGE
                );

                refreshDashboard();

                if (JOptionPane.showConfirmDialog(
                        this, "Add subjects and marks now?",
                        "Continue", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
                    showGradeDialogFor(student);
                }

            } catch (NumberFormatException ex) {
                showError("Roll number must be a valid integer.");
            } catch (IllegalArgumentException ex) {
                showError(ex.getMessage());
            }
        }
    }

    private void showGradeDialog() {
        if (service.getStudents().isEmpty()) {
            showError("Please add a student first.");
            return;
        }

        JTextField rollField = new JTextField();

        JPanel panel = new JPanel(new GridLayout(0, 1, 8, 8));
        panel.add(new JLabel("Enter Student Roll Number"));
        panel.add(rollField);

        int result = JOptionPane.showConfirmDialog(
                this, panel, "Manage Grades",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);

        if (result == JOptionPane.OK_OPTION) {
            try {
                int roll = Integer.parseInt(rollField.getText().trim());
                Student student = service.findByRollNumber(roll).orElse(null);

                if (student == null) {
                    showError("Student not found.");
                    return;
                }

                showGradeDialogFor(student);
            } catch (NumberFormatException ex) {
                showError("Please enter a valid roll number.");
            }
        }
    }

    private void showGradeDialogFor(Student student) {
        JTextField subjectField = new JTextField();
        JTextField marksField = new JTextField();

        JPanel panel = new JPanel(new GridLayout(0, 1, 8, 8));
        panel.add(new JLabel("Student: " + student.getName()));
        panel.add(new JLabel("Subject Name"));
        panel.add(subjectField);
        panel.add(new JLabel("Marks (0-100)"));
        panel.add(marksField);

        int result = JOptionPane.showConfirmDialog(
                this, panel, "Add / Update Subject Marks",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);

        if (result == JOptionPane.OK_OPTION) {
            try {
                String subject = subjectField.getText().trim();
                double marks = Double.parseDouble(marksField.getText().trim());

                student.addOrUpdateSubject(subject, marks);

                JOptionPane.showMessageDialog(
                        this, "Marks saved successfully.",
                        "Success", JOptionPane.INFORMATION_MESSAGE);

                refreshDashboard();

                if (JOptionPane.showConfirmDialog(
                        this, "Add another subject?",
                        "Continue", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
                    showGradeDialogFor(student);
                }

            } catch (NumberFormatException ex) {
                showError("Marks must be a valid number.");
            } catch (IllegalArgumentException ex) {
                showError(ex.getMessage());
            }
        }
    }

    private void showStudentTable() {
        JTable table = new JTable();
        String[] columns = {"Roll", "Name", "Email", "Average", "Grade", "GPA", "Status"};
        DefaultTableModel model = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        for (Student s : service.sortedByRollNumber()) {
            model.addRow(new Object[]{
                    s.getRollNumber(), s.getName(),
                    s.getEmail().isBlank() ? "-" : s.getEmail(),
                    String.format("%.2f%%", s.getAverage()),
                    s.getOverallGrade(),
                    String.format("%.2f", s.getGpa()),
                    s.isPassed() ? "PASS" : "FAIL"
            });
        }

        table.setModel(model);
        table.setRowHeight(28);

        JScrollPane scroll = new JScrollPane(table);
        scroll.setPreferredSize(new Dimension(850, 420));

        JPanel panel = new JPanel(new BorderLayout(0, 10));
        panel.add(new JLabel("All Registered Students"), BorderLayout.NORTH);
        panel.add(scroll, BorderLayout.CENTER);

        JOptionPane.showMessageDialog(
                this, panel, "Student List", JOptionPane.PLAIN_MESSAGE);
    }

    private void showSearchDialog() {
        String keyword = JOptionPane.showInputDialog(
                this, "Search by name, roll number or email:",
                "Search Student", JOptionPane.QUESTION_MESSAGE);

        if (keyword == null || keyword.isBlank()) return;

        List<Student> results = service.search(keyword);

        if (results.isEmpty()) {
            showError("No matching students found.");
            return;
        }

        String[] columns = {"Roll", "Name", "Average", "Grade", "Status"};
        DefaultTableModel model = new DefaultTableModel(columns, 0);

        for (Student s : results) {
            model.addRow(new Object[]{
                    s.getRollNumber(), s.getName(),
                    String.format("%.2f%%", s.getAverage()),
                    s.getOverallGrade(),
                    s.isPassed() ? "PASS" : "FAIL"
            });
        }

        JTable table = new JTable(model);
        table.setRowHeight(28);

        JOptionPane.showMessageDialog(
                this,
                new JScrollPane(table),
                "Search Results",
                JOptionPane.PLAIN_MESSAGE);
    }

    private void showReportDialog() {
        StringBuilder report = new StringBuilder();

        report.append("CLASS SUMMARY REPORT\n");
        report.append("==============================\n\n");
        report.append("Total Students : ").append(service.getStudents().size()).append("\n");
        report.append(String.format("Class Average  : %.2f%%%n", service.classAverage()));
        report.append(String.format("Pass Rate      : %.2f%%%n", service.passRate()));

        service.highestScorer().ifPresent(s ->
                report.append(String.format(
                        "Highest Scorer : %s (%d) - %.2f%%%n",
                        s.getName(), s.getRollNumber(), s.getAverage())));

        service.lowestScorer().ifPresent(s ->
                report.append(String.format(
                        "Lowest Scorer  : %s (%d) - %.2f%%%n",
                        s.getName(), s.getRollNumber(), s.getAverage())));

        report.append("\nTOP PERFORMERS\n");
        report.append("==============================\n");

        int rank = 1;
        for (Student s : service.sortedByAverageDescending()) {
            if (rank > 5) break;
            report.append(String.format(
                    "%d. %s (%d) - %.2f%% - %s%n",
                    rank++, s.getName(), s.getRollNumber(),
                    s.getAverage(), s.getOverallGrade()));
        }

        JTextArea area = new JTextArea(report.toString());
        area.setFont(new Font("Monospaced", Font.PLAIN, 14));
        area.setEditable(false);
        area.setMargin(new Insets(12, 12, 12, 12));

        JOptionPane.showMessageDialog(
                this, new JScrollPane(area),
                "Class Report", JOptionPane.INFORMATION_MESSAGE);
    }

    private void saveData() {
        try {
            service.save();
            JOptionPane.showMessageDialog(
                    this,
                    "Student data saved successfully to students.csv.",
                    "Saved",
                    JOptionPane.INFORMATION_MESSAGE
            );
        } catch (IOException e) {
            showError("Save failed: " + e.getMessage());
        }
    }

    private void saveAndExit() {
        try {
            service.save();
        } catch (IOException e) {
            int answer = JOptionPane.showConfirmDialog(
                    this,
                    "Data could not be saved.\nExit anyway?",
                    "Save Error",
                    JOptionPane.YES_NO_OPTION,
                    JOptionPane.ERROR_MESSAGE
            );
            if (answer != JOptionPane.YES_OPTION) return;
        }

        dispose();
        System.exit(0);
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(
                this, message, "Error",
                JOptionPane.ERROR_MESSAGE);
    }

    private String escape(String value) {
        return value.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;");
    }
}
