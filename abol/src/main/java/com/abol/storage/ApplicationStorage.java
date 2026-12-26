package com.abol.storage;


import com.abol.common.PropertiesStorageUtils;
import com.abol.model.Application;
import com.abol.model.ApplicationStatus;
import com.abol.model.Internship;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Properties;
import java.util.UUID;


// ========================================
// 2. APPLICATION STORAGE
// ========================================

public class ApplicationStorage {

    // Storage File
    private static final String FILE_PATH =
            "data/applications/applications.properties";


    // ========================================
    // 3. GENERATE APPLICATION ID
    // ========================================

    public static String generateApplicationId() {

        return UUID.randomUUID().toString();
    }


    // ========================================
    // 4. LOAD PROPERTIES
    // ========================================

    private static Properties loadProperties() throws IOException {
        return PropertiesStorageUtils.load(new File(FILE_PATH));
    }

    private static void saveProperties(Properties properties) throws IOException {
        PropertiesStorageUtils.save(
                new File(FILE_PATH),
                properties,
                "ABOL Application Information"
        );
    }


    // ========================================
    // 6. SAVE APPLICATION
    // ========================================

    public static void saveApplication(Application application)
            throws IOException {

        Properties properties = loadProperties();

        int count = Integer.parseInt(
                properties.getProperty("application.count", "0")
        );

        int recordNumber = -1;

        // Check Whether The Application Already Exists
        for (int i = 1; i <= count; i++) {

            String existingId = properties.getProperty(
                    "application." + i + ".id"
            );

            if (application.getApplicationId().equals(existingId)) {
                recordNumber = i;
                break;
            }
        }

        // Create A New Record If It Does Not Exist
        if (recordNumber == -1) {

            recordNumber = ++count;

            properties.setProperty(
                    "application.count",
                    String.valueOf(count)
            );
        }

        String prefix = "application." + recordNumber + ".";

        properties.setProperty(
                prefix + "id",
                application.getApplicationId()
        );

        properties.setProperty(
                prefix + "internshipId",
                application.getInternshipId()
        );

        properties.setProperty(
                prefix + "studentEmail",
                application.getStudentEmail()
        );

        properties.setProperty(
                prefix + "coverLetter",
                PropertiesStorageUtils.value(application.getCoverLetter())
        );

        properties.setProperty(
                prefix + "cvPath",
                PropertiesStorageUtils.value(application.getCvPath())
        );

        properties.setProperty(
                prefix + "applicationDate",
                PropertiesStorageUtils.dateValue(application.getApplicationDate())
        );

        properties.setProperty(
                prefix + "status",
                application.getStatus().name()
        );

        properties.setProperty(
                prefix + "feedback",
                PropertiesStorageUtils.value(application.getFeedback())
        );

        saveProperties(properties);
    }


    // ========================================
    // 7. LOAD ALL APPLICATIONS
    // ========================================

    public static List<Application> loadApplications()
            throws IOException {

        Properties properties = loadProperties();

        List<Application> applications = new ArrayList<>();

        int count = Integer.parseInt(
                properties.getProperty("application.count", "0")
        );

        for (int i = 1; i <= count; i++) {

            String prefix = "application." + i + ".";

            String id = properties.getProperty(prefix + "id");

            if (id == null) {
                continue;
            }

            Application application = new Application(
                    id,
                    properties.getProperty(prefix + "internshipId", ""),
                    properties.getProperty(prefix + "studentEmail", ""),
                    properties.getProperty(prefix + "coverLetter", ""),
                    properties.getProperty(prefix + "cvPath", ""),
                    PropertiesStorageUtils.parseDate(
                            properties.getProperty(prefix + "applicationDate")
                    ),
                    ApplicationStatus.valueOf(
                            properties.getProperty(prefix + "status", "NEW")
                    ),
                    properties.getProperty(prefix + "feedback", "")
            );

            applications.add(application);
        }

        return applications;
    }


    // ========================================
    // 8. LOAD APPLICATION BY ID
    // ========================================

    public static Application loadApplication(String applicationId)
            throws IOException {

        for (Application application : loadApplications()) {

            if (application.getApplicationId().equals(applicationId)) {
                return application;
            }
        }

        return null;
    }


    // ========================================
    // 9. LOAD APPLICATIONS BY STUDENT
    // ========================================

    public static List<Application> loadApplicationsByStudent(
            String studentEmail) throws IOException {

        List<Application> result = new ArrayList<>();

        for (Application application : loadApplications()) {

            if (application.getStudentEmail()
                    .equalsIgnoreCase(studentEmail)) {

                result.add(application);
            }
        }

        return result;
    }


    // ========================================
    // 10. LOAD APPLICATIONS BY INTERNSHIP
    // ========================================

    public static List<Application> loadApplicationsByInternship(
            String internshipId) throws IOException {

        List<Application> result = new ArrayList<>();

        for (Application application : loadApplications()) {

            if (application.getInternshipId().equals(internshipId)) {

                result.add(application);
            }
        }

        return result;
    }


    // ========================================
    // 11. LOAD ORGANIZATION APPLICATIONS
    // ========================================

    public static List<Application> loadApplicationsByOrganization(
            String organizationEmail) throws IOException {

        List<Application> result = new ArrayList<>();

        List<Internship> internships =
                InternshipStorage.loadInternshipsByOrganization(
                        organizationEmail
                );

        for (Internship internship : internships) {

            result.addAll(
                    loadApplicationsByInternship(
                            internship.getInternshipId()
                    )
            );
        }

        return result;
    }


    // ========================================
    // 12. UPDATE APPLICATION STATUS
    // ========================================

    public static void updateApplicationStatus(
            String applicationId,
            ApplicationStatus newStatus) throws IOException {

        Application application = loadApplication(applicationId);

        if (application == null) {
            return;
        }

        application.setStatus(newStatus);

        saveApplication(application);
    }


}

