package com.studenttracker;

import java.io.IOException;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

public class StudentService {
    private final List<Student> students;
    private final StudentRepository repository;

    public StudentService(StudentRepository repository) {
        this.repository = repository;
        this.students = new java.util.ArrayList<>();
    }

    public List<Student> getStudents() {
        return List.copyOf(students);
    }

    public void load() throws IOException {
        students.clear();
        students.addAll(repository.load());
    }

    public void save() throws IOException {
        repository.save(students);
    }

    public void addStudent(Student student) {
        if (findByRollNumber(student.getRollNumber()).isPresent()) {
            throw new IllegalArgumentException(
                    "A student with roll number " + student.getRollNumber() + " already exists."
            );
        }
        students.add(student);
    }

    public boolean deleteStudent(int rollNumber) {
        return students.removeIf(s -> s.getRollNumber() == rollNumber);
    }

    public Optional<Student> findByRollNumber(int rollNumber) {
        return students.stream()
                .filter(s -> s.getRollNumber() == rollNumber)
                .findFirst();
    }

    public List<Student> search(String keyword) {
        String query = keyword.toLowerCase(Locale.ROOT).trim();

        return students.stream()
                .filter(s ->
                        s.getName().toLowerCase(Locale.ROOT).contains(query)
                                || String.valueOf(s.getRollNumber()).contains(query)
                                || s.getEmail().toLowerCase(Locale.ROOT).contains(query))
                .toList();
    }

    public List<Student> sortedByName() {
        return students.stream()
                .sorted(Comparator.comparing(Student::getName, String.CASE_INSENSITIVE_ORDER))
                .toList();
    }

    public List<Student> sortedByAverageDescending() {
        return students.stream()
                .sorted(Comparator.comparingDouble(Student::getAverage).reversed())
                .toList();
    }

    public List<Student> sortedByRollNumber() {
        return students.stream()
                .sorted(Comparator.comparingInt(Student::getRollNumber))
                .toList();
    }

    public double classAverage() {
        return students.stream()
                .filter(Student::hasSubjects)
                .mapToDouble(Student::getAverage)
                .average()
                .orElse(0.0);
    }

    public Optional<Student> highestScorer() {
        return students.stream()
                .filter(Student::hasSubjects)
                .max(Comparator.comparingDouble(Student::getAverage));
    }

    public Optional<Student> lowestScorer() {
        return students.stream()
                .filter(Student::hasSubjects)
                .min(Comparator.comparingDouble(Student::getAverage));
    }

    public double passRate() {
        long evaluated = students.stream().filter(Student::hasSubjects).count();
        if (evaluated == 0) return 0.0;

        long passed = students.stream()
                .filter(Student::hasSubjects)
                .filter(Student::isPassed)
                .count();

        return passed * 100.0 / evaluated;
    }
}
