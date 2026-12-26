package com.abol.storage;

import com.abol.common.PropertiesStorageUtils;
import com.abol.common.TextUtils;
import com.abol.model.Account;
import com.abol.model.Application;
import com.abol.model.ApplicationStatus;
import com.abol.model.Internship;
import com.abol.model.Organization;
import com.abol.model.Review;
import com.abol.model.Student;

import java.io.File;
import java.io.IOException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Properties;
import java.util.UUID;

/**
 * Flat-file .properties storage for bidirectional reviews, replies, and work-history review eligibility.
 */
public final class ReviewStorage {

    private static final String FILE_PATH = "data/reviews/reviews.properties";
    private static final String COUNT_KEY = "review.count";
    private static final String PREFIX = "review.";

    private ReviewStorage() {
    }

    /**
     * Represents a student or organization with whom the current user has an accepted internship history.
     */
    public static final class WorkedPartner {
        private final String email;
        private final String name;
        private final List<Internship> internships;

        public WorkedPartner(String email, String name, List<Internship> internships) {
            this.email = TextUtils.safe(email);
            this.name = TextUtils.safeOrFallback(name, this.email);
            this.internships = internships == null ? new ArrayList<>() : internships;
        }

        public String getEmail() {
            return email;
        }

        public String getName() {
            return name;
        }

        public List<Internship> getInternships() {
            return internships;
        }

        @Override
        public String toString() {
            return name;
        }
    }

    public static String generateReviewId() {
        return UUID.randomUUID().toString();
    }

    public static void saveReview(Review review) throws IOException {
        File file = new File(FILE_PATH);
        Properties properties = PropertiesStorageUtils.load(file);
        int count = Integer.parseInt(properties.getProperty(COUNT_KEY, "0"));
        int index = findIndex(properties, count, review.getReviewId());

        if (index < 0) {
            index = count + 1;
            properties.setProperty(COUNT_KEY, String.valueOf(index));
        }

        String p = PREFIX + index + ".";
        properties.setProperty(p + "id", PropertiesStorageUtils.value(review.getReviewId()));
        properties.setProperty(p + "internshipId", PropertiesStorageUtils.value(review.getInternshipId()));
        properties.setProperty(p + "internshipTitle", PropertiesStorageUtils.value(review.getInternshipTitle()));
        properties.setProperty(p + "organizationEmail", PropertiesStorageUtils.value(review.getOrganizationEmail()));
        properties.setProperty(p + "organizationName", PropertiesStorageUtils.value(review.getOrganizationName()));
        properties.setProperty(p + "studentEmail", PropertiesStorageUtils.value(review.getStudentEmail()));
        properties.setProperty(p + "studentName", PropertiesStorageUtils.value(review.getStudentName()));
        properties.setProperty(p + "rating", String.valueOf(review.getRating()));
        properties.setProperty(p + "title", PropertiesStorageUtils.value(review.getTitle()));
        properties.setProperty(p + "comment", PropertiesStorageUtils.value(review.getComment()));
        properties.setProperty(p + "createdDate", PropertiesStorageUtils.dateValue(review.getCreatedDate()));
        properties.setProperty(p + "organizationReply", PropertiesStorageUtils.value(review.getOrganizationReply()));
        properties.setProperty(p + "reviewerRole", PropertiesStorageUtils.value(review.getReviewerRole()));

        PropertiesStorageUtils.save(file, properties, "ABOL Reviews");
    }

