package xml_parsing;

import lab2.model.Student;

import java.util.List;

/**
 * Shared XML demo output helpers.
 */
public final class XmlParsingSupport {

    private XmlParsingSupport() {
    }

    /**
     * Prints a titled list of students.
     *
     * @param title    section title
     * @param students rows to print
     */
    public static void printSection(String title, List<Student> students) {
        System.out.println("=== " + title + " ===");
        for (Student s : students) {
            System.out.println(s);
        }
        System.out.println("Count: " + students.size());
        System.out.println();
    }
}
