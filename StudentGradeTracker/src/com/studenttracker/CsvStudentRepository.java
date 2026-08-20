package com.studenttracker;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class CsvStudentRepository implements StudentRepository {
    private final Path filePath;

    public CsvStudentRepository(Path filePath) {
        this.filePath = filePath;
    }

    @Override
    public void save(List<Student> students) throws IOException {
        try (BufferedWriter writer = Files.newBufferedWriter(
                filePath, StandardCharsets.UTF_8)) {

            writer.write("rollNumber,name,email,subjectName,marks");
            writer.newLine();

            for (Student student : students) {
                for (SubjectMark subject : student.getSubjects()) {
                    writer.write(String.join(",",
                            escape(String.valueOf(student.getRollNumber())),
                            escape(student.getName()),
                            escape(student.getEmail()),
                            escape(subject.getSubjectName()),
                            String.valueOf(subject.getMarks())
                    ));
                    writer.newLine();
                }
            }
        }
    }

    @Override
    public List<Student> load() throws IOException {
        if (!Files.exists(filePath)) {
            return new ArrayList<>();
        }

        Map<Integer, Student> students = new LinkedHashMap<>();

        try (BufferedReader reader = Files.newBufferedReader(
                filePath, StandardCharsets.UTF_8)) {

            String line = reader.readLine(); // header

            while ((line = reader.readLine()) != null) {
                if (line.isBlank()) continue;

                List<String> fields = parseCsvLine(line);
                if (fields.size() != 5) continue;

                int roll = Integer.parseInt(fields.get(0));
                String name = fields.get(1);
                String email = fields.get(2);
                String subject = fields.get(3);
                double marks = Double.parseDouble(fields.get(4));

                Student student = students.computeIfAbsent(
                        roll, r -> new Student(r, name, email)
                );
                student.addOrUpdateSubject(subject, marks);
            }
        }

        return new ArrayList<>(students.values());
    }

    private static String escape(String value) {
        if (value.contains(",") || value.contains("\"") || value.contains("\n")) {
            return "\"" + value.replace("\"", "\"\"") + "\"";
        }
        return value;
    }

    private static List<String> parseCsvLine(String line) {
        List<String> values = new ArrayList<>();
        StringBuilder current = new StringBuilder();
        boolean quoted = false;

        for (int i = 0; i < line.length(); i++) {
            char ch = line.charAt(i);

            if (ch == '"') {
                if (quoted && i + 1 < line.length() && line.charAt(i + 1) == '"') {
                    current.append('"');
                    i++;
                } else {
                    quoted = !quoted;
                }
            } else if (ch == ',' && !quoted) {
                values.add(current.toString());
                current.setLength(0);
            } else {
                current.append(ch);
            }
        }

        values.add(current.toString());
        return values;
    }
}
