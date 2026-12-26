package com.abol.model;

// ========================================
// 1. ADMIN CLASS
// ========================================

public class Admin extends Account {

    // Admin Attributes
    private String firstName;
    private String lastName;

    // Constructor
    public Admin(String email, String password,
                 String firstName, String lastName) {

        super(email, password);

        this.firstName = firstName;
        this.lastName = lastName;
    }

    // Get First Name
    public String getFirstName() {
        return firstName;
    }

    // Get Last Name
    public String getLastName() {
        return lastName;
    }

    // Get Account Role
    @Override
    public String getRole() {
        return "ADMIN";
    }
}


