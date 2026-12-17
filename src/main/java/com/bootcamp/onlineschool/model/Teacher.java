package com.bootcamp.onlineschool.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * Teacher in the online school.
 */
public class Teacher {
    /** Years of experience at which a teacher counts as experienced. */
    public static final int EXPERIENCED_THRESHOLD = 5;

    private final String id;
    private String name;
    private String email;
    private String department;
    private int yearsOfExperience;
    private final List<Course> courses = new ArrayList<>();

    /**
     * Creates a teacher.
     *
     * @throws IllegalArgumentException if the email is null/lacks '@', or experience is negative
     */
    public Teacher(String id, String name, String email, String department, int yearsOfExperience) {
        validateEmail(email);
        validateExperience(yearsOfExperience);
        this.id = id;
        this.name = name;
        this.email = email;
        this.department = department;
        this.yearsOfExperience = yearsOfExperience;
    }

    private static void validateEmail(String email) {
        if (email == null || !email.contains("@")) {
            throw new IllegalArgumentException("Email must contain @");
        }
    }

    private static void validateExperience(int years) {
        if (years < 0) {
            throw new IllegalArgumentException("Years of experience cannot be negative");
        }
    }

    /** Returns the teacher id. */
    public String getId() { return id; }

    /** Returns the teacher name. */
    public String getName() { return name; }

    /** Sets the teacher name. */
    public void setName(String name) { this.name = name; }

    /** Returns the email. */
    public String getEmail() { return email; }

    /**
     * Sets the email.
     *
     * @throws IllegalArgumentException if the email is null or lacks '@'
     */
    public void setEmail(String email) {
        validateEmail(email);
        this.email = email;
    }

    /** Returns the department. */
    public String getDepartment() { return department; }

    /** Sets the department. */
    public void setDepartment(String department) { this.department = department; }

    /** Returns the years of experience. */
    public int getYearsOfExperience() { return yearsOfExperience; }

    /**
     * Sets the years of experience.
     *
     * @throws IllegalArgumentException if negative
     */
    public void setYearsOfExperience(int yearsOfExperience) {
        validateExperience(yearsOfExperience);
        this.yearsOfExperience = yearsOfExperience;
    }

    /** Returns an unmodifiable view of the teacher's courses. */
    public List<Course> getCourses() { return Collections.unmodifiableList(courses); }

    /**
     * Adds a course to this teacher.
     *
     * @return true if added; false if already assigned
     * @throws IllegalArgumentException if course is null
     */
    public boolean addCourse(Course course) {
        if (course == null) {
            throw new IllegalArgumentException("Course cannot be null");
        }
        if (courses.contains(course)) {
            return false;
        }
        return courses.add(course);
    }

    /**
     * Removes a course from this teacher.
     *
     * @return true if the course was assigned and removed
     */
    public boolean removeCourse(Course course) {
        return courses.remove(course);
    }

    /** Returns the number of courses taught. */
    public int getCourseCount() { return courses.size(); }

    /** Returns true if the teacher has at least 5 years of experience. */
    public boolean isExperienced() { return yearsOfExperience >= EXPERIENCED_THRESHOLD; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        return Objects.equals(id, ((Teacher) o).id);
    }

    @Override
    public int hashCode() { return Objects.hash(id); }

    @Override
    public String toString() {
        return String.format("Teacher{id='%s', name='%s', department='%s', experience=%d, courses=%d}",
                id, name, department, yearsOfExperience, courses.size());
    }
}
