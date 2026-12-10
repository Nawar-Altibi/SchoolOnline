package com.bootcamp.onlineschool.model;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("User Inheritance and Polymorphism Tests")
public class UserTest {

    private final Student student = new Student("U001", "Alice", "alice@school.edu", 20);
    private final Teacher teacher = new Teacher("U002", "Bob", "bob@school.edu", "Math");

    @Test
    @DisplayName("Students and teachers are both Users")
    public void testInheritance() {
        assertInstanceOf(User.class, student);
        assertInstanceOf(User.class, teacher);
    }

    @Test
    @DisplayName("getRole() is resolved polymorphically")
    public void testPolymorphicRole() {
        List<User> users = List.of(student, teacher);
        List<String> roles = users.stream().map(User::getRole).collect(Collectors.toList());
        assertEquals(List.of("Student", "Teacher"), roles);
    }

    @Test
    @DisplayName("Shared setters live in User and work for every subclass")
    public void testSharedSetters() {
        for (User user : List.of(student, teacher)) {
            user.setName("Renamed");
            user.setEmail("renamed@school.edu");
            assertEquals("Renamed", user.getName());
            assertEquals("renamed@school.edu", user.getEmail());
        }
    }

    @Test
    @DisplayName("Student ID accessors map onto the inherited id")
    public void testStudentIdAlias() {
        student.setStudentId("U100");
        assertEquals("U100", student.getId());
        assertEquals("U100", student.getStudentId());
    }

    @Test
    @DisplayName("toString() is overridden by each subclass")
    public void testToStringOverride() {
        assertTrue(student.toString().startsWith("Student{"));
        assertTrue(teacher.toString().startsWith("Teacher{"));
    }

    @Test
    @DisplayName("A Student and a Teacher with the same ID are not equal")
    public void testEqualsAcrossTypes() {
        Teacher sameId = new Teacher("U001", "Alice", "alice@school.edu", "Math");
        assertNotEquals(student, sameId);
        assertEquals(teacher, new Teacher("U002", "Other", "other@school.edu", "Art"));
    }
}
