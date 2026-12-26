package com.abol.common;

import java.util.List;

import javafx.scene.control.ComboBox;

/**
 * Canonical dropdown option lists shared across signup, profile setup,
 * and dashboard profile pages so every form offers identical choices.
 */
public final class ProfileOptions {

    public static final List<String> UNIVERSITIES = List.of(
            "Addis Ababa University",
            "Adama Science and Technology University",
            "Bahir Dar University",
            "Hawassa University",
            "Jimma University",
            "Mekelle University",
            "University of Gondar",
            "Haramaya University",
            "Debre Markos University",
            "Dire Dawa University"
    );

    public static final List<String> FIELDS_OF_STUDY = List.of(
            "Computer Science",
            "Information Technology",
            "Software Engineering",
            "Information Systems",
            "Computer Engineering",
            "Electrical Engineering",
            "Mechanical Engineering",
            "Civil Engineering",
            "Business Administration",
            "Accounting and Finance",
            "Economics",
            "Law",
            "Medicine",
            "Nursing",
            "Public Health",
            "Architecture"
    );

    public static final List<String> ACADEMIC_YEARS = List.of(
            "1st Year",
            "2nd Year",
            "3rd Year",
            "4th Year",
            "5th Year",
            "6th Year",
            "Graduate"
    );

    public static final List<String> AVAILABILITY_STATUSES = List.of(
            "Available",
            "Currently Unavailable",
            "Open To Opportunities"
    );

    public static final List<String> INDUSTRIES = List.of(
            "Information Technology",
            "Education",
            "Healthcare",
            "Finance",
            "Engineering",
            "Manufacturing",
            "Agriculture",
            "Construction",
            "Telecommunications",
            "Media and Communication",
            "Hospitality"
    );

    public static final List<String> ORGANIZATION_SIZES = List.of(
            "1-10 Employees",
            "11-50 Employees",
            "51-200 Employees",
            "201-500 Employees",
            "501-1000 Employees",
            "1000+ Employees"
    );

    public static final List<String> INTERNSHIP_DURATIONS = List.of(
            "Less Than 1 Month",
            "1-3 Months",
            "3-6 Months",
            "6-12 Months",
            "More Than 1 Year",
            "Flexible"
    );

    public static final List<String> WORK_MODES = List.of(
            "On-Site",
            "Remote",
            "Hybrid"
    );

    public static final List<String> COMPENSATION_TYPES = List.of(
            "Paid",
            "Unpaid",
            "Stipend Provided",
            "Other Benefits",
            "To Be Discussed"
    );

    public static final List<String> TIME_COMMITMENTS = List.of(
            "Full-Time",
            "Part-Time",
            "Flexible"
    );

    public static final List<String> EXPERIENCE_LEVELS = List.of(
            "No Experience",
            "Beginner",
            "Intermediate",
            "Advanced"
    );

    public static final List<String> CITIES = List.of(
            "Addis Ababa",
            "Adama",
            "Hawassa",
            "Bahir Dar",
            "Mekelle",
            "Dire Dawa",
            "Jimma",
            "Gondar",
            "Remote"
    );

    private ProfileOptions() {
    }

    /**
     * Maps known legacy casing/label variants to their canonical option value.
     */
    public static String normalizeOption(List<String> options, String rawValue) {
        String clean = TextUtils.safe(rawValue);
        if (clean.isEmpty()) {
            return "";
        }
        for (String option : options) {
            if (option.equalsIgnoreCase(clean)) {
                return option;
            }
        }
        if (options == ORGANIZATION_SIZES && "500+ Employees".equalsIgnoreCase(clean)) {
            return "501-1000 Employees";
        }
        if (options == COMPENSATION_TYPES && "Stipend".equalsIgnoreCase(clean)) {
            return "Stipend Provided";
        }
        return clean;
    }

    /**
     * Populates a fixed-choice ComboBox with canonical options and applies standard styling.
     */
    public static void configureFixedCombo(
            ComboBox<String> comboBox,
            List<String> options,
            String promptText,
            String initialValue
    ) {
        if (comboBox == null) {
            return;
        }
        comboBox.getItems().setAll(options);
        comboBox.setEditable(false);
        comboBox.setPromptText(promptText);
        String normalized = normalizeOption(options, initialValue);
        if (!normalized.isEmpty()) {
            if (!comboBox.getItems().contains(normalized)) {
                comboBox.getItems().add(normalized);
            }
            comboBox.setValue(normalized);
        } else {
            comboBox.setValue(null);
        }
        ComboBoxUtils.applyStandardStyle(comboBox, 13);
    }

    /**
     * Populates a searchable editable ComboBox with canonical options and applies standard styling.
     */
    public static void configureSearchableCombo(
            ComboBox<String> comboBox,
            List<String> options,
            String promptText,
            String initialValue
    ) {
        if (comboBox == null) {
            return;
        }
        comboBox.getItems().setAll(options);
        comboBox.setPromptText(promptText);
        if (comboBox.getEditor() != null) {
            comboBox.getEditor().setPromptText(promptText);
        }
        ComboBoxUtils.enableFiltering(comboBox);
        ComboBoxUtils.applyStandardStyle(comboBox, 13);
        String normalized = normalizeOption(options, initialValue);
        if (!normalized.isEmpty()) {
            ComboBoxUtils.setValue(comboBox, normalized);
        }
    }
}
