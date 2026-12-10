package com.bootcamp.onlineschool.comparator;

import com.bootcamp.onlineschool.model.Student;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Student Comparator Tests")
public class StudentComparatorsTest {

    private static Student student(String id, String name, String email, double gpa) {
        return new Student(id, name, email, 20, gpa);
    }

    private static List<String> names(List<Student> students) {
        return students.stream().map(s -> s == null ? null : s.getName()).collect(Collectors.toList());
    }

    private static List<Student> sorted(List<Student> input, java.util.Comparator<Student> c) {
        List<Student> copy = new ArrayList<>(input);
        copy.sort(c);
        return copy;
    }

    // ---------- StudentNameComparator ----------

    @Test
    @DisplayName("Name comparator ignores case")
    public void testNameCaseInsensitive() {
        List<Student> list = List.of(
                student("1", "charlie", "c@school.edu", 3.0),
                student("2", "Alice", "a@school.edu", 3.0),
                student("3", "bob", "b@school.edu", 3.0));
        assertEquals(List.of("Alice", "bob", "charlie"), names(sorted(list, new StudentNameComparator())));
    }

    @Test
    @DisplayName("Name comparator puts null names and null students last")
    public void testNameNulls() {
        List<Student> list = Arrays.asList(
                null,
                student("1", null, "x@school.edu", 3.0),
                student("2", "Zed", "z@school.edu", 3.0));
        List<String> result = names(sorted(list, new StudentNameComparator()));
        assertEquals("Zed", result.get(0));
        assertNull(result.get(1));
        assertNull(result.get(2));
    }

    @Test
    @DisplayName("Comparators handle empty and single-element lists")
    public void testEmptyAndSingle() {
        assertTrue(sorted(List.of(), new StudentNameComparator()).isEmpty());
        Student only = student("1", "Only", "o@school.edu", 2.0);
        assertEquals(List.of(only), sorted(List.of(only), new StudentGpaNameComparator()));
        assertEquals(List.of(only), sorted(List.of(only), new StudentEmailDomainComparator()));
    }

    // ---------- StudentGpaNameComparator ----------

    @Test
    @DisplayName("GPA comparator sorts by GPA descending")
    public void testGpaDescending() {
        List<Student> list = List.of(
                student("1", "Low", "l@school.edu", 2.0),
                student("2", "High", "h@school.edu", 4.0),
                student("3", "Mid", "m@school.edu", 3.0));
        assertEquals(List.of("High", "Mid", "Low"), names(sorted(list, new StudentGpaNameComparator())));
    }

    @Test
    @DisplayName("GPA comparator breaks ties by name ascending")
    public void testGpaTieBreak() {
        List<Student> list = List.of(
                student("1", "Zoe", "z@school.edu", 3.5),
                student("2", "adam", "a@school.edu", 3.5),
                student("3", "Mia", "m@school.edu", 3.9));
        assertEquals(List.of("Mia", "adam", "Zoe"), names(sorted(list, new StudentGpaNameComparator())));
    }

    @Test
    @DisplayName("GPA comparator puts null students last")
    public void testGpaNulls() {
        List<Student> list = Arrays.asList(null, student("1", "A", "a@school.edu", 1.0));
        List<Student> result = sorted(list, new StudentGpaNameComparator());
        assertEquals("A", result.get(0).getName());
        assertNull(result.get(1));
    }

    // ---------- StudentEmailDomainComparator ----------

    @Test
    @DisplayName("Domain comparator sorts by domain, then name")
    public void testDomainThenName() {
        List<Student> list = List.of(
                student("1", "Bob", "bob@school.edu", 3.0),
                student("2", "Amy", "amy@college.edu", 3.0),
                student("3", "Al", "al@school.edu", 3.0),
                student("4", "Cat", "cat@ACADEMY.org", 3.0));
        assertEquals(List.of("Cat", "Amy", "Al", "Bob"),
                names(sorted(list, new StudentEmailDomainComparator())));
    }

    @Test
    @DisplayName("Domain comparator puts missing domains and null students last")
    public void testDomainNulls() {
        List<Student> list = Arrays.asList(
                null,
                student("1", "NoEmail", null, 3.0),
                student("2", "NoAt", "invalid", 3.0),
                student("3", "Ok", "ok@school.edu", 3.0));
        List<String> result = names(sorted(list, new StudentEmailDomainComparator()));
        assertEquals(Arrays.asList("Ok", "NoAt", "NoEmail", null), result);
    }

    @Test
    @DisplayName("Domain is extracted in lower case")
    public void testExtractDomain() {
        assertEquals("school.edu", StudentEmailDomainComparator.extractDomain(
                student("1", "A", "a@School.EDU", 3.0)));
        assertNull(StudentEmailDomainComparator.extractDomain(student("1", "A", "a@", 3.0)));
    }
}
