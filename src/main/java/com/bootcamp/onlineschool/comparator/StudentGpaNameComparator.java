package com.bootcamp.onlineschool.comparator;

import com.bootcamp.onlineschool.model.Student;

import java.util.Comparator;

/**
 * Sorts students by GPA descending, breaking ties by name ascending (Exercise 8).
 * Null students are placed last.
 */
public class StudentGpaNameComparator implements Comparator<Student> {
    private static final Comparator<Student> DELEGATE = Comparator.nullsLast(
            Comparator.comparingDouble(Student::getGpa).reversed()
                    .thenComparing(new StudentNameComparator()));

    @Override
    public int compare(Student a, Student b) {
        return DELEGATE.compare(a, b);
    }
}
