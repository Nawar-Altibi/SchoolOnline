package com.bootcamp.onlineschool.comparator;

import com.bootcamp.onlineschool.model.Student;

import java.util.Comparator;

/**
 * Sorts students by email domain (case-insensitive), then by name (Exercise 8).
 * Students without a usable email domain, and null students, are placed last.
 */
public class StudentEmailDomainComparator implements Comparator<Student> {
    private static final Comparator<Student> DELEGATE = Comparator.nullsLast(
            Comparator.comparing(StudentEmailDomainComparator::extractDomain,
                            Comparator.nullsLast(Comparator.<String>naturalOrder()))
                    .thenComparing(new StudentNameComparator()));

    @Override
    public int compare(Student a, Student b) {
        return DELEGATE.compare(a, b);
    }

    /**
     * Extracts the lower-case domain (text after the last "@") from a student's email.
     *
     * @param student the student
     * @return the domain, or null if the email is missing or has no domain
     */
    static String extractDomain(Student student) {
        String email = student.getEmail();
        if (email == null) {
            return null;
        }
        int at = email.lastIndexOf('@');
        if (at < 0 || at == email.length() - 1) {
            return null;
        }
        return email.substring(at + 1).trim().toLowerCase();
    }
}
