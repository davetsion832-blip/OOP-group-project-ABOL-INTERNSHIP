package com.abol.model;

// ========================================
// 1. STUDENT CLASS
// ========================================

public class Student extends Account {

    // Student Attributes
    private String firstName;
    private String lastName;
    private String university;
    private String fieldOfStudy;

    // Constructor
    public Student(String email, String password,
                   String firstName, String lastName,
                   String university, String fieldOfStudy) {

        super(email, password);

        this.firstName = firstName;
        this.lastName = lastName;
        this.university = university;
        this.fieldOfStudy = fieldOfStudy;
    }

    // Get First Name
    public String getFirstName() {
        return firstName;
    }

    // Get Last Name
    public String getLastName() {
        return lastName;
    }

    // Get University
    public String getUniversity() {
        return university;
    }

    // Get Field Of Study
    public String getFieldOfStudy() {
        return fieldOfStudy;
    }

    // Get Account Role
    @Override
    public String getRole() {
        return "STUDENT";
    }
}

