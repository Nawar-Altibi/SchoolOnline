package com.bootcamp.onlineschool.model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

/**
 * JUnit tests for Student class
 * Demonstrates:
 * - Test setup with @BeforeEach
 * - Assertions (assertEquals, assertTrue, assertThrows, etc.)
 * - Parameterized tests
 * - Test naming conventions
 * - Test organization
 */
@DisplayName("Student Class Tests")
public class StudentTest {

    private Student student;
    private Course java;
    private Course db;

    @BeforeEach
    public void setUp() {
        student = new Student("STU001", "John Doe", "john@school.edu", 20);
        java = new Course("CS101", "Java", 4);
        db = new Course("CS102", "Databases", 3);
    }

    @Test
    @DisplayName("Should create student with valid data")
    public void testStudentCreation() {
        assertNotNull(student);
        assertEquals("STU001", student.getStudentId());
        assertEquals("John Doe", student.getName());
        assertEquals("john@school.edu", student.getEmail());
        assertEquals(20, student.getAge());
        assertEquals(0.0, student.getGpa());
    }

    @Test
    @DisplayName("Should validate email format")
    public void testEmailValidation() {
        assertTrue(student.isValidEmail());

        Student invalidStudent = new Student("STU002", "Jane Doe", "invalid-email", 20);
        assertFalse(invalidStudent.isValidEmail());
    }

    @Test
    @DisplayName("Should set and get GPA correctly")
    public void testGpaSetterGetter() {
        student.setGpa(3.5);
        assertEquals(3.5, student.getGpa());

        student.setGpa(4.0);
        assertEquals(4.0, student.getGpa());

        student.setGpa(0.0);
        assertEquals(0.0, student.getGpa());
    }

    @Test
    @DisplayName("Should throw exception for invalid GPA")
    public void testInvalidGpa() {
        assertThrows(IllegalArgumentException.class, () -> student.setGpa(4.5));
        assertThrows(IllegalArgumentException.class, () -> student.setGpa(-1.0));
    }

    @Test
    @DisplayName("Should update student information")
    public void testUpdateStudentInfo() {
        student.setName("Jane Doe");
        student.setEmail("jane@school.edu");

        assertEquals("Jane Doe", student.getName());
        assertEquals("jane@school.edu", student.getEmail());
    }

    @Test
    @DisplayName("Should generate correct toString representation")
    public void testToString() {
        student.setGpa(3.8);
        String result = student.toString();

        assertTrue(result.contains("STU001"));
        assertTrue(result.contains("John Doe"));
        assertTrue(result.contains("john@school.edu"));
        assertTrue(result.contains("age=20"));
        assertTrue(result.contains("3.80"));
    }

    @Test
    @DisplayName("Should compare students by ID")
    public void testEqualsAndHashCode() {
        Student student2 = new Student("STU001", "Different Name", "different@school.edu", 30);
        Student student3 = new Student("STU002", "John Doe", "john@school.edu", 20);

        assertEquals(student, student2);
        assertNotEquals(student, student3);
        assertEquals(student.hashCode(), student2.hashCode());
    }

    // ---------- Exercise 1: age ----------

    @ParameterizedTest(name = "age {0} is valid")
    @ValueSource(ints = {16, 50, 100})
    @DisplayName("Should accept valid ages")
    public void testValidAges(int age) {
        Student s = new Student("STU010", "Valid Age", "valid@school.edu", age);
        assertEquals(age, s.getAge());
    }

    @ParameterizedTest(name = "age {0} is rejected")
    @ValueSource(ints = {15, 101, -5})
    @DisplayName("Should reject invalid ages in constructors and setter")
    public void testInvalidAges(int age) {
        assertThrows(IllegalArgumentException.class,
                () -> new Student("STU010", "Bad Age", "bad@school.edu", age));
        assertThrows(IllegalArgumentException.class,
                () -> new Student("STU010", "Bad Age", "bad@school.edu", age, 3.0));
        assertThrows(IllegalArgumentException.class, () -> student.setAge(age));
        assertEquals(20, student.getAge(), "failed update must not change age");
    }

    @Test
    @DisplayName("Should update age through setter")
    public void testAgeUpdate() {
        student.setAge(35);
        assertEquals(35, student.getAge());
    }

    // ---------- Exercise 2: school email domain ----------

    @ParameterizedTest(name = "{0} is valid")
    @ValueSource(strings = {"student@school.edu", "john.doe@school.edu", "JOHN@SCHOOL.EDU"})
    @DisplayName("Should accept @school.edu emails")
    public void testValidSchoolEmails(String email) {
        student.setEmail(email);
        assertTrue(student.isValidEmail());
    }

    @ParameterizedTest(name = "{0} is invalid")
    @ValueSource(strings = {"student@gmail.com", "student@school.com", "invalid",
            "@school.edu", "a@b@school.edu", "student@myschool.edu"})
    @DisplayName("Should reject non-school emails")
    public void testInvalidSchoolEmails(String email) {
        student.setEmail(email);
        assertFalse(student.isValidEmail());
    }

