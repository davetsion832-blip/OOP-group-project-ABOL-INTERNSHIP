package com.abol.fxml.auth;

import com.abol.common.AlertUtils;
import com.abol.common.AppFonts;
import com.abol.common.ComboBoxUtils;
import com.abol.common.ProfileOptions;
import com.abol.common.SceneNavigator;
import com.abol.common.TextUtils;
import com.abol.common.ValidationUtils;
import com.abol.fxml.student.StudentDashboardController;
import com.abol.model.Student;
import com.abol.storage.StudentProfileStorage;

import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Properties;

import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.control.TextFormatter;
import javafx.scene.input.MouseEvent;
import javafx.stage.Stage;

/**
 * Controller for the student profile setup screen.
 * Mirrors the card layout, options, and validation rules of StudentProfileController.
 */
public class StudentProfileSetupController {

    private static final int BIOGRAPHY_LIMIT = 500;

    @FXML
    private Label heading;

    @FXML
    private Label description;

    @FXML
    private Button backToLoginButton;

    @FXML
    private Label bannerAvatar;

    @FXML
    private Label bannerName;

    @FXML
    private Label bannerSubtitle;

    @FXML
    private Label errorLabel;

    @FXML
    private Label profileDetailsTitle;

    @FXML
    private Label profileDetailsSubtitle;

    @FXML
    private Label skillsSectionTitle;

    @FXML
    private Label skillsSectionSubtitle;

    @FXML
    private Label educationSectionTitle;

    @FXML
    private Label educationSectionSubtitle;

    @FXML
    private Label experienceSectionTitle;

    @FXML
    private Label experienceSectionSubtitle;

    @FXML
    private Label privateInfoSectionTitle;

    @FXML
    private Label privateInfoSectionSubtitle;

    @FXML
    private Label availabilitySectionTitle;

    @FXML
    private Label availabilitySectionSubtitle;

    @FXML
    private Label portfolioSectionTitle;

    @FXML
    private Label portfolioSectionSubtitle;

    @FXML
    private Label fullNameLabel;

    @FXML
    private TextField fullNameField;

    @FXML
    private Label headlineLabel;

    @FXML
    private TextField headlineField;

    @FXML
    private Label emailLabel;

    @FXML
    private TextField emailField;

    @FXML
    private Label biographyLabel;

    @FXML
    private TextArea biographyField;

    @FXML
    private Label biographyCounter;

    @FXML
    private Label skillsLabel;

    @FXML
    private TextField skillsField;

    @FXML
    private Label languagesLabel;

    @FXML
    private TextField languagesField;

    @FXML
    private Label universityLabel;

    @FXML
    private ComboBox<String> universityComboBox;

    @FXML
    private Label fieldOfStudyLabel;

    @FXML
    private ComboBox<String> fieldOfStudyComboBox;

    @FXML
    private Label academicYearLabel;

    @FXML
    private ComboBox<String> academicYearComboBox;

    @FXML
    private Label graduationYearLabel;

    @FXML
    private TextField graduationYearField;

    @FXML
    private Label experienceLabel;

    @FXML
    private TextArea experienceField;

    @FXML
    private Label dateOfBirthLabel;

    @FXML
    private DatePicker dateOfBirthPicker;

    @FXML
    private Label phoneLabel;

    @FXML
    private TextField phoneField;

    @FXML
    private Label addressLabel;

    @FXML
    private TextField addressField;

    @FXML
    private Label availabilityLabel;

    @FXML
    private ComboBox<String> availabilityComboBox;

    @FXML
    private Label hoursPerWeekLabel;

    @FXML
    private TextField hoursPerWeekField;

    @FXML
    private Label portfolioLabel;

    @FXML
    private TextField portfolioField;

    @FXML
    private Label linkedInLabel;

    @FXML
    private TextField linkedInField;

    @FXML
    private Label preferencesSectionTitle;

    @FXML
    private Label preferencesSectionSubtitle;

    @FXML
    private Label preferredLocationLabel;

    @FXML
    private ComboBox<String> preferredLocationComboBox;

    @FXML
    private Label preferredWorkModeLabel;

    @FXML
    private ComboBox<String> preferredWorkModeComboBox;

    @FXML
    private Label preferredCompensationLabel;

    @FXML
    private ComboBox<String> preferredCompensationComboBox;

    @FXML
    private Label preferredTimeCommitmentLabel;

    @FXML
    private ComboBox<String> preferredTimeCommitmentComboBox;

    @FXML
    private Label experienceLevelLabel;