    public static List<Review> loadReviews() throws IOException {
        Properties properties = PropertiesStorageUtils.load(new File(FILE_PATH));
        int count = Integer.parseInt(properties.getProperty(COUNT_KEY, "0"));
        List<Review> reviews = new ArrayList<>();

        for (int i = 1; i <= count; i++) {
            String p = PREFIX + i + ".";
            String id = properties.getProperty(p + "id");
            if (id == null || id.isBlank()) {
                continue;
            }
            int rating = parseRating(properties.getProperty(p + "rating", "5"));
            LocalDate createdDate = PropertiesStorageUtils.parseDate(properties.getProperty(p + "createdDate"));

            reviews.add(new Review(
                    id,
                    properties.getProperty(p + "internshipId", ""),
                    properties.getProperty(p + "internshipTitle", ""),
                    properties.getProperty(p + "organizationEmail", ""),
                    properties.getProperty(p + "organizationName", ""),
                    properties.getProperty(p + "studentEmail", ""),
                    properties.getProperty(p + "studentName", ""),
                    rating,
                    properties.getProperty(p + "title", ""),
                    properties.getProperty(p + "comment", ""),
                    createdDate,
                    properties.getProperty(p + "organizationReply", ""),
                    properties.getProperty(p + "reviewerRole", Review.ROLE_STUDENT)
            ));
        }

        reviews.sort(Comparator.comparing(Review::getCreatedDate).reversed());
        return reviews;
    }

    public static List<Review> loadReviewsByOrganization(String organizationEmail) throws IOException {
        List<Review> result = new ArrayList<>();
        if (organizationEmail == null || organizationEmail.isBlank()) {
            return result;
        }
        String needle = organizationEmail.trim();
        for (Review review : loadReviews()) {
            if (review.getOrganizationEmail().equalsIgnoreCase(needle)) {
                result.add(review);
            }
        }
        return result;
    }

    public static List<Review> loadReviewsAboutOrganization(String organizationEmail) throws IOException {
        List<Review> result = new ArrayList<>();
        for (Review review : loadReviewsByOrganization(organizationEmail)) {
            if (review.isFromStudent()) {
                result.add(review);
            }
        }
        return result;
    }

    public static List<Review> loadReviewsWrittenByOrganization(String organizationEmail) throws IOException {
        List<Review> result = new ArrayList<>();
        for (Review review : loadReviewsByOrganization(organizationEmail)) {
            if (review.isFromOrganization()) {
                result.add(review);
            }
        }
        return result;
    }

    public static List<Review> loadReviewsByStudent(String studentEmail) throws IOException {
        List<Review> result = new ArrayList<>();
        if (studentEmail == null || studentEmail.isBlank()) {
            return result;
        }
        String needle = studentEmail.trim();
        for (Review review : loadReviews()) {
            if (review.getStudentEmail().equalsIgnoreCase(needle)) {
                result.add(review);
            }
        }
        return result;
    }

    public static List<Review> loadReviewsWrittenByStudent(String studentEmail) throws IOException {
        List<Review> result = new ArrayList<>();
        for (Review review : loadReviewsByStudent(studentEmail)) {
            if (review.isFromStudent()) {
                result.add(review);
            }
        }
        return result;
    }

    public static List<Review> loadReviewsAboutStudent(String studentEmail) throws IOException {
        List<Review> result = new ArrayList<>();
        for (Review review : loadReviewsByStudent(studentEmail)) {
            if (review.isFromOrganization()) {
                result.add(review);
            }
        }
        return result;
    }

    public static void deleteReview(String reviewId) throws IOException {
        if (reviewId == null || reviewId.isBlank()) {
            return;
        }
        File file = new File(FILE_PATH);
        Properties properties = PropertiesStorageUtils.load(file);
        int count = Integer.parseInt(properties.getProperty(COUNT_KEY, "0"));
        int index = findIndex(properties, count, reviewId);
        if (index < 0) {
            return;
        }
        removeAndShift(properties, count, index);
        PropertiesStorageUtils.save(file, properties, "ABOL Reviews");
    }

    public static double calculateAverageRating(List<Review> reviews) {
        if (reviews == null || reviews.isEmpty()) {
            return 0.0;
        }
        int total = 0;
        for (Review review : reviews) {
            total += review.getRating();
        }
        return (double) total / reviews.size();
    }

