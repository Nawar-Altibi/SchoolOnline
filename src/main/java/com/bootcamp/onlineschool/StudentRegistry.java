package com.bootcamp.onlineschool;

import com.bootcamp.onlineschool.comparator.StudentGpaNameComparator;
import com.bootcamp.onlineschool.model.Student;
import java.util.*;
import java.util.stream.Collectors;

/**
 * StudentRegistry class demonstrating:
 * - Collections (ArrayList, HashMap)
 * - Iteration (for-each, Iterator)
 * - Streams API
 * - Lambda expressions
 * - Sorting
 */
public class StudentRegistry {
    private List<Student> students;
    private Map<String, Student> studentMap;

    public StudentRegistry() {
        this.students = new ArrayList<>();
        this.studentMap = new HashMap<>();
    }

    /**
     * Add a student to the registry
     */
    public void addStudent(Student student) {
        if (student == null) {
            throw new IllegalArgumentException("Student cannot be null");
        }
        if (!student.isValidEmail()) {
            throw new IllegalArgumentException("Invalid email format");
        }
        students.add(student);
        studentMap.put(student.getStudentId(), student);
    }

    /**
     * Remove a student by ID
     */
    public boolean removeStudent(String studentId) {
        Student student = studentMap.remove(studentId);
        if (student != null) {
            students.remove(student);
            return true;
        }
        return false;
    }

    /**
     * Find a student by ID
     */
    public Student findStudentById(String studentId) {
        return studentMap.get(studentId);
    }

    /**
     * Find a student by email, ignoring case and surrounding whitespace (Exercise 3).
     *
     * @param email the email to search for
     * @return the matching student, or null if not found or the email is null/blank
     */
    public Student findStudentByEmail(String email) {
        if (email == null || email.isBlank()) {
            return null;
        }
        String target = email.trim();
        for (Student student : students) {
            if (student.getEmail() != null && student.getEmail().trim().equalsIgnoreCase(target)) {
                return student;
            }
        }
        return null;
    }

    /**
     * Find students by name (partial match)
     */
    public List<Student> findStudentsByName(String name) {
        return students.stream()
                .filter(s -> s.getName().toLowerCase().contains(name.toLowerCase()))
                .collect(Collectors.toList());
    }

    /**
     * Find students whose GPA is within [min, max], both inclusive (Exercise 6).
     *
     * @param min lower bound (inclusive)
     * @param max upper bound (inclusive)
     * @return matching students in registry order
     * @throws IllegalArgumentException if min is greater than max
     */
    public List<Student> findStudentsByGpaRange(double min, double max) {
        if (min > max) {
            throw new IllegalArgumentException("min must not be greater than max");
        }
        return students.stream()
                .filter(s -> s.getGpa() >= min && s.getGpa() <= max)
                .collect(Collectors.toList());
    }

    /**
     * Find students whose email domain matches, ignoring case (Exercise 6).
     * The domain may be given with or without a leading "@" (e.g. "school.edu" or "@school.edu").
     *
     * @param domain the email domain
     * @return matching students in registry order
     * @throws IllegalArgumentException if the domain is null or blank
     */
    public List<Student> findStudentsByEmailDomain(String domain) {
        if (domain == null || domain.isBlank()) {
            throw new IllegalArgumentException("Domain cannot be null or blank");
        }
        String suffix = "@" + domain.trim().toLowerCase().replaceFirst("^@", "");
        return students.stream()
                .filter(s -> s.getEmail() != null && s.getEmail().trim().toLowerCase().endsWith(suffix))
                .collect(Collectors.toList());
    }

    /**
     * Get all students sorted by name
     */
    public List<Student> getAllStudentsSortedByName() {
        return students.stream()
                .sorted(Comparator.comparing(Student::getName))
                .collect(Collectors.toList());
    }