    @Test
    @DisplayName("Should reject null email")
    public void testNullEmail() {
        student.setEmail(null);
        assertFalse(student.isValidEmail());
    }

    // ---------- Exercise 4: enrollment ----------

    @Test
    @DisplayName("Should enroll in courses and total their credits")
    public void testEnrollment() {
        assertTrue(student.enrollInCourse(java));
        assertTrue(student.enrollInCourse(db));

        assertEquals(2, student.getEnrolledCourses().size());
        assertEquals(7, student.getTotalCredits());
    }

    @Test
    @DisplayName("Should prevent duplicate enrollment")
    public void testDuplicateEnrollment() {
        student.enrollInCourse(java);
        assertFalse(student.enrollInCourse(new Course("CS101", "Java (copy)", 4)));
        assertEquals(1, student.getEnrolledCourses().size());
        assertEquals(4, student.getTotalCredits());
    }

    @Test
    @DisplayName("Should reject null course")
    public void testEnrollNullCourse() {
        assertThrows(IllegalArgumentException.class, () -> student.enrollInCourse(null));
    }

    @Test
    @DisplayName("Should drop an enrolled course")
    public void testDropCourse() {
        student.enrollInCourse(java);
        student.enrollInCourse(db);

        assertTrue(student.dropCourse("CS101"));
        assertEquals(1, student.getEnrolledCourses().size());
        assertEquals(3, student.getTotalCredits());
    }

    @Test
    @DisplayName("Should return false when dropping a course not enrolled in")
    public void testDropNonExistentCourse() {
        student.enrollInCourse(java);
        assertFalse(student.dropCourse("CS999"));
        assertEquals(1, student.getEnrolledCourses().size());
    }

    @Test
    @DisplayName("Should have zero credits with no courses")
    public void testNoCourses() {
        assertTrue(student.getEnrolledCourses().isEmpty());
        assertEquals(0, student.getTotalCredits());
    }

    @Test
    @DisplayName("Enrolled courses list should be read-only")
    public void testEnrolledCoursesReadOnly() {
        assertThrows(UnsupportedOperationException.class,
                () -> student.getEnrolledCourses().add(java));
    }

    // ---------- Exercise 5: GPA calculator ----------

    @Test
    @DisplayName("Should calculate perfect GPA")
    public void testPerfectGpa() {
        Map<Course, String> grades = Map.of(java, "A", db, "A");
        assertEquals(4.0, student.calculateGpa(grades), 1e-9);
        assertEquals(4.0, student.getGpa(), 1e-9);
    }

    @Test
    @DisplayName("Should calculate credit-weighted GPA with mixed grades")
    public void testMixedGrades() {
        Course art = new Course("ART1", "Art", 1);
        Map<Course, String> grades = Map.of(java, "A", db, "C", art, "F");
        // (4*4 + 2*3 + 0*1) / 8 = 22 / 8 = 2.75
        assertEquals(2.75, student.calculateGpa(grades), 1e-9);
        assertEquals(2.75, student.getGpa(), 1e-9);
    }

    @Test
    @DisplayName("Should weigh courses by their credits")
    public void testDifferentCredits() {
        Course big = new Course("BIG", "Big", 5);
        Course small = new Course("SMALL", "Small", 1);
        // (4*5 + 1*1) / 6 = 3.5
        assertEquals(3.5, student.calculateGpa(Map.of(big, "A", small, "D")), 1e-9);
    }

    @Test
    @DisplayName("Should accept lower-case grades")
    public void testLowerCaseGrades() {
        assertEquals(3.0, student.calculateGpa(Map.of(java, "b")), 1e-9);
    }

    @Test
    @DisplayName("Should ignore invalid grades")
    public void testInvalidGradesIgnored() {
        Map<Course, String> grades = new HashMap<>();
        grades.put(java, "A");
        grades.put(db, "Z");
        grades.put(new Course("X1", "X", 2), null);
        assertEquals(4.0, student.calculateGpa(grades), 1e-9);
    }

    @Test
    @DisplayName("Should give 0.0 GPA when all grades are invalid")
    public void testAllInvalidGrades() {
        student.setGpa(3.0);
        assertEquals(0.0, student.calculateGpa(Map.of(java, "E+")), 1e-9);
        assertEquals(0.0, student.getGpa(), 1e-9);
    }

    @Test
    @DisplayName("Should give 0.0 GPA for empty or null grade map")
    public void testEmptyGrades() {
        student.setGpa(3.0);
        assertEquals(0.0, student.calculateGpa(Map.of()), 1e-9);
        assertEquals(0.0, student.getGpa(), 1e-9);
        assertEquals(0.0, student.calculateGpa(null), 1e-9);
    }
}