    @FXML
    private ComboBox<String> experienceLevelComboBox;

    @FXML
    private Button saveProfileButton;

    private Stage primaryStage;
    private Student currentStudent;
    private Parent loginRoot;

    @FXML
    public void initialize() {
        AppFonts.loadFonts();

        setupComboBoxes();
        setupInputFilters();
        setupDatePicker();
        setupBiographyCounter();
        applyFonts();

        hideError();
    }

    public void setApplication(Stage stage, Student student) {
        setApplication(stage, student, null);
    }

    public void setApplication(Stage stage, Student student, Parent loginRoot) {
        this.primaryStage = stage;
        this.currentStudent = student;
        this.loginRoot = loginRoot;

        if (currentStudent == null) {
            showError("Unable to load your student account.");
            return;
        }

        populateStudentDetails();
        loadExistingProfile();
        updateBanner();
    }

    private void setupComboBoxes() {
        ProfileOptions.configureSearchableCombo(
                universityComboBox,
                ProfileOptions.UNIVERSITIES,
                "Select or enter your university",
                ""
        );
        ProfileOptions.configureSearchableCombo(
                fieldOfStudyComboBox,
                ProfileOptions.FIELDS_OF_STUDY,
                "Select or enter your field of study",
                ""
        );
        ProfileOptions.configureFixedCombo(
                academicYearComboBox,
                ProfileOptions.ACADEMIC_YEARS,
                "Select your academic year",
                ""
        );
        ProfileOptions.configureFixedCombo(
                availabilityComboBox,
                ProfileOptions.AVAILABILITY_STATUSES,
                "Select your availability",
                ""
        );
        ProfileOptions.configureSearchableCombo(
                preferredLocationComboBox,
                ProfileOptions.CITIES,
                "Select or enter preferred city",
                ""
        );
        ProfileOptions.configureFixedCombo(
                preferredWorkModeComboBox,
                ProfileOptions.WORK_MODES,
                "Select preferred work mode",
                ""
        );
        ProfileOptions.configureFixedCombo(
                preferredCompensationComboBox,
                ProfileOptions.COMPENSATION_TYPES,
                "Select preferred compensation",
                ""
        );
        ProfileOptions.configureFixedCombo(
                preferredTimeCommitmentComboBox,
                ProfileOptions.TIME_COMMITMENTS,
                "Select time commitment",
                ""
        );
        ProfileOptions.configureFixedCombo(
                experienceLevelComboBox,
                ProfileOptions.EXPERIENCE_LEVELS,
                "Select your experience level",
                ""
        );
    }

    private void setupInputFilters() {
        ValidationUtils.applyDigitsOnlyFilter(graduationYearField);
        ValidationUtils.applyDigitsOnlyFilter(hoursPerWeekField);
    }

    private void setupDatePicker() {
        dateOfBirthPicker.setPromptText("dd/MM/yyyy");
        dateOfBirthPicker.setEditable(true);
        dateOfBirthPicker.setOnAction(event -> hideError());
        dateOfBirthPicker.getEditor().addEventHandler(
                MouseEvent.MOUSE_PRESSED,
                event -> Platform.runLater(() -> {
                    if (!dateOfBirthPicker.isShowing()) {
                        dateOfBirthPicker.show();
                    }
                })
        );
    }

    private void setupBiographyCounter() {
        TextFormatter<String> formatter = new TextFormatter<>(change ->
                change.getControlNewText().length() <= BIOGRAPHY_LIMIT ? change : null
        );
        biographyField.setTextFormatter(formatter);
        biographyField.textProperty().addListener((observable, oldValue, newValue) -> {
            int length = newValue == null ? 0 : newValue.length();
            biographyCounter.setText(length + " / " + BIOGRAPHY_LIMIT);
        });
        biographyCounter.setText("0 / " + BIOGRAPHY_LIMIT);
    }

