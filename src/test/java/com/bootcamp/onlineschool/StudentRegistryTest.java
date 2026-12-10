package com.bootcamp.onlineschool;

import com.bootcamp.onlineschool.comparator.StudentGpaNameComparator;
import com.bootcamp.onlineschool.comparator.StudentNameComparator;
import com.bootcamp.onlineschool.model.Student;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.*;

/**
 * JUnit tests for StudentRegistry class
 * Demonstrates:
 * - Testing collections
 * - Testing search and filter operations
 * - Testing sorting
 * - Testing edge cases
 */
@DisplayName("StudentRegistry Class Tests")
public class StudentRegistryTest {

    private StudentRegistry registry;
    private Student student1;
    private Student student2;
    private Student student3;

    @BeforeEach
    public void setUp() {
        registry = new StudentRegistry();
        student1 = new Student("STU001", "Alice Johnson", "alice@school.edu", 20, 3.8);
        student2 = new Student("STU002", "Bob Smith", "bob@school.edu", 21, 3.5);
        student3 = new Student("STU003", "Charlie Brown", "charlie@school.edu", 22, 3.9);
    }

    private void addAll() {
        registry.addStudent(student1);
        registry.addStudent(student2);
        registry.addStudent(student3);
    }

    private static List<String> ids(List<Student> students) {
        return students.stream().map(Student::getStudentId).collect(Collectors.toList());
    }

    private Student addWithGpa(String id, String name, double gpa) {
        Student s = new Student(id, name, id.toLowerCase() + "@school.edu", 20, gpa);
        registry.addStudent(s);
        return s;
    }

    @Test
    @DisplayName("Should add students to registry")
    public void testAddStudent() {
        registry.addStudent(student1);
        assertEquals(1, registry.getStudentCount());

        registry.addStudent(student2);
        assertEquals(2, registry.getStudentCount());
    }

    @Test
    @DisplayName("Should throw exception when adding null student")
    public void testAddNullStudent() {
        assertThrows(IllegalArgumentException.class, () -> registry.addStudent(null));
    }

    @Test
    @DisplayName("Should throw exception when adding student with invalid email")
    public void testAddStudentWithInvalidEmail() {
        Student invalidStudent = new Student("STU004", "Invalid", "invalid-email", 20);
        assertThrows(IllegalArgumentException.class, () -> registry.addStudent(invalidStudent));

        Student gmailStudent = new Student("STU005", "Gmail", "student@gmail.com", 20);
        assertThrows(IllegalArgumentException.class, () -> registry.addStudent(gmailStudent));
    }

    @Test
    @DisplayName("Should find student by ID")
    public void testFindStudentById() {
        registry.addStudent(student1);
        registry.addStudent(student2);

        Student found = registry.findStudentById("STU001");
        assertNotNull(found);
        assertEquals("Alice Johnson", found.getName());

        Student notFound = registry.findStudentById("STU999");
        assertNull(notFound);
    }

    @Test
    @DisplayName("Should find students by name")
    public void testFindStudentsByName() {
        addAll();

        List<Student> results = registry.findStudentsByName("Charlie");
        assertEquals(1, results.size());
        assertEquals("Charlie Brown", results.get(0).getName());

        List<Student> allResults = registry.findStudentsByName("a");
        assertEquals(2, allResults.size()); // Alice and Charlie
    }

    @Test
    @DisplayName("Should remove student from registry")
    public void testRemoveStudent() {
        registry.addStudent(student1);
        registry.addStudent(student2);
        assertEquals(2, registry.getStudentCount());

        boolean removed = registry.removeStudent("STU001");
        assertTrue(removed);
        assertEquals(1, registry.getStudentCount());

        boolean notRemoved = registry.removeStudent("STU999");
        assertFalse(notRemoved);
    }

    @Test
    @DisplayName("Should sort students by name")
    public void testSortByName() {
        addAll();

        List<Student> sorted = registry.getAllStudentsSortedByName();
        assertEquals(3, sorted.size());
        assertEquals("Alice Johnson", sorted.get(0).getName());
        assertEquals("Bob Smith", sorted.get(1).getName());
        assertEquals("Charlie Brown", sorted.get(2).getName());
    }

    @Test
    @DisplayName("Should sort students by GPA descending")
    public void testSortByGpa() {
        addAll();

        List<Student> sorted = registry.getAllStudentsSortedByGpa();
        assertEquals(3, sorted.size());
        assertEquals(3.9, sorted.get(0).getGpa());
        assertEquals(3.8, sorted.get(1).getGpa());
        assertEquals(3.5, sorted.get(2).getGpa());
    }

