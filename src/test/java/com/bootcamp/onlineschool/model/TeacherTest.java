package com.bootcamp.onlineschool.model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Teacher Tests")
class TeacherTest {

    private Teacher teacher;
    private Course course1;
    private Course course2;

    @BeforeEach
    void setUp() {
        teacher = new Teacher("T001", "Dr. Smith", "smith@school.com", "Computer Science", 8);
        course1 = new Course("CS101", "Intro to Programming", 3, "Dr. Smith", 30);
        course2 = new Course("CS102", "Data Structures", 4, "Dr. Smith", 25);
    }

    @Nested
    @DisplayName("Constructor Tests")
    class ConstructorTests {

        @Test
        @DisplayName("Valid teacher is created with all fields set")
        void validTeacher() {
            assertAll(
                    () -> assertEquals("T001", teacher.getId()),
                    () -> assertEquals("Dr. Smith", teacher.getName()),
                    () -> assertEquals("smith@school.com", teacher.getEmail()),
                    () -> assertEquals("Computer Science", teacher.getDepartment()),
                    () -> assertEquals(8, teacher.getYearsOfExperience()));
        }

        @Test
        @DisplayName("New teacher has no courses")
        void startsWithNoCourses() {
            assertAll(
                    () -> assertNotNull(teacher.getCourses()),
                    () -> assertTrue(teacher.getCourses().isEmpty()),
                    () -> assertEquals(0, teacher.getCourseCount()));
        }

        @Test
        @DisplayName("Email without @ is rejected")
        void emailWithoutAtRejected() {
            assertThrows(IllegalArgumentException.class,
                    () -> new Teacher("T2", "Bob", "bob.school.com", "Math", 3));
        }

        @Test
        @DisplayName("Negative experience is rejected")
        void negativeExperienceRejected() {
            assertThrows(IllegalArgumentException.class,
                    () -> new Teacher("T2", "Bob", "bob@school.com", "Math", -1));
        }

        @Test
        @DisplayName("Zero years of experience is accepted")
        void zeroExperienceAccepted() {
            Teacher newTeacher = assertDoesNotThrow(
                    () -> new Teacher("T2", "Bob", "bob@school.com", "Math", 0));
            assertEquals(0, newTeacher.getYearsOfExperience());
        }
    }

    @Nested
    @DisplayName("Course Management Tests")
    class CourseManagementTests {

        @Test
        @DisplayName("Adding a course increases the course count")
        void addCourse() {
            assertTrue(teacher.addCourse(course1));
            assertEquals(1, teacher.getCourseCount());
        }

        @Test
        @DisplayName("Adding multiple courses keeps all of them")
        void addMultipleCourses() {
            teacher.addCourse(course1);
            teacher.addCourse(course2);
            assertAll(
                    () -> assertEquals(2, teacher.getCourseCount()),
                    () -> assertTrue(teacher.getCourses().contains(course1)),
                    () -> assertTrue(teacher.getCourses().contains(course2)));
        }

        @Test
        @DisplayName("Adding a duplicate course is ignored")
        void addDuplicateCourse() {
            teacher.addCourse(course1);
            assertFalse(teacher.addCourse(course1));
            assertEquals(1, teacher.getCourseCount());
        }

        @Test
        @DisplayName("Adding a null course throws")
        void addNullCourse() {
            assertThrows(IllegalArgumentException.class, () -> teacher.addCourse(null));
        }

        @Test
        @DisplayName("Removing an assigned course decreases the count")
        void removeCourse() {
            teacher.addCourse(course1);
            teacher.addCourse(course2);
            assertTrue(teacher.removeCourse(course1));
            assertAll(
                    () -> assertEquals(1, teacher.getCourseCount()),
                    () -> assertFalse(teacher.getCourses().contains(course1)));
        }

        @Test
        @DisplayName("Removing an unassigned course returns false")
        void removeUnassignedCourse() {
            assertFalse(teacher.removeCourse(course1));
            assertEquals(0, teacher.getCourseCount());
        }
    }

    @Nested
    @DisplayName("Experience Tests")
    class ExperienceTests {

        @Test
        @DisplayName("Exactly 5 years is experienced (boundary)")
        void fiveYearsIsExperienced() {
            teacher.setYearsOfExperience(5);
            assertTrue(teacher.isExperienced());
        }

        @Test
        @DisplayName("4 years is not experienced (boundary)")
        void fourYearsNotExperienced() {
            teacher.setYearsOfExperience(4);
            assertFalse(teacher.isExperienced());
        }

        @Test
        @DisplayName("Veteran teacher is experienced")
        void veteranIsExperienced() {
            assertTrue(teacher.isExperienced());
        }

        @Test
        @DisplayName("Beginner with 0 years is not experienced")
        void beginnerNotExperienced() {
            teacher.setYearsOfExperience(0);
            assertFalse(teacher.isExperienced());
        }
    }

    @Nested
    @DisplayName("Validation Tests")
    class ValidationTests {

        @Test
        @DisplayName("Null email is rejected in constructor")
        void nullEmailRejected() {
            assertThrows(IllegalArgumentException.class,
                    () -> new Teacher("T2", "Bob", null, "Math", 1));
        }

        @Test
        @DisplayName("Empty email is rejected in constructor")
        void emptyEmailRejected() {
            assertThrows(IllegalArgumentException.class,
                    () -> new Teacher("T2", "Bob", "", "Math", 1));
        }

        @Test
        @DisplayName("setEmail accepts a valid email")
        void setValidEmail() {
            teacher.setEmail("new@school.com");
            assertEquals("new@school.com", teacher.getEmail());
        }

        @Test
        @DisplayName("setEmail with invalid email throws and keeps the old value")
        void setInvalidEmail() {
            assertThrows(IllegalArgumentException.class, () -> teacher.setEmail("invalid"));
            assertEquals("smith@school.com", teacher.getEmail());
        }

        @Test
        @DisplayName("setYearsOfExperience with negative value throws and keeps the old value")
        void setNegativeExperience() {
            assertThrows(IllegalArgumentException.class, () -> teacher.setYearsOfExperience(-5));
            assertEquals(8, teacher.getYearsOfExperience());
        }
    }
}
