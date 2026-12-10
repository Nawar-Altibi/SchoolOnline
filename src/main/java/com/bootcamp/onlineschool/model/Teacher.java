package com.bootcamp.onlineschool.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Teacher class extending {@link User} (Exercise 7).
 */
public class Teacher extends User {
    private String department;
    private final List<Course> coursesTaught = new ArrayList<>();

    /**
     * Creates a teacher.
     *
     * @param teacherId  unique identifier
     * @param name       display name
     * @param email      school email
     * @param department department name
     */
    public Teacher(String teacherId, String name, String email, String department) {
        super(teacherId, name, email);
        this.department = department;
    }

    @Override
    public String getRole() {
        return "Teacher";
    }

    /** @return the department */
    public String getDepartment() {
        return department;
    }

    /** @param department the new department */
    public void setDepartment(String department) {
        this.department = department;
    }

    /**
     * Assigns a course to this teacher. Assigning the same course twice has no effect.
     *
     * @param course the course to assign
     * @return true if assigned, false if it was already assigned
     * @throws IllegalArgumentException if the course is null
     */
    public boolean assignCourse(Course course) {
        if (course == null) {
            throw new IllegalArgumentException("Course cannot be null");
        }
        if (coursesTaught.contains(course)) {
            return false;
        }
        return coursesTaught.add(course);
    }

    /**
     * Removes a course by its ID.
     *
     * @param courseId the ID of the course to remove
     * @return true if a course was removed
     */
    public boolean removeCourse(String courseId) {
        return coursesTaught.removeIf(c -> c.getCourseId().equals(courseId));
    }

    /** @return a read-only view of the courses taught */
    public List<Course> getCoursesTaught() {
        return Collections.unmodifiableList(coursesTaught);
    }

    @Override
    public String toString() {
        return String.format("Teacher{id='%s', name='%s', email='%s', department='%s', courses=%d}",
                getId(), getName(), getEmail(), department, coursesTaught.size());
    }
}
