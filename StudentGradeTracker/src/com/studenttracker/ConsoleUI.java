package com.studenttracker;

import java.io.IOException;
import java.util.Comparator;
import java.util.List;
import java.util.Scanner;

public class ConsoleUI {
    private final Scanner scanner = new Scanner(System.in);
    private final StudentService service;

    public ConsoleUI(StudentService service) {
        this.service = service;
    }

    public void start() {
        printWelcome();

        try {
            service.load();
        } catch (IOException e) {
            System.out.println("Could not load saved data: " + e.getMessage());
        }

        boolean running = true;

        while (running) {
            printMenu();
            int choice = readInt("Enter your choice: ");

            try {
                switch (choice) {
                    case 1 -> addStudent();
                    case 2 -> addOrUpdateSubject();
                    case 3 -> updateStudent();
                    case 4 -> deleteStudent();
                    case 5 -> showStudentDetails();
                    case 6 -> showAllStudents(service.getStudents());
                    case 7 -> searchStudents();
                    case 8 -> sortStudents();
                    case 9 -> showClassReport();
                    case 10 -> saveData();
                    case 0 -> {
                        saveBeforeExit();
                        running = false;
                    }
                    default -> System.out.println("Invalid menu choice.");
                }
            } catch (IllegalArgumentException e) {
                System.out.println("Error: " + e.getMessage());
            }

            if (running) {
                pause();
            }
        }

        System.out.println("\nThank you for using Student Grade Tracker!");
    }

    private void printWelcome() {
        System.out.println("\n==========================================================");
        System.out.println("                 STUDENT GRADE TRACKER");
        System.out.println("==========================================================");
        System.out.println("Professional console-based grade management system");
    }

    private void printMenu() {
        System.out.println("\n---------------------- MAIN MENU -------------------------");
        System.out.println("1. Add Student");
        System.out.println("2. Add / Update Subject Marks");
        System.out.println("3. Update Student Information");
        System.out.println("4. Delete Student");
        System.out.println("5. View Student Details");
        System.out.println("6. View All Students");
        System.out.println("7. Search Student");
        System.out.println("8. Sort Students");
        System.out.println("9. Class Summary Report");
        System.out.println("10. Save Data");
        System.out.println("0. Exit");
        System.out.println("-----------------------------------------------------------");
    }

    private void addStudent() {
        int roll = readInt("Roll number: ");
        String name = readRequired("Student name: ");
        String email = readOptional("Email (optional): ");

        Student student = new Student(roll, name, email);
        service.addStudent(student);

        System.out.println("Student added successfully.");

        if (readYesNo("Add subjects now? (y/n): ")) {
            addSubjectsToStudent(student);
        }
    }

    private void addOrUpdateSubject() {
        Student student = findStudent();
        if (student == null) return;

        String subject = readRequired("Subject name: ");
        double marks = readDouble("Marks (0-100): ");

        student.addOrUpdateSubject(subject, marks);
        System.out.println("Subject marks saved successfully.");
    }

    private void addSubjectsToStudent(Student student) {
        System.out.println("Enter subjects. Type 'done' as subject name to finish.");

        while (true) {
            String subject = readRequired("Subject: ");
            if (subject.equalsIgnoreCase("done")) {
                break;
            }

            double marks = readDouble("Marks (0-100): ");
            student.addOrUpdateSubject(subject, marks);
            System.out.println("Saved: " + subject + " = " + marks);
        }
    }

    private void updateStudent() {
        Student student = findStudent();
        if (student == null) return;

        System.out.println("1. Update name");
        System.out.println("2. Update email");
        System.out.println("3. Add / update subject");
        int choice = readInt("Choose: ");

        switch (choice) {
            case 1 -> {
                String name = readRequired("New name: ");
                student.setName(name);
                System.out.println("Name updated.");
            }
            case 2 -> {
                student.setEmail(readOptional("New email: "));
                System.out.println("Email updated.");
            }
            case 3 -> addOrUpdateSubjectFor(student);
            default -> System.out.println("Invalid choice.");
        }
    }

    private void addOrUpdateSubjectFor(Student student) {
        String subject = readRequired("Subject name: ");
        double marks = readDouble("Marks (0-100): ");
        student.addOrUpdateSubject(subject, marks);
        System.out.println("Subject updated.");
    }

    private void deleteStudent() {
        int roll = readInt("Roll number to delete: ");
        Student student = service.findByRollNumber(roll).orElse(null);

        if (student == null) {
            System.out.println("Student not found.");
            return;
        }

        if (readYesNo("Delete " + student.getName() + "? (y/n): ")) {
            service.deleteStudent(roll);
            System.out.println("Student deleted.");
        } else {
            System.out.println("Delete cancelled.");
        }
    }

    private void showStudentDetails() {
        Student student = findStudent();
        if (student == null) return;

        printStudentDetails(student);
    }

