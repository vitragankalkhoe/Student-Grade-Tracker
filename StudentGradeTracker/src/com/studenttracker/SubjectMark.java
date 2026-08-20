package com.studenttracker;

import java.util.Objects;

public class SubjectMark {
    private final String subjectName;
    private double marks;

    public SubjectMark(String subjectName, double marks) {
        this.subjectName = validateSubjectName(subjectName);
        setMarks(marks);
    }

    public String getSubjectName() {
        return subjectName;
    }

    public double getMarks() {
        return marks;
    }

    public void setMarks(double marks) {
        if (marks < 0 || marks > 100) {
            throw new IllegalArgumentException("Marks must be between 0 and 100.");
        }
        this.marks = marks;
    }

    public String getGrade() {
        return GradeCalculator.gradeFromMarks(marks);
    }

    private static String validateSubjectName(String value) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("Subject name cannot be empty.");
        }
        return value.trim();
    }

    @Override
    public String toString() {
        return subjectName + ": " + String.format("%.2f", marks) + " (" + getGrade() + ")";
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof SubjectMark that)) return false;
        return subjectName.equalsIgnoreCase(that.subjectName);
    }

    @Override
    public int hashCode() {
        return Objects.hash(subjectName.toLowerCase());
    }
}
