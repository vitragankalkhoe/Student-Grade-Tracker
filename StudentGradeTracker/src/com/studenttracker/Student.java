package com.studenttracker;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.OptionalDouble;

public class Student {
    private final int rollNumber;
    private String name;
    private String email;
    private final List<SubjectMark> subjects;

    public Student(int rollNumber, String name, String email) {
        if (rollNumber <= 0) {
            throw new IllegalArgumentException("Roll number must be positive.");
        }
        this.rollNumber = rollNumber;
        this.name = validateName(name);
        this.email = email == null ? "" : email.trim();
        this.subjects = new ArrayList<>();
    }

    public int getRollNumber() {
        return rollNumber;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = validateName(name);
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email == null ? "" : email.trim();
    }

    public List<SubjectMark> getSubjects() {
        return List.copyOf(subjects);
    }

    public void addOrUpdateSubject(String subjectName, double marks) {
        for (SubjectMark subject : subjects) {
            if (subject.getSubjectName().equalsIgnoreCase(subjectName.trim())) {
                subject.setMarks(marks);
                return;
            }
        }
        subjects.add(new SubjectMark(subjectName, marks));
    }

    public boolean removeSubject(String subjectName) {
        return subjects.removeIf(
            s -> s.getSubjectName().equalsIgnoreCase(subjectName.trim())
        );
    }

    public double getAverage() {
        return subjects.stream()
                .mapToDouble(SubjectMark::getMarks)
                .average()
                .orElse(0.0);
    }

    public double getHighest() {
        return subjects.stream()
                .mapToDouble(SubjectMark::getMarks)
                .max()
                .orElse(0.0);
    }

    public double getLowest() {
        return subjects.stream()
                .mapToDouble(SubjectMark::getMarks)
                .min()
                .orElse(0.0);
    }

    public double getPercentage() {
        return getAverage();
    }

    public double getGpa() {
        if (subjects.isEmpty()) {
            return 0.0;
        }

        double totalPoints = subjects.stream()
                .mapToDouble(s -> GradeCalculator.gpaPointFromMarks(s.getMarks()))
                .sum();

        return totalPoints / subjects.size();
    }

    public boolean isPassed() {
        return !subjects.isEmpty() &&
                subjects.stream().allMatch(s -> s.getMarks() >= 40);
    }

    public String getOverallGrade() {
        return GradeCalculator.gradeFromMarks(getAverage());
    }

    public boolean hasSubjects() {
        return !subjects.isEmpty();
    }

    public OptionalDouble getAverageOptional() {
        return subjects.stream().mapToDouble(SubjectMark::getMarks).average();
    }

    public List<SubjectMark> getSortedSubjects() {
        return subjects.stream()
                .sorted(Comparator.comparing(SubjectMark::getSubjectName, String.CASE_INSENSITIVE_ORDER))
                .toList();
    }

    private static String validateName(String value) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("Student name cannot be empty.");
        }
        return value.trim();
    }

    @Override
    public String toString() {
        return String.format(
                "%-8d %-25s %-10s %-10s %-10s",
                rollNumber,
                name,
                String.format("%.2f", getAverage()),
                getOverallGrade(),
                isPassed() ? "PASS" : "FAIL"
        );
    }
}