    public static boolean hasStudentReviewed(String studentEmail, String organizationEmail, String internshipId) {
        if (studentEmail == null || organizationEmail == null) {
            return false;
        }
        try {
            for (Review review : loadReviewsWrittenByStudent(studentEmail)) {
                boolean sameOrg = review.getOrganizationEmail().equalsIgnoreCase(organizationEmail.trim());
                boolean sameInternship = internshipId == null || internshipId.isBlank()
                        ? review.getInternshipId().isBlank()
                        : review.getInternshipId().equals(internshipId);
                if (sameOrg && sameInternship) {
                    return true;
                }
            }
        } catch (IOException ignored) {
            return false;
        }
        return false;
    }

    /**
     * Loads organizations with which the given student has at least one ACCEPTED internship application.
     */
    public static List<WorkedPartner> loadWorkedOrganizationsForStudent(String studentEmail) {
        String cleanStudent = TextUtils.safe(studentEmail);
        if (cleanStudent.isEmpty()) {
            return new ArrayList<>();
        }
        try {
            Map<String, Internship> internshipsById = new LinkedHashMap<>();
            for (Internship internship : InternshipStorage.loadInternships()) {
                internshipsById.put(internship.getInternshipId(), internship);
            }

            Map<String, Organization> orgAccounts = new LinkedHashMap<>();
            for (Account account : AccountStorage.getAllAccounts()) {
                if (account instanceof Organization org) {
                    orgAccounts.put(TextUtils.safe(org.getEmail()).toLowerCase(Locale.ROOT), org);
                }
            }

            Map<String, WorkedPartner> partners = new LinkedHashMap<>();
            for (Application app : ApplicationStorage.loadApplicationsByStudent(cleanStudent)) {
                if (app.getStatus() != ApplicationStatus.ACCEPTED) {
                    continue;
                }
                Internship internship = internshipsById.get(app.getInternshipId());
                if (internship == null) {
                    continue;
                }
                String orgEmail = TextUtils.safe(internship.getOrganizationEmail());
                if (orgEmail.isEmpty()) {
                    continue;
                }
                String key = orgEmail.toLowerCase(Locale.ROOT);
                WorkedPartner partner = partners.get(key);
                if (partner == null) {
                    String orgName = resolveOrganizationName(orgEmail, internship.getOrganizationName(), orgAccounts);
                    partner = new WorkedPartner(orgEmail, orgName, new ArrayList<>());
                    partners.put(key, partner);
                }
                addUniqueInternship(partner.getInternships(), internship);
            }

            List<WorkedPartner> result = new ArrayList<>(partners.values());
            result.sort(Comparator.comparing(WorkedPartner::getName, String.CASE_INSENSITIVE_ORDER));
            return result;
        } catch (IOException ignored) {
            return new ArrayList<>();
        }
    }

    /**
     * Loads students who have at least one ACCEPTED application with the given organization.
     */
    public static List<WorkedPartner> loadWorkedStudentsForOrganization(String organizationEmail) {
        String cleanOrg = TextUtils.safe(organizationEmail);
        if (cleanOrg.isEmpty()) {
            return new ArrayList<>();
        }
        try {
            Map<String, Internship> orgInternships = new LinkedHashMap<>();
            for (Internship internship : InternshipStorage.loadInternshipsByOrganization(cleanOrg)) {
                orgInternships.put(internship.getInternshipId(), internship);
            }
            if (orgInternships.isEmpty()) {
                return new ArrayList<>();
            }

            Map<String, Student> studentAccounts = new LinkedHashMap<>();
            for (Account account : AccountStorage.getAllAccounts()) {
                if (account instanceof Student student) {
                    studentAccounts.put(TextUtils.safe(student.getEmail()).toLowerCase(Locale.ROOT), student);
                }
            }

            Map<String, WorkedPartner> partners = new LinkedHashMap<>();
            for (Application app : ApplicationStorage.loadApplications()) {
                if (app.getStatus() != ApplicationStatus.ACCEPTED) {
                    continue;
                }
                Internship internship = orgInternships.get(app.getInternshipId());
                if (internship == null) {
                    continue;
                }
                String studentEmail = TextUtils.safe(app.getStudentEmail());
                if (studentEmail.isEmpty()) {
                    continue;
                }
                String key = studentEmail.toLowerCase(Locale.ROOT);
                WorkedPartner partner = partners.get(key);
                if (partner == null) {
                    String studentName = resolveStudentName(studentEmail, studentAccounts.get(key));
                    partner = new WorkedPartner(studentEmail, studentName, new ArrayList<>());
                    partners.put(key, partner);
                }
                addUniqueInternship(partner.getInternships(), internship);
            }

            List<WorkedPartner> result = new ArrayList<>(partners.values());
            result.sort(Comparator.comparing(WorkedPartner::getName, String.CASE_INSENSITIVE_ORDER));
            return result;
        } catch (IOException ignored) {
            return new ArrayList<>();
        }
    }

