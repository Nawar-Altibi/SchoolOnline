package com.bootcamp.onlineschool.model;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Course Class Tests")
public class CourseTest {

    @Test
    @DisplayName("Should create course with valid data")
    public void testCourseCreation() {
        Course course = new Course("CS101", "Java", 4);
        assertEquals("CS101", course.getCourseId());
        assertEquals("Java", course.getName());
        assertEquals(4, course.getCredits());
    }

    @Test
    @DisplayName("Should update fields through setters")
    public void testSetters() {
        Course course = new Course("CS101", "Java", 4);
        course.setCourseId("CS201");
        course.setName("Advanced Java");
        course.setCredits(3);
        assertEquals("CS201", course.getCourseId());
        assertEquals("Advanced Java", course.getName());
        assertEquals(3, course.getCredits());
    }

    @Test
    @DisplayName("Should reject non-positive credits")
    public void testInvalidCredits() {
        assertThrows(IllegalArgumentException.class, () -> new Course("CS101", "Java", 0));
        assertThrows(IllegalArgumentException.class, () -> new Course("CS101", "Java", -2));
        Course course = new Course("CS101", "Java", 4);
        assertThrows(IllegalArgumentException.class, () -> course.setCredits(0));
        assertEquals(4, course.getCredits());
    }

    @Test
    @DisplayName("Should reject null or blank course ID")
    public void testInvalidCourseId() {
        assertThrows(IllegalArgumentException.class, () -> new Course(null, "Java", 4));
        assertThrows(IllegalArgumentException.class, () -> new Course("  ", "Java", 4));
    }

    @Test
    @DisplayName("Should compare courses by ID")
    public void testEqualsAndHashCode() {
        Course a = new Course("CS101", "Java", 4);
        Course b = new Course("CS101", "Different name", 2);
        Course c = new Course("CS102", "Java", 4);
        assertEquals(a, b);
        assertEquals(a.hashCode(), b.hashCode());
        assertNotEquals(a, c);
        assertNotEquals(a, null);
    }

    @Test
    @DisplayName("Should generate correct toString representation")
    public void testToString() {
        assertEquals("Course{id='CS101', name='Java', credits=4}",
                new Course("CS101", "Java", 4).toString());
    }
}
