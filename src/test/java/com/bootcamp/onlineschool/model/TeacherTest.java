package com.bootcamp.onlineschool.model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Teacher Class Tests")
public class TeacherTest {

    private Teacher teacher;
    private Course java;

    @BeforeEach
    public void setUp() {
        teacher = new Teacher("TCH001", "Dr. Smith", "smith@school.edu", "Computer Science");
        java = new Course("CS101", "Java", 4);
    }

    @Test
    @DisplayName("Should create teacher with inherited and own fields")
    public void testTeacherCreation() {
        assertEquals("TCH001", teacher.getId());
        assertEquals("Dr. Smith", teacher.getName());
        assertEquals("smith@school.edu", teacher.getEmail());
        assertEquals("Computer Science", teacher.getDepartment());
        assertEquals("Teacher", teacher.getRole());
        assertTrue(teacher.isValidEmail());
    }

    @Test
    @DisplayName("Should assign courses without duplicates")
    public void testAssignCourse() {
        assertTrue(teacher.assignCourse(java));
        assertFalse(teacher.assignCourse(new Course("CS101", "Java again", 4)));
        assertEquals(1, teacher.getCoursesTaught().size());
        assertThrows(IllegalArgumentException.class, () -> teacher.assignCourse(null));
    }

    @Test
    @DisplayName("Should remove courses by ID")
    public void testRemoveCourse() {
        teacher.assignCourse(java);
        assertFalse(teacher.removeCourse("CS999"));
        assertTrue(teacher.removeCourse("CS101"));
        assertTrue(teacher.getCoursesTaught().isEmpty());
    }

    @Test
    @DisplayName("Courses taught list should be read-only")
    public void testCoursesTaughtReadOnly() {
        assertThrows(UnsupportedOperationException.class,
                () -> teacher.getCoursesTaught().add(java));
    }

    @Test
    @DisplayName("Should update department")
    public void testSetDepartment() {
        teacher.setDepartment("Mathematics");
        assertEquals("Mathematics", teacher.getDepartment());
        assertTrue(teacher.toString().contains("Mathematics"));
    }
}