    private static void addUniqueInternship(List<Internship> target, Internship candidate) {
        for (Internship existing : target) {
            if (existing.getInternshipId().equals(candidate.getInternshipId())) {
                return;
            }
        }
        target.add(candidate);
    }

    private static String resolveOrganizationName(
            String orgEmail,
            String internshipOrgName,
            Map<String, Organization> orgAccounts
    ) {
        String name = TextUtils.safe(internshipOrgName);
        if (!name.isEmpty()) {
            return name;
        }
        Organization org = orgAccounts.get(orgEmail.toLowerCase(Locale.ROOT));
        if (org != null && !TextUtils.safe(org.getOrganizationName()).isEmpty()) {
            return org.getOrganizationName().trim();
        }
        try {
            Properties profile = OrganizationProfileStorage.loadProfile(orgEmail);
            String profileName = TextUtils.safe(profile.getProperty("organizationName", ""));
            if (!profileName.isEmpty()) {
                return profileName;
            }
        } catch (IOException ignored) {
            // Fall back to email below.
        }
        return orgEmail;
    }

    private static String resolveStudentName(String studentEmail, Student studentAccount) {
        try {
            Properties profile = StudentProfileStorage.loadProfile(studentEmail);
            String profileName = TextUtils.safe(profile.getProperty("fullName", ""));
            if (!profileName.isEmpty()) {
                return profileName;
            }
        } catch (IOException ignored) {
            // Fall back to account name.
        }
        if (studentAccount != null) {
            String fullName = (TextUtils.safe(studentAccount.getFirstName())
                    + " " + TextUtils.safe(studentAccount.getLastName())).trim();
            if (!fullName.isEmpty()) {
                return fullName;
            }
        }
        return studentEmail;
    }

    private static int findIndex(Properties properties, int count, String reviewId) {
        for (int i = 1; i <= count; i++) {
            if (reviewId.equals(properties.getProperty(PREFIX + i + ".id"))) {
                return i;
            }
        }
        return -1;
    }

    private static void removeAndShift(Properties properties, int count, int removedIndex) {
        String removedPrefix = PREFIX + removedIndex + ".";
        for (String key : new ArrayList<>(properties.stringPropertyNames())) {
            if (key.startsWith(removedPrefix)) {
                properties.remove(key);
            }
        }
        for (int i = removedIndex + 1; i <= count; i++) {
            String oldPrefix = PREFIX + i + ".";
            String newPrefix = PREFIX + (i - 1) + ".";
            for (String key : new ArrayList<>(properties.stringPropertyNames())) {
                if (key.startsWith(oldPrefix)) {
                    properties.setProperty(newPrefix + key.substring(oldPrefix.length()), properties.getProperty(key));
                    properties.remove(key);
                }
            }
        }
        properties.setProperty(COUNT_KEY, String.valueOf(count - 1));
    }

    private static int parseRating(String raw) {
        try {
            return Math.max(1, Math.min(5, Integer.parseInt(raw.trim())));
        } catch (RuntimeException exception) {
            return 5;
        }
    }
}