    /**
     * Get all students sorted by GPA (descending)
     */
    public List<Student> getAllStudentsSortedByGpa() {
        return students.stream()
                .sorted(Comparator.comparingDouble(Student::getGpa).reversed())
                .collect(Collectors.toList());
    }

    /**
     * Get all students sorted with a custom comparator (Exercise 8).
     *
     * @param comparator the ordering to apply
     * @return a new sorted list; the registry itself is not modified
     * @throws IllegalArgumentException if the comparator is null
     */
    public List<Student> getAllStudentsSorted(Comparator<Student> comparator) {
        if (comparator == null) {
            throw new IllegalArgumentException("Comparator cannot be null");
        }
        return students.stream()
                .sorted(comparator)
                .collect(Collectors.toList());
    }

    /**
     * Get students with GPA above threshold
     */
    public List<Student> getStudentsWithHighGpa(double threshold) {
        return students.stream()
                .filter(s -> s.getGpa() >= threshold)
                .collect(Collectors.toList());
    }

    /**
     * Count students per letter-grade band (Exercise 9):
     * A (3.7-4.0), B (2.7-3.69), C (1.7-2.69), D (1.0-1.69), F (0.0-0.99).
     *
     * @return ordered map A, B, C, D, F with a count for every band (0 if empty)
     */
    public Map<String, Integer> getGpaDistribution() {
        Map<String, Integer> distribution = new LinkedHashMap<>();
        for (String band : List.of("A", "B", "C", "D", "F")) {
            distribution.put(band, 0);
        }
        students.stream()
                .map(s -> toGradeBand(s.getGpa()))
                .forEach(band -> distribution.merge(band, 1, Integer::sum));
        return distribution;
    }

    private static String toGradeBand(double gpa) {
        if (gpa >= 3.7) return "A";
        if (gpa >= 2.7) return "B";
        if (gpa >= 1.7) return "C";
        if (gpa >= 1.0) return "D";
        return "F";
    }

    /**
     * Get the top N students by GPA (Exercise 9). Ties on GPA are broken by name.
     *
     * @param n how many students to return; if larger than the registry, all are returned
     * @return up to n students, best first
     * @throws IllegalArgumentException if n is negative
     */
    public List<Student> getTopStudents(int n) {
        if (n < 0) {
            throw new IllegalArgumentException("n must not be negative");
        }
        return students.stream()
                .sorted(new StudentGpaNameComparator())
                .limit(n)
                .collect(Collectors.toList());
    }

    /**
     * Get students at or above the given GPA percentile (Exercise 9).
     * A student's percentile rank is the percentage of students with a strictly lower GPA,
     * so the 0th percentile returns everyone and the 100th percentile returns nobody.
     *
     * @param percentile value between 0 and 100 inclusive
     * @return matching students, best first
     * @throws IllegalArgumentException if percentile is outside 0-100
     */
    public List<Student> getStudentsByGpaPercentile(double percentile) {
        if (percentile < 0 || percentile > 100) {
            throw new IllegalArgumentException("Percentile must be between 0 and 100");
        }
        int total = students.size();
        return students.stream()
                .filter(s -> {
                    long lower = students.stream().filter(o -> o.getGpa() < s.getGpa()).count();
                    return lower * 100.0 / total >= percentile;
                })
                .sorted(new StudentGpaNameComparator())
                .collect(Collectors.toList());
    }

    /**
     * Display all students
     */
    public void displayAllStudents() {
        if (students.isEmpty()) {
            System.out.println("No students in registry");
            return;
        }
        students.forEach(System.out::println);
    }

    /**
     * Get total number of students
     */
    public int getStudentCount() {
        return students.size();
    }

    /**
     * Get average GPA
     */
    public double getAverageGpa() {
        if (students.isEmpty()) {
            return 0.0;
        }
        return students.stream()
                .mapToDouble(Student::getGpa)
                .average()
                .orElse(0.0);
    }

    /**
     * Clear all students
     */
    public void clear() {
        students.clear();
        studentMap.clear();
    }
}