    private void applyFonts() {
        heading.setFont(AppFonts.pageHeading());
        description.setFont(AppFonts.description());
        backToLoginButton.setFont(AppFonts.linkText());

        bannerAvatar.setFont(AppFonts.poppinsBold(18));
        bannerName.setFont(AppFonts.modalHeading());
        bannerSubtitle.setFont(AppFonts.description());

        Label[] sectionTitles = {
                profileDetailsTitle,
                skillsSectionTitle,
                educationSectionTitle,
                experienceSectionTitle,
                privateInfoSectionTitle,
                availabilitySectionTitle,
                preferencesSectionTitle,
                portfolioSectionTitle
        };
        for (Label title : sectionTitles) {
            title.setFont(AppFonts.sectionHeading());
        }

        Label[] sectionSubtitles = {
                profileDetailsSubtitle,
                skillsSectionSubtitle,
                educationSectionSubtitle,
                experienceSectionSubtitle,
                privateInfoSectionSubtitle,
                availabilitySectionSubtitle,
                preferencesSectionSubtitle,
                portfolioSectionSubtitle
        };
        for (Label subtitle : sectionSubtitles) {
            subtitle.setFont(AppFonts.description());
        }

        Label[] labels = {
                fullNameLabel,
                headlineLabel,
                emailLabel,
                biographyLabel,
                skillsLabel,
                languagesLabel,
                universityLabel,
                fieldOfStudyLabel,
                academicYearLabel,
                graduationYearLabel,
                experienceLabel,
                dateOfBirthLabel,
                phoneLabel,
                addressLabel,
                availabilityLabel,
                hoursPerWeekLabel,
                preferredLocationLabel,
                preferredWorkModeLabel,
                preferredCompensationLabel,
                preferredTimeCommitmentLabel,
                experienceLevelLabel,
                portfolioLabel,
                linkedInLabel
        };
        for (Label label : labels) {
            label.setFont(AppFonts.fieldLabel());
        }

        TextField[] textFields = {
                fullNameField,
                headlineField,
                emailField,
                skillsField,
                languagesField,
                graduationYearField,
                phoneField,
                addressField,
                hoursPerWeekField,
                portfolioField,
                linkedInField,
                universityComboBox.getEditor(),
                fieldOfStudyComboBox.getEditor(),
                preferredLocationComboBox.getEditor(),
                dateOfBirthPicker.getEditor()
        };
        for (TextField field : textFields) {
            field.setFont(AppFonts.inputText());
        }

        biographyField.setFont(AppFonts.inputText());
        experienceField.setFont(AppFonts.inputText());
        biographyCounter.setFont(AppFonts.chipText());
        errorLabel.setFont(AppFonts.metaStrong());
        saveProfileButton.setFont(AppFonts.buttonText());
    }

    private void populateStudentDetails() {
        String fullName = TextUtils.safe(
                currentStudent.getFirstName() + " " + currentStudent.getLastName()
        );
        fullNameField.setText(fullName);
        emailField.setText(TextUtils.safe(currentStudent.getEmail()));
        ComboBoxUtils.setValue(universityComboBox, currentStudent.getUniversity());
        ComboBoxUtils.setValue(fieldOfStudyComboBox, currentStudent.getFieldOfStudy());
    }

    private void updateBanner() {
        String name = TextUtils.safeOrFallback(fullNameField.getText(), "Student");
        String headline = TextUtils.safe(headlineField.getText());
        String university = ComboBoxUtils.getText(universityComboBox);
        String email = TextUtils.safe(emailField.getText());

        bannerAvatar.setText(TextUtils.extractInitials(name, "ST"));
        bannerName.setText(name);
        if (!headline.isEmpty()) {
            bannerSubtitle.setText(headline);
        } else if (!university.isEmpty()) {
            bannerSubtitle.setText(university);
        } else {
            bannerSubtitle.setText(email.isEmpty() ? "Complete your details to get started." : email);
        }
    }

