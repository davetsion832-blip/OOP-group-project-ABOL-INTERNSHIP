package com.abol.model;

// ========================================
// 1. IMPORTS
// ========================================

// Java Time
import java.time.LocalDate;


// ========================================
// 2. INTERNSHIP CLASS
// ========================================

public class Internship {

    // ========================================
    // 3. INTERNSHIP INFORMATION
    // ========================================

    private String internshipId;
    private String title;
    private String organizationEmail;
    private String organizationName;
    private String description;


    // ========================================
    // 4. INTERNSHIP REQUIREMENTS
    // ========================================

    private String requiredSkills;
    private String preferredFields;
    private String qualifications;
    private String category;


    // ========================================
    // 5. INTERNSHIP DETAILS
    // ========================================

    private String location;
    private String duration;
    private String workingArrangement;
    private LocalDate deadline;
    private int availablePositions;
    private String instructions;
    private String compensation;
    private String timeCommitment;
    private String experienceLevel;
    private String languages;


    // ========================================
    // 6. PUBLICATION INFORMATION
    // ========================================

    private LocalDate publicationDate;
    private String status;


    // ========================================
    // 7. CONSTRUCTOR
    // ========================================

    public Internship(
            String internshipId,
            String title,
            String organizationEmail,
            String organizationName,
            String description,
            String requiredSkills,
            String preferredFields,
            String qualifications,
            String category,
            String location,
            String duration,
            String workingArrangement,
            LocalDate deadline,
            int availablePositions,
            String instructions,
            LocalDate publicationDate,
            String status) {

        this(
                internshipId,
                title,
                organizationEmail,
                organizationName,
                description,
                requiredSkills,
                preferredFields,
                qualifications,
                category,
                location,
                duration,
                workingArrangement,
                deadline,
                availablePositions,
                instructions,
                publicationDate,
                status,
                "",
                "",
                "",
                ""
        );
    }

    public Internship(
            String internshipId,
            String title,
            String organizationEmail,
            String organizationName,
            String description,
            String requiredSkills,
            String preferredFields,
            String qualifications,
            String category,
            String location,
            String duration,
            String workingArrangement,
            LocalDate deadline,
            int availablePositions,
            String instructions,
            LocalDate publicationDate,
            String status,
            String compensation,
            String timeCommitment,
            String experienceLevel,
            String languages) {

        this.internshipId = internshipId;
        this.title = title;
        this.organizationEmail = organizationEmail;
        this.organizationName = organizationName;
        this.description = description;

        this.requiredSkills = requiredSkills;
        this.preferredFields = preferredFields;
        this.qualifications = qualifications;
        this.category = category;

        this.location = location;
        this.duration = duration;
        this.workingArrangement = workingArrangement;
        this.deadline = deadline;
        this.availablePositions = availablePositions;
        this.instructions = instructions;

        this.publicationDate = publicationDate;
        this.status = status;

        this.compensation = compensation == null ? "" : compensation;
        this.timeCommitment = timeCommitment == null ? "" : timeCommitment;
        this.experienceLevel = experienceLevel == null ? "" : experienceLevel;
        this.languages = languages == null ? "" : languages;
    }


    // ========================================
    // 8. GETTERS
    // ========================================

    public String getInternshipId() {
        return internshipId;
    }

    public String getTitle() {
        return title;
    }

    public String getOrganizationEmail() {
        return organizationEmail;
    }

    public String getOrganizationName() {
        return organizationName;
    }

    public String getDescription() {
        return description;
    }

    public String getRequiredSkills() {
        return requiredSkills;
    }

    public String getPreferredFields() {
        return preferredFields;
    }

    public String getQualifications() {
        return qualifications;
    }

    public String getCategory() {
        return category;
    }

    public String getLocation() {
        return location;
    }

    public String getDuration() {
        return duration;
    }

    public String getWorkingArrangement() {
        return workingArrangement;
    }

    public LocalDate getDeadline() {
        return deadline;
    }

    public int getAvailablePositions() {
        return availablePositions;
    }

    public String getInstructions() {
        return instructions;
    }

    public LocalDate getPublicationDate() {
        return publicationDate;
    }

    public String getStatus() {
        return status;
    }

    public String getCompensation() {
        return compensation;
    }

    public String getTimeCommitment() {
        return timeCommitment;
    }

    public String getExperienceLevel() {
        return experienceLevel;
    }

    public String getLanguages() {
        return languages;
    }


    // ========================================
    // 9. SETTERS
    // ========================================

    public void setTitle(String title) {
        this.title = title;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public void setRequiredSkills(String requiredSkills) {
        this.requiredSkills = requiredSkills;
    }

    public void setPreferredFields(String preferredFields) {
        this.preferredFields = preferredFields;
    }

    public void setQualifications(String qualifications) {
        this.qualifications = qualifications;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public void setDuration(String duration) {
        this.duration = duration;
    }

    public void setWorkingArrangement(String workingArrangement) {
        this.workingArrangement = workingArrangement;
    }

    public void setDeadline(LocalDate deadline) {
        this.deadline = deadline;
    }

    public void setAvailablePositions(int availablePositions) {
        this.availablePositions = availablePositions;
    }

    public void setInstructions(String instructions) {
        this.instructions = instructions;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public void setCompensation(String compensation) {
        this.compensation = compensation == null ? "" : compensation;
    }

    public void setTimeCommitment(String timeCommitment) {
        this.timeCommitment = timeCommitment == null ? "" : timeCommitment;
    }

    public void setExperienceLevel(String experienceLevel) {
        this.experienceLevel = experienceLevel == null ? "" : experienceLevel;
    }

    public void setLanguages(String languages) {
        this.languages = languages == null ? "" : languages;
    }
}

