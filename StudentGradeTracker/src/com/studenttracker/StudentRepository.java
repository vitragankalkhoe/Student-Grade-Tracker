package com.studenttracker;

import java.io.IOException;
import java.util.List;

public interface StudentRepository {
    void save(List<Student> students) throws IOException;
    List<Student> load() throws IOException;
}