    @Test
    @DisplayName("Should filter students by GPA threshold")
    public void testGetStudentsWithHighGpa() {
        addAll();

        List<Student> highGpa = registry.getStudentsWithHighGpa(3.7);
        assertEquals(2, highGpa.size());

        List<Student> veryHighGpa = registry.getStudentsWithHighGpa(3.9);
        assertEquals(1, veryHighGpa.size());
    }

    @Test
    @DisplayName("Should calculate average GPA")
    public void testGetAverageGpa() {
        addAll();

        double average = registry.getAverageGpa();
        assertEquals((3.8 + 3.5 + 3.9) / 3, average, 0.01);
    }

    @Test
    @DisplayName("Should return 0 average GPA for empty registry")
    public void testGetAverageGpaEmpty() {
        assertEquals(0.0, registry.getAverageGpa());
    }

    @Test
    @DisplayName("Should clear all students")
    public void testClear() {
        registry.addStudent(student1);
        registry.addStudent(student2);
        assertEquals(2, registry.getStudentCount());

        registry.clear();
        assertEquals(0, registry.getStudentCount());
    }

    // ---------- Exercise 3: find by email ----------

    @Test
    @DisplayName("Should find student by exact email")
    public void testFindByExactEmail() {
        addAll();
        assertEquals(student2, registry.findStudentByEmail("bob@school.edu"));
    }

    @Test
    @DisplayName("Should find student by email ignoring case")
    public void testFindByEmailIgnoringCase() {
        addAll();
        assertEquals(student1, registry.findStudentByEmail("ALICE@school.edu"));
        assertEquals(student3, registry.findStudentByEmail("  Charlie@School.EDU "));
    }

    @Test
    @DisplayName("Should return null for unknown email")
    public void testFindByUnknownEmail() {
        addAll();
        assertNull(registry.findStudentByEmail("nobody@school.edu"));
    }

    @Test
    @DisplayName("Should return null for null or empty email")
    public void testFindByNullOrEmptyEmail() {
        addAll();
        assertNull(registry.findStudentByEmail(null));
        assertNull(registry.findStudentByEmail(""));
        assertNull(registry.findStudentByEmail("   "));
    }

    // ---------- Exercise 6: search filters ----------

    @Test
    @DisplayName("GPA range includes both boundaries")
    public void testGpaRangeInclusive() {
        addAll();
        assertEquals(List.of("STU001", "STU002"), ids(registry.findStudentsByGpaRange(3.5, 3.8)));
    }

    @Test
    @DisplayName("GPA range with no matches returns empty list")
    public void testGpaRangeNoMatch() {
        addAll();
        assertTrue(registry.findStudentsByGpaRange(1.0, 2.0).isEmpty());
    }

    @Test
    @DisplayName("GPA range covering everything returns all students")
    public void testGpaRangeAll() {
        addAll();
        assertEquals(3, registry.findStudentsByGpaRange(0.0, 4.0).size());
    }

    @Test
    @DisplayName("GPA range rejects min greater than max")
    public void testGpaRangeInvalid() {
        assertThrows(IllegalArgumentException.class, () -> registry.findStudentsByGpaRange(3.0, 2.0));
    }

    @Test
    @DisplayName("GPA range on empty registry returns empty list")
    public void testGpaRangeEmptyRegistry() {
        assertTrue(registry.findStudentsByGpaRange(0.0, 4.0).isEmpty());
    }

    @Test
    @DisplayName("Email domain matches exactly, with or without '@'")
    public void testEmailDomainExact() {
        addAll();
        assertEquals(3, registry.findStudentsByEmailDomain("school.edu").size());
        assertEquals(3, registry.findStudentsByEmailDomain("@school.edu").size());
        assertTrue(registry.findStudentsByEmailDomain("gmail.com").isEmpty());
        assertTrue(registry.findStudentsByEmailDomain("edu").isEmpty(), "partial domain must not match");
    }

    @Test
    @DisplayName("Email domain match is case-insensitive")
    public void testEmailDomainCaseInsensitive() {
        addAll();
        assertEquals(3, registry.findStudentsByEmailDomain("SCHOOL.EDU").size());
    }

    @Test
    @DisplayName("Email domain rejects null or blank domain")
    public void testEmailDomainInvalid() {
        assertThrows(IllegalArgumentException.class, () -> registry.findStudentsByEmailDomain(null));
        assertThrows(IllegalArgumentException.class, () -> registry.findStudentsByEmailDomain(" "));
    }

    @Test
    @DisplayName("Email domain on empty registry returns empty list")
    public void testEmailDomainEmptyRegistry() {
        assertTrue(registry.findStudentsByEmailDomain("school.edu").isEmpty());
    }

    // ---------- Exercise 8: custom comparator sorting ----------

