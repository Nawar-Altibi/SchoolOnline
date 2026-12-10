package com.bootcamp.onlineschool.model;

import java.util.Objects;

/**
 * Abstract base class for every person in the online school (Exercise 7).
 * Demonstrates:
 * - Abstract classes and abstract methods
 * - Inheritance and code reuse (shared fields live here)
 * - Polymorphism through {@link #getRole()}
 */
public abstract class User {
    /** Only addresses in this domain are accepted by {@link #isValidEmail()}. */
    public static final String SCHOOL_EMAIL_DOMAIN = "@school.edu";

    private String id;
    private String name;
    private String email;

    /**
     * Creates a user with the shared identity fields.
     *
     * @param id    unique identifier
     * @param name  display name
     * @param email school email address
     */
    protected User(String id, String name, String email) {
        this.id = id;
        this.name = name;
        this.email = email;
    }

    /**
     * Returns the role of this user, e.g. "Student" or "Teacher".
     *
     * @return the role name
     */
    public abstract String getRole();

    /** @return the unique identifier */
    public String getId() {
        return id;
    }

    /** @param id the new unique identifier */
    public void setId(String id) {
        this.id = id;
    }

    /** @return the display name */
    public String getName() {
        return name;
    }

    /** @param name the new display name */
    public void setName(String name) {
        this.name = name;
    }

    /** @return the email address */
    public String getEmail() {
        return email;
    }

    /** @param email the new email address */
    public void setEmail(String email) {
        this.email = email;
    }

    /**
     * Validates the email (Exercise 2): it must contain "@" and ".", have a
     * non-empty local part and end with "@school.edu" (case-insensitive).
     *
     * @return true if the email is a valid school address
     */
    public boolean isValidEmail() {
        if (email == null || !email.contains("@") || !email.contains(".")) {
            return false;
        }
        String lower = email.trim().toLowerCase();
        return lower.endsWith(SCHOOL_EMAIL_DOMAIN)
                && lower.length() > SCHOOL_EMAIL_DOMAIN.length()
                && lower.indexOf('@') == lower.length() - SCHOOL_EMAIL_DOMAIN.length();
    }

    @Override
    public String toString() {
        return String.format("%s{id='%s', name='%s', email='%s'}", getRole(), id, name, email);
    }

    /**
     * Two users are equal when they are of the same concrete type and share the same ID.
     */
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        User user = (User) o;
        return Objects.equals(id, user.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(getClass(), id);
    }
}
