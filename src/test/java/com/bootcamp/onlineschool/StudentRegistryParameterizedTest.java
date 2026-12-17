package com.bootcamp.onlineschool;

import com.bootcamp.onlineschool.model.Student;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.RepeatedTest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.CsvFileSource;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.time.Duration;
import java.util.stream.IntStream;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("StudentRegistry Parameterized Tests")
class StudentRegistryParameterizedTest {

    private StudentRegistry registry;

    @BeforeEach
    void setUp() {
        registry = new StudentRegistry();
    }

    @ParameterizedTest(name = "Valid email accepted: {0}")
    @DisplayName("Valid email formats are accepted")
    @ValueSource(strings = {
            "john@example.com",
            "jane.doe@example.com",
            "user+tag@example.org",
            "first_last@school.edu",
            "a@b.co",
            "student123@university.ac.uk",
            "name-with-dash@mail.com",
            "UPPER@EXAMPLE.COM",
            "mixed.Case@Example.Net",
            "numbers99@domain99.io"
    })
    void validEmails(String email) {
        Student student = new Student("S1", "Test", email);
        assertTrue(student.isValidEmail());
        assertDoesNotThrow(() -> registry.addStudent(student));
        assertEquals(1, registry.getStudentCount());
    }

    @ParameterizedTest(name = "Invalid email rejected: \"{0}\"")
    @DisplayName("Invalid email formats are rejected")
    @ValueSource(strings = {
            "plainaddress",
            "missingat.example.com",
            "user@nodot",
            "",
            "   ",
            "@",
            "user@localhost",
            "no-at-no-dot",
            "user at example dot com",
            "justtext"
    })
    void invalidEmails(String email) {
        Student student = new Student("S1", "Test", email);
        assertFalse(student.isValidEmail());
        assertThrows(IllegalArgumentException.class, () -> registry.addStudent(student));
        assertEquals(0, registry.getStudentCount());
    }

    @ParameterizedTest(name = "{0} / {1} has GPA {3}")
    @DisplayName("GPA boundary values are stored and retrievable")
    @CsvSource({
            "S001, Alice, alice@school.com, 0.0",
            "S002, Bob, bob@school.com, 1.5",
            "S003, Carol, carol@school.com, 2.0",
            "S004, Dave, dave@school.com, 2.5",
            "S005, Eve, eve@school.com, 3.0",
            "S006, Frank, frank@school.com, 3.5",
            "S007, Grace, grace@school.com, 4.0"
    })
    void gpaValues(String id, String name, String email, double gpa) {
        registry.addStudent(new Student(id, name, email, gpa));
        Student found = registry.findStudentById(id);
        assertAll(
                () -> assertNotNull(found),
                () -> assertEquals(name, found.getName()),
                () -> assertEquals(email, found.getEmail()),
                () -> assertEquals(gpa, found.getGpa(), 0.001));
    }

    static Stream<Arguments> fifteenStudents() {
        return IntStream.rangeClosed(1, 15).mapToObj(i -> Arguments.of(
                String.format("BULK%03d", i),
                "Student " + i,
                "student" + i + "@school.com",
                Math.min(4.0, i * 0.25)));
    }

    @ParameterizedTest(name = "Find {0} after bulk add")
    @DisplayName("Bulk students can each be found by ID")
    @MethodSource("fifteenStudents")
    void bulkStudentsFoundById(String id, String name, String email, double gpa) {
        fifteenStudents().forEach(a -> {
            Object[] v = a.get();
            registry.addStudent(new Student((String) v[0], (String) v[1], (String) v[2], (double) v[3]));
        });
        Student found = registry.findStudentById(id);
        assertAll(
                () -> assertEquals(15, registry.getStudentCount()),
                () -> assertNotNull(found),
                () -> assertEquals(name, found.getName()),
                () -> assertEquals(email, found.getEmail()),
                () -> assertEquals(gpa, found.getGpa(), 0.001));
    }

    @Test
    @DisplayName("Adding all 15 bulk students results in the expected registry state")
    void bulkAddRegistryState() {
        fifteenStudents().forEach(a -> {
            Object[] v = a.get();
            registry.addStudent(new Student((String) v[0], (String) v[1], (String) v[2], (double) v[3]));
        });
        assertAll(
                () -> assertEquals(15, registry.getStudentCount()),
                () -> assertTrue(registry.getAverageGpa() > 0),
                () -> assertEquals(15, registry.getAllStudentsSortedByName().size()));
    }

    @Nested
    @DisplayName("Bonus: CSV file source")
    class CsvFileTests {

        @ParameterizedTest(name = "CSV row {index}: {0}")
        @DisplayName("All 20 students from test-students.csv load with intact data")
        @CsvFileSource(resources = "/test-students.csv", numLinesToSkip = 1)
        void csvStudents(String id, String name, String email, double gpa) {
            registry.addStudent(new Student(id, name, email, gpa));
            Student found = registry.findStudentById(id);
            assertAll(
                    () -> assertNotNull(found),
                    () -> assertEquals(name, found.getName()),
                    () -> assertEquals(email, found.getEmail()),
                    () -> assertEquals(gpa, found.getGpa(), 0.001));
        }
    }

    @Nested
    @DisplayName("Bonus: Performance Tests")
    class PerformanceTests {

        private void fill(int n) {
            for (int i = 0; i < n; i++) {
                registry.addStudent(new Student("P" + i, "Perf " + i, "p" + i + "@school.com", (i % 41) / 10.0));
            }
        }

        @RepeatedTest(5)
        @DisplayName("Adding 1000 students completes within 1 second")
        void addThousand() {
            assertTimeout(Duration.ofSeconds(1), () -> fill(1000));
            assertEquals(1000, registry.getStudentCount());
        }

        @RepeatedTest(5)
        @DisplayName("Searching 1000 students by ID and name is fast")
        void searchThousand() {
            fill(1000);
            assertTimeout(Duration.ofMillis(500), () -> {
                for (int i = 0; i < 1000; i++) {
                    assertNotNull(registry.findStudentById("P" + i));
                }
                assertEquals(1, registry.findStudentsByName("Perf 999").size());
            });
        }

        @RepeatedTest(5)
        @DisplayName("Sorting 1000 students completes within 1 second")
        void sortThousand() {
            fill(1000);
            assertTimeout(Duration.ofSeconds(1), () -> {
                assertEquals(1000, registry.getAllStudentsSortedByGpa().size());
                assertEquals(1000, registry.getAllStudentsSortedByName().size());
            });
        }
    }
}
