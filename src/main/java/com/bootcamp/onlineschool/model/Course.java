package com.bootcamp.onlineschool.model;

import java.util.Objects;

/**
 * A course students can enroll in and teachers can teach (Exercise 4).
 * Courses are identified by their {@code courseId}.
 */
public class Course {
    private String courseId;
    private String name;
    private int credits;

    /**
     * Creates a course.
     *
     * @param courseId unique course identifier (required)
     * @param name     course name
     * @param credits  number of credits, must be positive
     * @throws IllegalArgumentException if the ID is blank or credits are not positive
     */
    public Course(String courseId, String name, int credits) {
        setCourseId(courseId);
        setName(name);
        setCredits(credits);
    }

    /** @return the course ID */
    public String getCourseId() {
        return courseId;
    }

    /**
     * @param courseId the new course ID
     * @throws IllegalArgumentException if the ID is null or blank
     */
    public void setCourseId(String courseId) {
        if (courseId == null || courseId.isBlank()) {
            throw new IllegalArgumentException("Course ID cannot be null or blank");
        }
        this.courseId = courseId;
    }

    /** @return the course name */
    public String getName() {
        return name;
    }

    /** @param name the new course name */
    public void setName(String name) {
        this.name = name;
    }

    /** @return the number of credits */
    public int getCredits() {
        return credits;
    }

    /**
     * @param credits the new number of credits
     * @throws IllegalArgumentException if credits are not positive
     */
    public void setCredits(int credits) {
        if (credits <= 0) {
            throw new IllegalArgumentException("Credits must be positive");
        }
        this.credits = credits;
    }

    @Override
    public String toString() {
        return String.format("Course{id='%s', name='%s', credits=%d}", courseId, name, credits);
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
