package lab2.util;

import lab2.model.Student;

import java.util.List;

/**
 * Shared sample student data for writers, demos, and tests.
 */
public final class StudentSamples {

    private StudentSamples() {
    }

    /**
     * Returns the canonical list of five sample students used across formats.
     *
     * @return unmodifiable logical set of students (new list instance)
     */
    public static List<Student> fiveStudents() {
        return List.of(
                new Student(1, "Alice Johnson", 20, 88.5),
                new Student(2, "Bob Smith", 21, 76.0),
                new Student(3, "Carol Davis", 19, 92.3),
                new Student(4, "David Lee", 22, 81.7),
                new Student(5, "Eva Brown", 20, 95.0)
        );
    }
}
