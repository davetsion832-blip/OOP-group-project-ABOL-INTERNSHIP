package com.abol.model;

// ========================================
// 1. IMPORTS
// ========================================

// Java Time
import java.time.LocalDate;


// ========================================
// 2. APPLICATION CLASS
// ========================================

public class Application {

    // ========================================
    // 3. APPLICATION INFORMATION
    // ========================================

    private String applicationId;
    private String internshipId;
    private String studentEmail;


    // ========================================
    // 4. APPLICATION DOCUMENTS
    // ========================================

    private String coverLetter;
    private String cvPath;


    // ========================================
    // 5. APPLICATION STATUS
    // ========================================

    private LocalDate applicationDate;
    private ApplicationStatus status;
    private String feedback;


    // ========================================
    // 6. CONSTRUCTOR
    // ========================================

    public Application(
            String applicationId,
            String internshipId,
            String studentEmail,
            String coverLetter,
            String cvPath,
            LocalDate applicationDate,
            ApplicationStatus status,
            String feedback) {

        this.applicationId = applicationId;
        this.internshipId = internshipId;
        this.studentEmail = studentEmail;
        this.coverLetter = coverLetter;
        this.cvPath = cvPath;
        this.applicationDate = applicationDate;
        this.status = status;
        this.feedback = feedback;
    }


    // ========================================
    // 7. GETTERS
    // ========================================

    public String getApplicationId() {
        return applicationId;
    }

    public String getInternshipId() {
        return internshipId;
    }

    public String getStudentEmail() {
        return studentEmail;
    }

    public String getCoverLetter() {
        return coverLetter;
    }

    public String getCvPath() {
        return cvPath;
    }

    public LocalDate getApplicationDate() {
        return applicationDate;
    }

    public ApplicationStatus getStatus() {
        return status;
    }

    public String getFeedback() {
        return feedback;
    }


    // ========================================
    // 8. SETTERS
    // ========================================

    public void setCoverLetter(String coverLetter) {
        this.coverLetter = coverLetter;
    }

    public void setCvPath(String cvPath) {
        this.cvPath = cvPath;
    }

    public void setStatus(ApplicationStatus status) {
        this.status = status;
    }

    public void setFeedback(String feedback) {
        this.feedback = feedback;
    }
}

