package com.bootcamp.onlineschool.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * Course class demonstrating:
 * - Encapsulation
 * - Validation
 * - Object equality
 */
public class Course {
    /** Default maximum capacity of a course. */
    public static final int DEFAULT_MAX_CAPACITY = 30;
    /** Maximum number of students allowed on the waitlist. */
    public static final int MAX_WAITLIST_SIZE = 10;

    private String courseId;
    private String courseName;
    private int credits;
    private String instructor;
    private int maxStudents;
    private int enrolledStudents;
    private final List<Student> waitlist = new ArrayList<>();

    /**
     * Creates a course with the default capacity of {@value #DEFAULT_MAX_CAPACITY}.
     */
    public Course(String courseId, String courseName, int credits, String instructor) {
        this(courseId, courseName, credits, instructor, DEFAULT_MAX_CAPACITY);
    }

    public Course(String courseId, String courseName, int credits, String instructor, int maxStudents) {
        this.courseId = courseId;
        this.courseName = courseName;
        this.credits = credits;
        this.instructor = instructor;
        this.maxStudents = maxStudents;
        this.enrolledStudents = 0;
    }
    
    public String getCourseId() {
        return courseId;
    }
    
    public String getCourseName() {
        return courseName;
    }
    
    public int getCredits() {
        return credits;
    }
    
    public String getInstructor() {
        return instructor;
    }
    
    public int getMaxStudents() {
        return maxStudents;
    }
    
    public int getEnrolledStudents() {
        return enrolledStudents;
    }
    
    public int getAvailableSeats() {
        return maxStudents - enrolledStudents;
    }
    
    public boolean isFull() {
        return enrolledStudents >= maxStudents;
    }
    
    public boolean enrollStudent() {
        if (isFull()) {
            return false;
        }
        enrolledStudents++;
        return true;
    }
    
    public boolean unenrollStudent() {
        if (enrolledStudents <= 0) {
            return false;
        }
        enrolledStudents--;
        return true;
    }
    
    /**
     * Returns the maximum capacity of this course (default 30).
     */
    public int getMaxCapacity() {
        return maxStudents;
    }

    /**
     * Adds a student to the end of the waitlist. Only allowed while the course is full.
     *
     * @param student the student to add
     * @return true if added; false if the course is not full, the waitlist is full,
     *         or the student is already waitlisted
     * @throws IllegalArgumentException if student is null
     */
    public boolean addToWaitlist(Student student) {
        if (student == null) {
            throw new IllegalArgumentException("Student cannot be null");
        }
        if (!isFull() || waitlist.size() >= MAX_WAITLIST_SIZE || waitlist.contains(student)) {
            return false;
        }
        return waitlist.add(student);
    }

    /**
     * Returns an unmodifiable view of the waitlist in FIFO order.
     */
    public List<Student> getWaitlist() {
        return Collections.unmodifiableList(waitlist);
    }

    /**
     * Returns the number of students currently on the waitlist.
     */
    public int getWaitlistSize() {
        return waitlist.size();
    }

    /**
     * Moves the first student on the waitlist into the course if a seat is available.
     *
     * @return the promoted student, or null if the waitlist is empty or the course is full
     */
    public Student promoteFromWaitlist() {
        if (waitlist.isEmpty() || isFull()) {
            return null;
        }
        Student promoted = waitlist.remove(0);
        enrolledStudents++;
        return promoted;
    }

    public void setInstructor(String instructor) {
        this.instructor = instructor;
    }
    
    @Override
    public String toString() {
        return String.format("Course{id='%s', name='%s', credits=%d, instructor='%s', enrolled=%d/%d}",
                courseId, courseName, credits, instructor, enrolledStudents, maxStudents);
    }
    
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Course course = (Course) o;
        return Objects.equals(courseId, course.courseId);
    }
    
    @Override
    public int hashCode() {
        return Objects.hash(courseId);
    }
}
