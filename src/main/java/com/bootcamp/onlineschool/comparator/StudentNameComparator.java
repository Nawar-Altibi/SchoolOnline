package com.bootcamp.onlineschool.comparator;

import com.bootcamp.onlineschool.model.Student;

import java.util.Comparator;

/**
 * Sorts students by name, case-insensitively (Exercise 8).
 * Null students and null names are placed last.
 */
public class StudentNameComparator implements Comparator<Student> {
    private static final Comparator<Student> DELEGATE = Comparator.nullsLast(
            Comparator.comparing(Student::getName,
                    Comparator.nullsLast(String.CASE_INSENSITIVE_ORDER)));

    @Override
    public int compare(Student a, Student b) {
        return DELEGATE.compare(a, b);
    }
}
