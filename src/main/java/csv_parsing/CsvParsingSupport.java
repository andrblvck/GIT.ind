package csv_parsing;

import lab2.model.Student;

import java.util.List;

/**
 * Common CSV parsing helpers: averages, printing, validation of parsed rows.
 */
public final class CsvParsingSupport {

    private CsvParsingSupport() {
    }

    /**
     * Computes the arithmetic mean of student grades; empty list yields 0.0.
     *
     * @param students parsed students
     * @return average grade
     */
    public static double averageGrade(List<Student> students) {
        if (students.isEmpty()) {
            return 0.0;
        }
        double sum = 0.0;
        for (Student s : students) {
            sum += s.getGrade();
        }
        return sum / students.size();
    }

    /**
     * Prints each student, total count, and average grade to standard out.
     *
     * @param label  demo label (parser name)
     * @param students parsed students
     */
    public static void printSummary(String label, List<Student> students) {
        System.out.println("=== " + label + " ===");
        for (Student s : students) {
            System.out.println(s);
        }
        System.out.println("Records: " + students.size());
        System.out.println("Average grade: " + averageGrade(students));
        System.out.println();
    }
}
