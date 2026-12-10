package com.bootcamp.onlineschool.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;

/**
 * Student class demonstrating:
 * - Inheritance from {@link User} (Exercise 7)
 * - Encapsulation with validated setters (age: Exercise 1, GPA)
 * - Constructor overloading
 * - Composition with {@link Course} (Exercise 4)
 * - Weighted GPA calculation with maps (Exercise 5)
 */
public class Student extends User {
    public static final int MIN_AGE = 16;
    public static final int MAX_AGE = 100;

    private static final Map<String, Double> GRADE_POINTS = Map.of(
            "A", 4.0, "B", 3.0, "C", 2.0, "D", 1.0, "F", 0.0);

    private int age;
    private double gpa;
    private final List<Course> enrolledCourses = new ArrayList<>();

    /**
     * Constructor with required fields; GPA starts at 0.0.
     *
     * @throws IllegalArgumentException if age is outside 16-100
     */
    public Student(String studentId, String name, String email, int age) {
        this(studentId, name, email, age, 0.0);
    }

    /**
     * Constructor with all fields.
     *
     * @throws IllegalArgumentException if age is outside 16-100 or GPA outside 0.0-4.0
     */
    public Student(String studentId, String name, String email, int age, double gpa) {
        super(studentId, name, email);
        setAge(age);
        setGpa(gpa);
    }

    @Override
    public String getRole() {
        return "Student";
    }

    /** @return the student ID (same as {@link #getId()}) */
    public String getStudentId() {
        return getId();
    }

    /** @param studentId the new student ID (same as {@link #setId(String)}) */
    public void setStudentId(String studentId) {
        setId(studentId);
    }

    /** @return the student's age */
    public int getAge() {
        return age;
    }

    /**
     * @param age the new age, between {@value #MIN_AGE} and {@value #MAX_AGE} inclusive
     * @throws IllegalArgumentException if the age is out of range
     */
    public void setAge(int age) {
        if (age < MIN_AGE || age > MAX_AGE) {
            throw new IllegalArgumentException(
                    "Age must be between " + MIN_AGE + " and " + MAX_AGE);
        }
        this.age = age;
    }

    /** @return the GPA */
    public double getGpa() {
        return gpa;
    }

    /**
     * @param gpa the new GPA, between 0.0 and 4.0 inclusive
     * @throws IllegalArgumentException if the GPA is out of range
     */
    public void setGpa(double gpa) {
        if (gpa >= 0.0 && gpa <= 4.0) {
            this.gpa = gpa;
        } else {
            throw new IllegalArgumentException("GPA must be between 0.0 and 4.0");
        }
    }

    /**
     * Enrolls the student in a course. Enrolling twice in the same course has no effect.
     *
     * @param course the course to enroll in
     * @return true if the student was enrolled, false if already enrolled
     * @throws IllegalArgumentException if the course is null
     */
    public boolean enrollInCourse(Course course) {
        if (course == null) {
            throw new IllegalArgumentException("Course cannot be null");
        }
        if (enrolledCourses.contains(course)) {
            return false;
        }
        return enrolledCourses.add(course);
    }

    /**
     * Drops a course by its ID.
     *
     * @param courseId the ID of the course to drop
     * @return true if a course was removed, false if the student was not enrolled in it
     */
    public boolean dropCourse(String courseId) {
        return enrolledCourses.removeIf(c -> c.getCourseId().equals(courseId));
    }

    /** @return a read-only view of the enrolled courses */
    public List<Course> getEnrolledCourses() {
        return Collections.unmodifiableList(enrolledCourses);
    }

    /** @return the sum of credits of all enrolled courses */
    public int getTotalCredits() {
        return enrolledCourses.stream().mapToInt(Course::getCredits).sum();
    }

    /**
     * Calculates a credit-weighted GPA (A=4, B=3, C=2, D=1, F=0) and stores it in this student.
     * Grades are case-insensitive; entries with an unknown grade or a null course are ignored.
     * If no valid entries remain, the GPA becomes 0.0.
     *
     * @param grades map of course to letter grade
     * @return the calculated GPA
     */
    public double calculateGpa(Map<Course, String> grades) {
        double weightedPoints = 0.0;
        int totalCredits = 0;
        if (grades != null) {
            for (Map.Entry<Course, String> entry : grades.entrySet()) {
                Double points = toGradePoints(entry.getValue());
                if (entry.getKey() == null || points == null) {
                    continue;
                }
                int credits = entry.getKey().getCredits();
                weightedPoints += points * credits;
                totalCredits += credits;
            }
        }
        double result = totalCredits == 0 ? 0.0 : weightedPoints / totalCredits;
        setGpa(result);
        return result;
    }

    private static Double toGradePoints(String grade) {
        return grade == null ? null : GRADE_POINTS.get(grade.trim().toUpperCase());
    }

    @Override
    public String toString() {
        return String.format("Student{id='%s', name='%s', email='%s', age=%d, gpa=%.2f}",
                getId(), getName(), getEmail(), age, gpa);
    }
}
