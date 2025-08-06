package studentrecords;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

import java.util.List;

public class StudentDatabaseTest {
    private StudentDatabase db;

    @BeforeEach
    public void setup() {
        db = new StudentDatabase();
        db.addStudent(new Student(1, "Alice", 9.0));
    }

    @Test
    public void testAddStudent() {
        List<Student> list = db.getAllStudents();
        assertEquals(1, list.size());
        assertEquals("Alice", list.get(0).getName());
    }

    @Test
    public void testUpdateStudent() {
        boolean updated = db.updateStudent(1, "Alicia", 9.1);
        assertTrue(updated);
        assertEquals(9.1, db.getAllStudents().get(0).getCgpa());
    }

    @Test
    public void testDeleteStudent() {
        boolean deleted = db.deleteStudent(1);
        assertTrue(deleted);
        assertEquals(0, db.getAllStudents().size());
    }

    @Test
    public void testDeleteInvalidStudent() {
        boolean deleted = db.deleteStudent(99);
        assertFalse(deleted);
    }
}