    @Test
    @DisplayName("Should sort with a custom comparator")
    public void testGetAllStudentsSorted() {
        addAll();
        assertEquals(List.of("STU003", "STU001", "STU002"),
                ids(registry.getAllStudentsSorted(new StudentGpaNameComparator())));
        assertEquals(List.of("STU001", "STU002", "STU003"),
                ids(registry.getAllStudentsSorted(new StudentNameComparator())));
    }

    @Test
    @DisplayName("Custom sort rejects null comparator and handles empty registry")
    public void testGetAllStudentsSortedEdgeCases() {
        assertThrows(IllegalArgumentException.class, () -> registry.getAllStudentsSorted(null));
        assertTrue(registry.getAllStudentsSorted(new StudentNameComparator()).isEmpty());
    }

    // ---------- Exercise 9: statistics ----------

    @Test
    @DisplayName("GPA distribution counts every band, including boundaries")
    public void testGpaDistribution() {
        addWithGpa("S1", "A1", 4.0);
        addWithGpa("S2", "A2", 3.7);
        addWithGpa("S3", "B1", 3.69);
        addWithGpa("S4", "B2", 2.7);
        addWithGpa("S5", "C1", 1.7);
        addWithGpa("S6", "D1", 1.0);
        addWithGpa("S7", "F1", 0.99);
        addWithGpa("S8", "F2", 0.0);

        assertEquals(Map.of("A", 2, "B", 2, "C", 1, "D", 1, "F", 2), registry.getGpaDistribution());
        assertEquals(List.of("A", "B", "C", "D", "F"), List.copyOf(registry.getGpaDistribution().keySet()));
    }

    @Test
    @DisplayName("GPA distribution of empty registry is all zeros")
    public void testGpaDistributionEmpty() {
        assertEquals(Map.of("A", 0, "B", 0, "C", 0, "D", 0, "F", 0), registry.getGpaDistribution());
    }

    @Test
    @DisplayName("Top N returns best students first")
    public void testTopStudents() {
        addAll();
        assertEquals(List.of("STU003", "STU001"), ids(registry.getTopStudents(2)));
    }

    @Test
    @DisplayName("Top N breaks GPA ties by name")
    public void testTopStudentsTies() {
        addWithGpa("S1", "Zed", 3.5);
        addWithGpa("S2", "Amy", 3.5);
        addWithGpa("S3", "Low", 2.0);
        assertEquals(List.of("S2", "S1"), ids(registry.getTopStudents(2)));
    }

    @Test
    @DisplayName("Top N handles N larger than registry, zero and negative N")
    public void testTopStudentsEdgeCases() {
        addAll();
        assertEquals(3, registry.getTopStudents(10).size());
        assertTrue(registry.getTopStudents(0).isEmpty());
        assertThrows(IllegalArgumentException.class, () -> registry.getTopStudents(-1));
        registry.clear();
        assertTrue(registry.getTopStudents(3).isEmpty());
    }

    @Test
    @DisplayName("Percentile: 0th returns all, 50th upper half, 100th none")
    public void testPercentiles() {
        addWithGpa("S1", "One", 1.0);
        addWithGpa("S2", "Two", 2.0);
        addWithGpa("S3", "Three", 3.0);
        addWithGpa("S4", "Four", 4.0);

        assertEquals(List.of("S4", "S3", "S2", "S1"), ids(registry.getStudentsByGpaPercentile(0)));
        assertEquals(List.of("S4", "S3"), ids(registry.getStudentsByGpaPercentile(50)));
        assertEquals(List.of("S4"), ids(registry.getStudentsByGpaPercentile(75)));
        assertTrue(registry.getStudentsByGpaPercentile(100).isEmpty());
    }

    @Test
    @DisplayName("Percentile: tied GPAs share the same rank")
    public void testPercentileTies() {
        addWithGpa("S1", "Low", 2.0);
        addWithGpa("S2", "TieA", 3.0);
        addWithGpa("S3", "TieB", 3.0);
        addWithGpa("S4", "Top", 4.0);
        assertEquals(List.of("S4", "S2", "S3"), ids(registry.getStudentsByGpaPercentile(25)));
    }

    @Test
    @DisplayName("Percentile: empty registry, single student and invalid input")
    public void testPercentileEdgeCases() {
        assertTrue(registry.getStudentsByGpaPercentile(50).isEmpty());

        addWithGpa("S1", "Solo", 3.0);
        assertEquals(List.of("S1"), ids(registry.getStudentsByGpaPercentile(0)));
        assertTrue(registry.getStudentsByGpaPercentile(50).isEmpty());

        assertThrows(IllegalArgumentException.class, () -> registry.getStudentsByGpaPercentile(-1));
        assertThrows(IllegalArgumentException.class, () -> registry.getStudentsByGpaPercentile(100.1));
    }
}
