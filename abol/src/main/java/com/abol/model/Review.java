package com.abol.model;

import java.time.LocalDate;

/**
 * Domain model representing a bidirectional review between a student and an organization
 * based on an accepted internship collaboration.
 */
public class Review {

    public static final String ROLE_STUDENT = "STUDENT";
    public static final String ROLE_ORGANIZATION = "ORGANIZATION";

    private final String reviewId;
    private final String internshipId;
    private final String internshipTitle;
    private final String organizationEmail;
    private final String organizationName;
    private final String studentEmail;
    private final String studentName;
    private int rating;
    private String title;
    private String comment;
    private final LocalDate createdDate;
    private String organizationReply;
    private final String reviewerRole;

    public Review(
            String reviewId,
            String internshipId,
            String internshipTitle,
            String organizationEmail,
            String organizationName,
            String studentEmail,
            String studentName,
            int rating,
            String title,
            String comment,
            LocalDate createdDate,
            String organizationReply
    ) {
        this(
                reviewId,
                internshipId,
                internshipTitle,
                organizationEmail,
                organizationName,
                studentEmail,
                studentName,
                rating,
                title,
                comment,
                createdDate,
                organizationReply,
                ROLE_STUDENT
        );
    }

    public Review(
            String reviewId,
            String internshipId,
            String internshipTitle,
            String organizationEmail,
            String organizationName,
            String studentEmail,
            String studentName,
            int rating,
            String title,
            String comment,
            LocalDate createdDate,
            String organizationReply,
            String reviewerRole
    ) {
        this.reviewId = reviewId;
        this.internshipId = internshipId;
        this.internshipTitle = internshipTitle;
        this.organizationEmail = organizationEmail;
        this.organizationName = organizationName;
        this.studentEmail = studentEmail;
        this.studentName = studentName;
        this.rating = clampRating(rating);
        this.title = title;
        this.comment = comment;
        this.createdDate = createdDate == null ? LocalDate.now() : createdDate;
        this.organizationReply = organizationReply == null ? "" : organizationReply;
        this.reviewerRole = normalizeRole(reviewerRole);
    }

    private static String normalizeRole(String role) {
        return ROLE_ORGANIZATION.equalsIgnoreCase(role == null ? "" : role.trim())
                ? ROLE_ORGANIZATION
                : ROLE_STUDENT;
    }

    private static int clampRating(int rating) {
        if (rating < 1) {
            return 1;
        }
        return Math.min(rating, 5);
    }

    public String getReviewId() {
        return reviewId;
    }

    public String getInternshipId() {
        return internshipId;
    }

    public String getInternshipTitle() {
        return internshipTitle;
    }

    public String getOrganizationEmail() {
        return organizationEmail;
    }

    public String getOrganizationName() {
        return organizationName;
    }

    public String getStudentEmail() {
        return studentEmail;
    }

    public String getStudentName() {
        return studentName;
    }

    public int getRating() {
        return rating;
    }

    public void setRating(int rating) {
        this.rating = clampRating(rating);
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getComment() {
        return comment;
    }

    public void setComment(String comment) {
        this.comment = comment;
    }

    public LocalDate getCreatedDate() {
        return createdDate;
    }

    public String getOrganizationReply() {
        return organizationReply;
    }

    public void setOrganizationReply(String organizationReply) {
        this.organizationReply = organizationReply == null ? "" : organizationReply;
    }

    public String getReviewerRole() {
        return reviewerRole;
    }

    public boolean isFromOrganization() {
        return ROLE_ORGANIZATION.equals(reviewerRole);
    }

    public boolean isFromStudent() {
        return !isFromOrganization();
    }

    public String getAuthorEmail() {
        return isFromOrganization() ? organizationEmail : studentEmail;
    }

    public String getAuthorName() {
        return isFromOrganization() ? organizationName : studentName;
    }

    public String getRecipientEmail() {
        return isFromOrganization() ? studentEmail : organizationEmail;
    }

    public String getRecipientName() {
        return isFromOrganization() ? studentName : organizationName;
    }
}
