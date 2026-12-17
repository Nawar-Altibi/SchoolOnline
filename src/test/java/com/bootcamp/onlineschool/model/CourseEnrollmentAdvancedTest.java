package com.bootcamp.onlineschool.model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.RepeatedTest;
import org.junit.jupiter.api.RepetitionInfo;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Course Enrollment Advanced Tests")
class CourseEnrollmentAdvancedTest {

    private static final int CAPACITY = 5;

    private Course course;

    private static Student student(int i) {
        return new Student("S" + i, "Student " + i, "s" + i + "@school.com");
    }

    private void fillCourse() {
        for (int i = 0; i < CAPACITY; i++) {
            course.enrollStudent();
        }
    }

    @BeforeEach
    void setUp() {
        course = new Course("CS201", "Algorithms", 4, "Dr. Knuth", CAPACITY);
    }

    @Nested
    @DisplayName("Capacity Tests")
    class CapacityTests {

        @Test
        @DisplayName("Default capacity is 30")
        void defaultCapacity() {
            Course defaultCourse = new Course("C1", "Default", 3, "Someone");
            assertAll(
                    () -> assertEquals(30, defaultCourse.getMaxCapacity()),
                    () -> assertEquals(30, Course.DEFAULT_MAX_CAPACITY));
        }

        @Test
        @DisplayName("Enrollment succeeds up to capacity")
        void enrollUpToCapacity() {
            for (int i = 0; i < CAPACITY; i++) {
                assertTrue(course.enrollStudent(), "Enrollment " + (i + 1) + " should succeed");
            }
            assertEquals(CAPACITY, course.getEnrolledStudents());
        }

        @Test
        @DisplayName("Enrollment beyond capacity fails")
        void enrollBeyondCapacity() {
            fillCourse();
            assertFalse(course.enrollStudent());
            assertEquals(CAPACITY, course.getEnrolledStudents());
        }

        @Test
        @DisplayName("Available seats equals capacity for an empty course")
        void availableSeatsEmpty() {
            assertEquals(CAPACITY, course.getAvailableSeats());
        }

        @Test
        @DisplayName("Available seats decreases with each enrollment")
        void availableSeatsDecrease() {
            course.enrollStudent();
            course.enrollStudent();
            assertEquals(CAPACITY - 2, course.getAvailableSeats());
        }

        @Test
        @DisplayName("Available seats is zero when full")
        void availableSeatsWhenFull() {
            fillCourse();
            assertEquals(0, course.getAvailableSeats());
        }

        @Test
        @DisplayName("isFull is false until the last seat is taken")
        void isFullFalseUntilLastSeat() {
            for (int i = 0; i < CAPACITY - 1; i++) {
                course.enrollStudent();
            }
            assertFalse(course.isFull());
            course.enrollStudent();
            assertTrue(course.isFull());
        }

        @Test
        @DisplayName("Unenrolling from a full course frees a seat and clears isFull")
        void unenrollFreesSeat() {
            fillCourse();
            assertTrue(course.unenrollStudent());
            assertAll(
                    () -> assertFalse(course.isFull()),
                    () -> assertEquals(1, course.getAvailableSeats()));
        }
    }

    @Nested
    @DisplayName("Waitlist Tests")
    class WaitlistTests {

        @Test
        @DisplayName("Student can be waitlisted when the course is full")
        void addToWaitlistWhenFull() {
            fillCourse();
            assertTrue(course.addToWaitlist(student(1)));
            assertEquals(1, course.getWaitlistSize());
        }

        @Test
        @DisplayName("Student cannot be waitlisted while seats are available")
        void cannotWaitlistWhenNotFull() {
            assertFalse(course.addToWaitlist(student(1)));
            assertEquals(0, course.getWaitlistSize());
        }

        @Test
        @DisplayName("Null student on waitlist throws")
        void nullStudentThrows() {
            fillCourse();
            assertThrows(IllegalArgumentException.class, () -> course.addToWaitlist(null));
        }

        @Test
        @DisplayName("Waitlist keeps FIFO order")
        void waitlistFifoOrder() {
            fillCourse();
            Student a = student(1), b = student(2), c = student(3);
            course.addToWaitlist(a);
            course.addToWaitlist(b);
            course.addToWaitlist(c);
            assertEquals(List.of(a, b, c), course.getWaitlist());
        }

