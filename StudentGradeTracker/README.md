# Student Grade Tracker

A professional Java console application for managing student grades.

## Features
- Add, update, delete, and search students
- Multiple subjects per student
- Enter marks (0-100) and automatically calculate grade
- Calculate subject average, highest and lowest marks
- Calculate student average, percentage, GPA, pass/fail status
- Class statistics: average, highest scorer, lowest scorer, pass rate
- Sort students by name, average, or roll number
- Generate a complete summary report
- Save and load student data using a CSV file
- Clean menu-driven console UI
- Validation for duplicate roll numbers and invalid marks
- No external libraries required

## Requirements
- Java 17 or later
- IntelliJ IDEA, Eclipse, VS Code, or terminal

## Run from IntelliJ
1. Open the `StudentGradeTracker` folder.
2. Mark `src` as Sources Root if IntelliJ does not detect it automatically.
3. Open:
   `src/com/studenttracker/Main.java`
4. Run `Main.main()`.

## Run from terminal

### Windows
```bash
cd StudentGradeTracker
javac -d out src\com\studenttracker\*.java
java -cp out com.studenttracker.Main
```

### Linux/macOS
```bash
cd StudentGradeTracker
javac -d out src/com/studenttracker/*.java
java -cp out com.studenttracker.Main
```

The application creates `students.csv` automatically when you save data.

## Project structure
```text
StudentGradeTracker/
├── src/
│   └── com/
│       └── studenttracker/
│           ├── Main.java
│           ├── Student.java
│           ├── SubjectMark.java
│           ├── GradeCalculator.java
│           ├── StudentRepository.java
│           ├── CsvStudentRepository.java
│           ├── StudentService.java
│           └── ConsoleUI.java
├── .gitignore
└── README.md
```


## GUI Version
This version opens a professional Java Swing dashboard immediately after running `Main.java`.

The dashboard includes:
- Summary cards
- Add Student
- Manage Grades
- View Students
- Search Student
- Class Report
- Save Data
- Automatic save on exit
