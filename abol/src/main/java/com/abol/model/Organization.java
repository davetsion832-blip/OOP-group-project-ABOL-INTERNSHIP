package com.abol.model;

public class Organization extends Account {

    // Organization Information
    private String organizationName;
    private String firstName;
    private String lastName;
    private String phone;
    private String website;

    // Constructor
    public Organization(
            String email,
            String password,
            String organizationName,
            String firstName,
            String lastName,
            String phone,
            String website) {

        super(email, password);
        this.organizationName = organizationName;
        this.firstName = firstName;
        this.lastName = lastName;
        this.phone = phone;
        this.website = website;
    }

    // Getters
    public String getOrganizationName() { return organizationName; }
    public String getFirstName() { return firstName; }
    public String getLastName() { return lastName; }
    public String getPhone() { return phone; }
    public String getWebsite() { return website; }

    // Account Role
    @Override
    public String getRole() { return "ORGANIZATION"; }
}