        @Test
        @DisplayName("Promotion moves the first waitlisted student into the course")
        void promoteFromWaitlist() {
            fillCourse();
            Student first = student(1);
            course.addToWaitlist(first);
            course.addToWaitlist(student(2));

            course.unenrollStudent();
            Student promoted = course.promoteFromWaitlist();

            assertAll(
                    () -> assertSame(first, promoted),
                    () -> assertEquals(1, course.getWaitlistSize()),
                    () -> assertEquals(CAPACITY, course.getEnrolledStudents()),
                    () -> assertTrue(course.isFull()));
        }

        @Test
        @DisplayName("Promotion does nothing when the course is still full or the waitlist is empty")
        void promoteNotPossible() {
            assertNull(course.promoteFromWaitlist(), "empty waitlist");
            fillCourse();
            course.addToWaitlist(student(1));
            assertNull(course.promoteFromWaitlist(), "course full");
            assertEquals(1, course.getWaitlistSize());
        }

        @Test
        @DisplayName("Waitlist is limited and rejects duplicates")
        void waitlistLimitsAndDuplicates() {
            fillCourse();
            for (int i = 0; i < Course.MAX_WAITLIST_SIZE; i++) {
                assertTrue(course.addToWaitlist(student(i)));
            }
            assertAll(
                    () -> assertFalse(course.addToWaitlist(student(999)), "over waitlist limit"),
                    () -> assertEquals(Course.MAX_WAITLIST_SIZE, course.getWaitlistSize()));

            Course other = new Course("C2", "Other", 3, "X", 1);
            other.enrollStudent();
            Student s = student(1);
            assertTrue(other.addToWaitlist(s));
            assertFalse(other.addToWaitlist(s), "duplicate");
        }
    }

    @Nested
    @DisplayName("Repeated Enrollment Tests")
    class RepeatedEnrollmentTests {

        @RepeatedTest(value = 10, name = "Fill and overfill course - run {currentRepetition} of {totalRepetitions}")
        @DisplayName("Repeated fill/overfill keeps state consistent")
        void repeatedFill(RepetitionInfo info) {
            int accepted = 0;
            for (int i = 0; i < CAPACITY + 3; i++) {
                if (course.enrollStudent()) {
                    accepted++;
                }
            }
            assertAll(
                    () -> assertEquals(CAPACITY, course.getEnrolledStudents()),
                    () -> assertTrue(course.isFull()));
            assertEquals(CAPACITY, accepted, "repetition " + info.getCurrentRepetition());
        }

        @RepeatedTest(10)
        @DisplayName("Enroll/drop cycles return the course to its initial state")
        void enrollDropCycle() {
            for (int i = 0; i < 20; i++) {
                assertTrue(course.enrollStudent());
                assertTrue(course.unenrollStudent());
            }
            assertAll(
                    () -> assertEquals(0, course.getEnrolledStudents()),
                    () -> assertEquals(CAPACITY, course.getAvailableSeats()));
        }

        @RepeatedTest(10)
        @DisplayName("Seats plus enrolled always equals capacity")
        void invariantHolds(RepetitionInfo info) {
            for (int i = 0; i < info.getCurrentRepetition(); i++) {
                course.enrollStudent();
            }
            assertEquals(CAPACITY, course.getEnrolledStudents() + course.getAvailableSeats());
        }

        @RepeatedTest(10)
        @DisplayName("Concurrent enrollment never exceeds capacity")
        void concurrentEnrollment() throws InterruptedException {
            Course shared = new Course("CONC", "Concurrent", 3, "X", CAPACITY);
            Thread[] threads = new Thread[8];
            for (int t = 0; t < threads.length; t++) {
                threads[t] = new Thread(() -> {
                    synchronized (shared) {
                        shared.enrollStudent();
                    }
                });
                threads[t].start();
            }
            for (Thread t : threads) {
                t.join();
            }
            assertEquals(CAPACITY, shared.getEnrolledStudents());
        }

        @RepeatedTest(10)
        @DisplayName("Waitlist promotion cycle stays consistent")
        void waitlistPromotionCycle() {
            fillCourse();
            course.addToWaitlist(student(1));
            for (int i = 0; i < 3; i++) {
                course.unenrollStudent();
                assertNotNull(course.promoteFromWaitlist());
                assertTrue(course.isFull());
                course.addToWaitlist(student(10 + i));
            }
            assertAll(
                    () -> assertEquals(CAPACITY, course.getEnrolledStudents()),
                    () -> assertEquals(1, course.getWaitlistSize()));
        }
    }
}
