package com.abol.model;

// ========================================
// 1. ACCOUNT CLASS
// ========================================

public abstract class Account {

    // Account Attributes
    private String email;
    private String password;

    // Constructor
    public Account(String email, String password) {
        this.email = email;
        this.password = password;
    }

    // Get Email
    public String getEmail() {
        return email;
    }

    // Set Email
    public void setEmail(String email) {
        this.email = email;
    }

    // Get Password
    public String getPassword() {
        return password;
    }

    // Set Password
    public void setPassword(String password) {
        this.password = password;
    }

    // Get Account Role
    public abstract String getRole();
}