    private void loadExistingProfile() {
        try {
            String email = currentStudent.getEmail();
            if (!StudentProfileStorage.profileExists(email)) {
                return;
            }
            Properties profile = StudentProfileStorage.loadProfile(email);

            fullNameField.setText(profile.getProperty("fullName", fullNameField.getText()));
            headlineField.setText(profile.getProperty("headline", ""));
            biographyField.setText(profile.getProperty("biography", ""));
            skillsField.setText(profile.getProperty("skills", ""));
            languagesField.setText(profile.getProperty("languages", ""));

            String savedUniversity = ProfileOptions.normalizeOption(
                    ProfileOptions.UNIVERSITIES,
                    profile.getProperty("university", "")
            );
            if (!savedUniversity.isEmpty()) {
                ComboBoxUtils.setValue(universityComboBox, savedUniversity);
            }

            String savedField = ProfileOptions.normalizeOption(
                    ProfileOptions.FIELDS_OF_STUDY,
                    profile.getProperty("fieldOfStudy", "")
            );
            if (!savedField.isEmpty()) {
                ComboBoxUtils.setValue(fieldOfStudyComboBox, savedField);
            }

            setFixedComboValue(
                    academicYearComboBox,
                    ProfileOptions.ACADEMIC_YEARS,
                    profile.getProperty("academicYear", "")
            );
            graduationYearField.setText(profile.getProperty("graduationYear", ""));
            experienceField.setText(profile.getProperty("experience", ""));

            String dateOfBirth = profile.getProperty("dateOfBirth", "");
            if (!dateOfBirth.isBlank()) {
                try {
                    dateOfBirthPicker.setValue(LocalDate.parse(dateOfBirth));
                } catch (DateTimeParseException ignored) {
                    dateOfBirthPicker.setValue(null);
                }
            }

            phoneField.setText(profile.getProperty("phoneNumber", ""));
            addressField.setText(profile.getProperty("address", ""));
            setFixedComboValue(
                    availabilityComboBox,
                    ProfileOptions.AVAILABILITY_STATUSES,
                    profile.getProperty("availabilityStatus", "")
            );
            hoursPerWeekField.setText(profile.getProperty("hoursPerWeek", ""));

            String savedPrefLoc = ProfileOptions.normalizeOption(
                    ProfileOptions.CITIES,
                    profile.getProperty("preferredLocation", "")
            );
            if (!savedPrefLoc.isEmpty()) {
                ComboBoxUtils.setValue(preferredLocationComboBox, savedPrefLoc);
            }
            setFixedComboValue(
                    preferredWorkModeComboBox,
                    ProfileOptions.WORK_MODES,
                    profile.getProperty("preferredWorkMode", "")
            );
            setFixedComboValue(
                    preferredCompensationComboBox,
                    ProfileOptions.COMPENSATION_TYPES,
                    profile.getProperty("preferredCompensation", "")
            );
            setFixedComboValue(
                    preferredTimeCommitmentComboBox,
                    ProfileOptions.TIME_COMMITMENTS,
                    profile.getProperty("preferredTimeCommitment", "")
            );
            setFixedComboValue(
                    experienceLevelComboBox,
                    ProfileOptions.EXPERIENCE_LEVELS,
                    profile.getProperty("experienceLevel", "")
            );

            portfolioField.setText(profile.getProperty("portfolioUrl", ""));
            linkedInField.setText(profile.getProperty("linkedInUrl", ""));
            hideError();
        } catch (IOException exception) {
            showError("Unable to load your saved profile.");
            exception.printStackTrace();
        }
    }

    private void setFixedComboValue(
            ComboBox<String> comboBox,
            java.util.List<String> options,
            String rawValue
    ) {
        String normalized = ProfileOptions.normalizeOption(options, rawValue);
        if (normalized.isEmpty()) {
            return;
        }
        if (!comboBox.getItems().contains(normalized)) {
            comboBox.getItems().add(normalized);
        }
        comboBox.setValue(normalized);
    }

    @FXML
    private void backToLogin() {
        try {
            if (loginRoot != null) {
                SceneNavigator.setRoot(primaryStage, loginRoot, "ABOL - Login");
                return;
            }
            SceneNavigator.LoadedView view = SceneNavigator.load(SceneNavigator.LOGIN_FXML);
            LoginController controller = view.getController();
            controller.setApplication(primaryStage, view.getRoot());
            SceneNavigator.setRoot(primaryStage, view.getRoot(), "ABOL - Login");
        } catch (IOException exception) {
            showError("Unable to return to the login screen.");
            exception.printStackTrace();
        }
    }

