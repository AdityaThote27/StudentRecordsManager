package studentrecords;

import java.util.*;

public class StudentDatabase {
    private final Map<Integer, Student> students = new HashMap<>();

    public void addStudent(Student student) {
        students.put(student.getId(), student);
    }

    public boolean updateStudent(int id, String name, double cgpa) {
        Student student = students.get(id);
        if (student != null) {
            student.setName(name);
            student.setCgpa(cgpa);
            return true;
        }
        return false;
    }

    public boolean deleteStudent(int id) {
        return students.remove(id) != null;
    }

    public List<Student> getAllStudents() {
        return new ArrayList<>(students.values());
    }
}
