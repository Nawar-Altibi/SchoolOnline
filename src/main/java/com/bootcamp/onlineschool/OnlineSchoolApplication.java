package com.bootcamp.onlineschool;

import com.bootcamp.onlineschool.comparator.StudentEmailDomainComparator;
import com.bootcamp.onlineschool.model.Course;
import com.bootcamp.onlineschool.model.Student;
import com.bootcamp.onlineschool.model.Teacher;
import com.bootcamp.onlineschool.model.User;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Lab 1: Java Fundamentals
 *
 * This is a simple Java application demonstrating core Java concepts:
 * - Classes and Objects
 * - Encapsulation
 * - Inheritance and polymorphism
 * - Collections
 * - String manipulation
 * - Basic algorithms
 */
public class OnlineSchoolApplication {

    public static void main(String[] args) {
        System.out.println("=== Online School - Lab 1: Java Fundamentals ===\n");

        // Example: Create and display students
        StudentRegistry registry = new StudentRegistry();

        // Add some students
        Student student1 = new Student("STU001", "Alice Johnson", "alice@school.edu", 20);
        Student student2 = new Student("STU002", "Bob Smith", "bob@school.edu", 22);
        Student student3 = new Student("STU003", "Charlie Brown", "charlie@school.edu", 19);

        registry.addStudent(student1);
        registry.addStudent(student2);
        registry.addStudent(student3);

        // Display all students
        System.out.println("All Students:");
        registry.displayAllStudents();

        // Search for a student
        System.out.println("\nSearching for student with ID 'STU002':");
        Student found = registry.findStudentById("STU002");
        if (found != null) {
            System.out.println("Found: " + found);
        }

        System.out.println("\nSearching for student with email 'CHARLIE@school.edu':");
        System.out.println("Found: " + registry.findStudentByEmail("CHARLIE@school.edu"));

        // Courses and GPA calculation
        Course java = new Course("CS101", "Java Fundamentals", 4);
        Course db = new Course("CS102", "Databases", 3);
        Course web = new Course("CS103", "Web Development", 2);

        student1.enrollInCourse(java);
        student1.enrollInCourse(db);
        System.out.println("\n" + student1.getName() + " enrolled in " + student1.getEnrolledCourses()
                + " (" + student1.getTotalCredits() + " credits)");

        student1.calculateGpa(grades(java, "A", db, "A"));
        student2.calculateGpa(grades(java, "B", web, "C"));
        student3.calculateGpa(grades(java, "A", db, "B", web, "A"));

        System.out.println("\nTop 2 students:");
        registry.getTopStudents(2).forEach(System.out::println);

        System.out.println("\nGPA distribution: " + registry.getGpaDistribution());
        System.out.printf("Average GPA: %.2f%n", registry.getAverageGpa());

        System.out.println("\nSorted by email domain, then name:");
        registry.getAllStudentsSorted(new StudentEmailDomainComparator()).forEach(System.out::println);

        // Polymorphism
        Teacher teacher = new Teacher("TCH001", "Dr. Smith", "smith@school.edu", "Computer Science");
        teacher.assignCourse(java);
        System.out.println("\nSchool members:");
        List<User> users = List.of(student1, teacher);
        users.forEach(u -> System.out.println(u.getRole() + ": " + u.getName()));

        // Count students
        System.out.println("\nTotal students: " + registry.getStudentCount());
    }

    private static Map<Course, String> grades(Object... courseGradePairs) {
        Map<Course, String> grades = new LinkedHashMap<>();
        for (int i = 0; i < courseGradePairs.length; i += 2) {
            grades.put((Course) courseGradePairs[i], (String) courseGradePairs[i + 1]);
        }
        return grades;
    }
}
