package com.studenttracker;

import javax.swing.*;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ignored) {
            }

            StudentRepository repository =
                    new CsvStudentRepository(java.nio.file.Path.of("students.csv"));
            StudentService service = new StudentService(repository);

            try {
                service.load();
            } catch (java.io.IOException e) {
                JOptionPane.showMessageDialog(
                        null,
                        "Saved data could not be loaded.\n" + e.getMessage(),
                        "Load Error",
                        JOptionPane.WARNING_MESSAGE
                );
            }

            new MainFrame(service).setVisible(true);
        });
    }
}
