package lab2.model;

import java.util.Objects;

/**
 * Immutable student record used across CSV, XML, and JSON parsing modules.
 */
public final class Student {

    private final int id;
    private final String name;
    private final int age;
    private final double grade;

    /**
     * Builds a student with the given attributes.
     *
     * @param id    unique identifier
     * @param name  full name
     * @param age   age in years
     * @param grade numeric grade
     */
    public Student(int id, String name, int age, double grade) {
        this.id = id;
        this.name = Objects.requireNonNull(name, "name");
        this.age = age;
        this.grade = grade;
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public int getAge() {
        return age;
    }

    public double getGrade() {
        return grade;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        Student student = (Student) o;
        return id == student.id
                && age == student.age
                && Double.compare(student.grade, grade) == 0
                && name.equals(student.name);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, name, age, grade);
    }

    @Override
    public String toString() {
        return "Student{id=" + id + ", name='" + name + "', age=" + age + ", grade=" + grade + '}';
    }
}