    @FXML
    private void saveProfile() {
        hideError();

        if (currentStudent == null) {
            showError("Your student account could not be found.");
            return;
        }
        if (!validateProfile()) {
            return;
        }

        Map<String, String> profileData = new LinkedHashMap<>();
        profileData.put("fullName", fullNameField.getText().trim());
        profileData.put("headline", headlineField.getText().trim());
        profileData.put("biography", biographyField.getText().trim());
        profileData.put("skills", ComboBoxUtils.formatCommaSeparated(skillsField.getText()));
        profileData.put("languages", ComboBoxUtils.formatCommaSeparated(languagesField.getText()));
        profileData.put("university", ComboBoxUtils.getText(universityComboBox));
        profileData.put("fieldOfStudy", ComboBoxUtils.getText(fieldOfStudyComboBox));
        profileData.put("academicYear", ComboBoxUtils.getText(academicYearComboBox));
        profileData.put("graduationYear", graduationYearField.getText().trim());
        profileData.put("experience", experienceField.getText().trim());
        profileData.put(
                "dateOfBirth",
                dateOfBirthPicker.getValue() == null ? "" : dateOfBirthPicker.getValue().toString()
        );
        profileData.put("phoneNumber", phoneField.getText().trim());
        profileData.put("address", addressField.getText().trim());
        profileData.put("availabilityStatus", ComboBoxUtils.getText(availabilityComboBox));
        profileData.put("hoursPerWeek", hoursPerWeekField.getText().trim());
        profileData.put("preferredLocation", ComboBoxUtils.getText(preferredLocationComboBox));
        profileData.put("preferredWorkMode", ComboBoxUtils.getText(preferredWorkModeComboBox));
        profileData.put("preferredCompensation", ComboBoxUtils.getText(preferredCompensationComboBox));
        profileData.put("preferredTimeCommitment", ComboBoxUtils.getText(preferredTimeCommitmentComboBox));
        profileData.put("experienceLevel", ComboBoxUtils.getText(experienceLevelComboBox));
        profileData.put("portfolioUrl", portfolioField.getText().trim());
        profileData.put("linkedInUrl", linkedInField.getText().trim());

        try {
            StudentProfileStorage.saveProfile(currentStudent.getEmail(), profileData);
            AlertUtils.showInfo(
                    "Profile Saved",
                    "Your Student Profile Has Been Saved",
                    "Your student profile has been saved successfully."
            );

            SceneNavigator.LoadedView view = SceneNavigator.load(SceneNavigator.STUDENT_DASHBOARD_FXML);
            StudentDashboardController controller = view.getController();
            controller.setApplication(primaryStage, currentStudent);
            SceneNavigator.setRoot(primaryStage, view.getRoot(), "ABOL - Student Dashboard");
        } catch (IOException exception) {
            showError("Unable to save your profile or open the dashboard.");
            exception.printStackTrace();
        }
    }

    private boolean validateProfile() {
        String fullName = fullNameField.getText().trim();
        if (fullName.isEmpty()) {
            return fail("Please enter your full name.", fullNameField);
        }
        if (!ValidationUtils.isValidName(fullName)) {
            return fail("Please enter a valid full name.", fullNameField);
        }
        if (headlineField.getText().trim().isEmpty()) {
            return fail("Please enter your professional headline.", headlineField);
        }

        String university = ComboBoxUtils.getText(universityComboBox);
        if (university.isEmpty()) {
            return fail("Please select or enter your university.", universityComboBox);
        }
        if (university.length() < 2 || university.length() > 150) {
            return fail("University name must be between 2 and 150 characters.", universityComboBox);
        }

        String fieldOfStudy = ComboBoxUtils.getText(fieldOfStudyComboBox);
        if (fieldOfStudy.isEmpty()) {
            return fail("Please select or enter your field of study.", fieldOfStudyComboBox);
        }
        if (fieldOfStudy.length() < 2 || fieldOfStudy.length() > 100) {
            return fail("Field of study must be between 2 and 100 characters.", fieldOfStudyComboBox);
        }

        if (ComboBoxUtils.getText(academicYearComboBox).isEmpty()) {
            return fail("Please select your academic year.", academicYearComboBox);
        }

        String yearError = ValidationUtils.validateOptionalYear(graduationYearField.getText(), "graduation year");
        if (yearError != null) {
            return fail(yearError, graduationYearField);
        }

        if (dateOfBirthPicker.getValue() != null && dateOfBirthPicker.getValue().isAfter(LocalDate.now())) {
            return fail("Date of birth cannot be in the future.", dateOfBirthPicker);
        }

        String phoneError = ValidationUtils.validateOptionalPhone(phoneField.getText());
        if (phoneError != null) {
            return fail(phoneError, phoneField);
        }

        String hoursError = ValidationUtils.validateHoursPerWeek(hoursPerWeekField.getText());
        if (hoursError != null) {
            return fail(hoursError, hoursPerWeekField);
        }

        String portfolioError = ValidationUtils.validateOptionalWebsite(portfolioField.getText(), "portfolio URL");
        if (portfolioError != null) {
            return fail(portfolioError, portfolioField);
        }

        String linkedInError = ValidationUtils.validateOptionalWebsite(linkedInField.getText(), "LinkedIn URL");
        if (linkedInError != null) {
            return fail(linkedInError, linkedInField);
        }

        return true;
    }

    private boolean fail(String message, javafx.scene.control.Control control) {
        showError(message);
        if (control != null) {
            control.requestFocus();
        }
        return false;
    }

    private void showError(String message) {
        errorLabel.setText(message);
        errorLabel.setManaged(true);
        errorLabel.setVisible(true);
    }

    private void hideError() {
        errorLabel.setText("");
        errorLabel.setManaged(false);
        errorLabel.setVisible(false);
    }
}