    private void printStudentDetails(Student student) {
        System.out.println("\n================ STUDENT DETAILS =================");
        System.out.println("Roll Number : " + student.getRollNumber());
        System.out.println("Name        : " + student.getName());
        System.out.println("Email       : " + (student.getEmail().isBlank() ? "-" : student.getEmail()));
        System.out.println("--------------------------------------------------");
        System.out.printf("%-25s %-10s %-10s%n", "Subject", "Marks", "Grade");
        System.out.println("--------------------------------------------------");

        if (!student.hasSubjects()) {
            System.out.println("No subjects added yet.");
        } else {
            student.getSortedSubjects().forEach(s ->
                    System.out.printf("%-25s %-10.2f %-10s%n",
                            s.getSubjectName(), s.getMarks(), s.getGrade()));
        }

        System.out.println("--------------------------------------------------");
        System.out.printf("Average     : %.2f%n", student.getAverage());
        System.out.printf("Highest     : %.2f%n", student.getHighest());
        System.out.printf("Lowest      : %.2f%n", student.getLowest());
        System.out.printf("Percentage  : %.2f%%%n", student.getPercentage());
        System.out.printf("GPA (10)    : %.2f%n", student.getGpa());
        System.out.println("Overall     : " + student.getOverallGrade());
        System.out.println("Status      : " + (student.isPassed() ? "PASS" : "FAIL"));
    }

    private void showAllStudents(List<Student> students) {
        System.out.println("\n================ ALL STUDENTS =================");
        if (students.isEmpty()) {
            System.out.println("No students available.");
            return;
        }

        System.out.printf("%-8s %-25s %-10s %-10s %-10s%n",
                "Roll", "Name", "Average", "Grade", "Status");
        System.out.println("---------------------------------------------------------------");

        students.forEach(System.out::println);
    }

    private void searchStudents() {
        String keyword = readRequired("Enter name, roll number, or email: ");
        List<Student> results = service.search(keyword);
        showAllStudents(results);
    }

    private void sortStudents() {
        System.out.println("1. Name (A-Z)");
        System.out.println("2. Average (High-Low)");
        System.out.println("3. Roll Number");
        int choice = readInt("Sort by: ");

        List<Student> sorted = switch (choice) {
            case 1 -> service.sortedByName();
            case 2 -> service.sortedByAverageDescending();
            case 3 -> service.sortedByRollNumber();
            default -> null;
        };

        if (sorted == null) {
            System.out.println("Invalid sort choice.");
            return;
        }

        showAllStudents(sorted);
    }

    private void showClassReport() {
        System.out.println("\n================ CLASS SUMMARY REPORT ================");

        List<Student> students = service.getStudents();
        long evaluated = students.stream().filter(Student::hasSubjects).count();

        System.out.println("Total Students     : " + students.size());
        System.out.println("Students Evaluated : " + evaluated);
        System.out.printf("Class Average      : %.2f%n", service.classAverage());
        System.out.printf("Pass Rate          : %.2f%%%n", service.passRate());

        service.highestScorer().ifPresent(s ->
                System.out.printf("Highest Scorer     : %s (%d) - %.2f%%%n",
                        s.getName(), s.getRollNumber(), s.getAverage()));

        service.lowestScorer().ifPresent(s ->
                System.out.printf("Lowest Scorer      : %s (%d) - %.2f%%%n",
                        s.getName(), s.getRollNumber(), s.getAverage()));

        System.out.println("\nTop Performers");
        service.sortedByAverageDescending().stream()
                .limit(5)
                .forEach(s -> System.out.printf(
                        "%-25s %-8d %.2f%%%n",
                        s.getName(), s.getRollNumber(), s.getAverage()
                ));

        System.out.println("\nGrade Distribution");
        printGradeDistribution();

        System.out.println("=======================================================");
    }

    private void printGradeDistribution() {
        long aPlus = countGrade("A+");
        long a = countGrade("A");
        long bPlus = countGrade("B+");
        long b = countGrade("B");
        long c = countGrade("C");
        long d = countGrade("D");
        long f = countGrade("F");

        System.out.printf("A+ : %d | A : %d | B+ : %d | B : %d | C : %d | D : %d | F : %d%n",
                aPlus, a, bPlus, b, c, d, f);
    }

    private long countGrade(String grade) {
        return service.getStudents().stream()
                .filter(Student::hasSubjects)
                .filter(s -> s.getOverallGrade().equals(grade))
                .count();
    }

    private void saveData() {
        try {
            service.save();
            System.out.println("Data saved successfully to students.csv");
        } catch (IOException e) {
            System.out.println("Save failed: " + e.getMessage());
        }
    }

    private void saveBeforeExit() {
        try {
            service.save();
            System.out.println("Data saved automatically.");
        } catch (IOException e) {
            System.out.println("Warning: data could not be saved: " + e.getMessage());
        }
    }

    private Student findStudent() {
        int roll = readInt("Enter roll number: ");
        Student student = service.findByRollNumber(roll).orElse(null);

        if (student == null) {
            System.out.println("Student not found.");
        }

        return student;
    }

    private String readRequired(String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim();
            if (!input.isBlank()) {
                return input;
            }
            System.out.println("This field is required.");
        }
    }

    private String readOptional(String prompt) {
        System.out.print(prompt);
        return scanner.nextLine().trim();
    }

    private int readInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim();

            try {
                return Integer.parseInt(input);
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid integer.");
            }
        }
    }

    private double readDouble(String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim();

            try {
                return Double.parseDouble(input);
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid number.");
            }
        }
    }

    private boolean readYesNo(String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim().toLowerCase();

            if (input.equals("y") || input.equals("yes")) return true;
            if (input.equals("n") || input.equals("no")) return false;

            System.out.println("Please enter y or n.");
        }
    }

    private void pause() {
        System.out.print("\nPress Enter to continue...");
        scanner.nextLine();
    }
}
