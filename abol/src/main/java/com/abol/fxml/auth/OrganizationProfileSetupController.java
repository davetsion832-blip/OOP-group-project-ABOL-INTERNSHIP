package com.abol.fxml.auth;

import com.abol.common.AlertUtils;
import com.abol.common.AppFonts;
import com.abol.common.ComboBoxUtils;
import com.abol.common.ProfileOptions;
import com.abol.common.SceneNavigator;
import com.abol.common.TextUtils;
import com.abol.common.ValidationUtils;
import com.abol.fxml.organization.OrganizationDashboardController;
import com.abol.model.Organization;
import com.abol.storage.OrganizationProfileStorage;

import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Properties;

import javafx.fxml.FXML;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Control;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.control.TextFormatter;
import javafx.stage.Stage;

/**
 * Controller for the organization profile setup screen.
 * Mirrors the card layout, options, and validation rules of OrganizationProfileController.
 */
public class OrganizationProfileSetupController {

    private static final int DESCRIPTION_LIMIT = 1000;

    @FXML
    private Label headingLabel;

    @FXML
    private Label descriptionLabel;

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
    private Label aboutSectionTitle;

    @FXML
    private Label aboutSectionSubtitle;

    @FXML
    private Label contactSectionTitle;

    @FXML
    private Label contactSectionSubtitle;

    @FXML
    private Label internshipSectionTitle;

    @FXML
    private Label internshipSectionSubtitle;

    @FXML
    private Label organizationNameLabel;

    @FXML
    private TextField organizationNameField;

    @FXML
    private Label industryLabel;

    @FXML
    private ComboBox<String> industryComboBox;

    @FXML
    private Label headlineLabel;

    @FXML
    private TextField headlineField;

    @FXML
    private Label organizationSizeLabel;

    @FXML
    private ComboBox<String> organizationSizeComboBox;

    @FXML
    private Label emailLabel;

    @FXML
    private TextField emailField;

    @FXML
    private Label descriptionLabelField;

    @FXML
    private TextArea descriptionArea;

    @FXML
    private Label descriptionCounter;

    @FXML
    private Label firstNameLabel;

    @FXML
    private TextField firstNameField;

    @FXML
    private Label lastNameLabel;

    @FXML
    private TextField lastNameField;

    @FXML
    private Label phoneLabel;

    @FXML
    private TextField phoneField;

    @FXML
    private Label addressLabel;

    @FXML
    private TextField addressField;

    @FXML
    private Label websiteLabel;

    @FXML
    private TextField websiteField;

    @FXML
    private Label linkedInLabel;

    @FXML
    private TextField linkedInField;

    @FXML
    private Label otherOnlineLabel;

    @FXML
    private TextField otherOnlineField;

    @FXML
    private Label internshipAreasLabel;

    @FXML
    private TextField internshipAreasField;

    @FXML
    private Label preferredFieldsLabel;

    @FXML
    private TextField preferredFieldsField;

    @FXML
    private Label requiredSkillsLabel;

    @FXML
    private TextField requiredSkillsField;

    @FXML
    private Label academicLevelsLabel;

    @FXML
    private TextField academicLevelsField;

    @FXML
    private Label workModeLabel;

    @FXML
    private ComboBox<String> workModeComboBox;

    @FXML
    private Label compensationLabel;

    @FXML
    private ComboBox<String> compensationComboBox;

    @FXML
    private Label durationLabel;

    @FXML
    private ComboBox<String> durationComboBox;

    @FXML
    private Label workingHoursLabel;

    @FXML
    private TextField workingHoursField;

    @FXML
    private Label positionsLabel;

    @FXML
    private TextField positionsField;

    @FXML
    private Label benefitsLabel;

    @FXML
    private TextField benefitsField;

    @FXML
    private Label languagesLabel;

    @FXML
    private TextField languagesField;

    @FXML
    private Button saveProfileButton;

    private Stage primaryStage;
    private Parent loginRoot;
    private Organization currentOrganization;

    @FXML
    public void initialize() {
        AppFonts.loadFonts();

        setupComboBoxes();
        ValidationUtils.applyDigitsOnlyFilter(positionsField);
        setupDescriptionCounter();
        applyFonts();

        hideError();
    }

    public void setApplication(Stage stage, Organization organization, Parent loginRoot) {
        this.primaryStage = stage;
        this.currentOrganization = organization;
        this.loginRoot = loginRoot;

        if (currentOrganization == null) {
            showError("Organization information could not be loaded.");
            return;
        }

        populateOrganizationDetails();
        loadExistingProfile();
        updateBanner();
    }

    private void setupComboBoxes() {
        ProfileOptions.configureSearchableCombo(
                industryComboBox,
                ProfileOptions.INDUSTRIES,
                "Select or enter your industry",
                ""
        );
        ProfileOptions.configureFixedCombo(
                organizationSizeComboBox,
                ProfileOptions.ORGANIZATION_SIZES,
                "Select organization size",
                ""
        );
        ProfileOptions.configureFixedCombo(
                durationComboBox,
                ProfileOptions.INTERNSHIP_DURATIONS,
                "Select internship duration",
                ""
        );
        ProfileOptions.configureFixedCombo(
                workModeComboBox,
                ProfileOptions.WORK_MODES,
                "Select work mode",
                ""
        );
        ProfileOptions.configureFixedCombo(
                compensationComboBox,
                ProfileOptions.COMPENSATION_TYPES,
                "Select compensation type",
                ""
        );
    }

    private void setupDescriptionCounter() {
        TextFormatter<String> formatter = new TextFormatter<>(change ->
                change.getControlNewText().length() <= DESCRIPTION_LIMIT ? change : null
        );
        descriptionArea.setTextFormatter(formatter);
        descriptionArea.textProperty().addListener((observable, oldValue, newValue) -> {
            int length = newValue == null ? 0 : newValue.length();
            descriptionCounter.setText(length + " / " + DESCRIPTION_LIMIT);
        });
        descriptionCounter.setText("0 / " + DESCRIPTION_LIMIT);
    }

    private void applyFonts() {
        headingLabel.setFont(AppFonts.pageHeading());
        descriptionLabel.setFont(AppFonts.description());
        backToLoginButton.setFont(AppFonts.linkText());

        bannerAvatar.setFont(AppFonts.poppinsBold(18));
        bannerName.setFont(AppFonts.modalHeading());
        bannerSubtitle.setFont(AppFonts.description());

        Label[] sectionTitles = {
                aboutSectionTitle,
                contactSectionTitle,
                internshipSectionTitle
        };
        for (Label title : sectionTitles) {
            title.setFont(AppFonts.sectionHeading());
        }

        Label[] sectionSubtitles = {
                aboutSectionSubtitle,
                contactSectionSubtitle,
                internshipSectionSubtitle
        };
        for (Label subtitle : sectionSubtitles) {
            subtitle.setFont(AppFonts.description());
        }

        Label[] labels = {
                organizationNameLabel,
                industryLabel,
                headlineLabel,
                organizationSizeLabel,
                emailLabel,
                descriptionLabelField,
                firstNameLabel,
                lastNameLabel,
                phoneLabel,
                addressLabel,
                websiteLabel,
                linkedInLabel,
                otherOnlineLabel,
                internshipAreasLabel,
                preferredFieldsLabel,
                requiredSkillsLabel,
                academicLevelsLabel,
                workModeLabel,
                compensationLabel,
                durationLabel,
                workingHoursLabel,
                positionsLabel,
                benefitsLabel,
                languagesLabel
        };
        for (Label label : labels) {
            label.setFont(AppFonts.fieldLabel());
        }

        TextField[] textFields = {
                organizationNameField,
                headlineField,
                emailField,
                firstNameField,
                lastNameField,
                phoneField,
                addressField,
                websiteField,
                linkedInField,
                otherOnlineField,
                internshipAreasField,
                preferredFieldsField,
                requiredSkillsField,
                academicLevelsField,
                workingHoursField,
                positionsField,
                benefitsField,
                languagesField,
                industryComboBox.getEditor()
        };
        for (TextField field : textFields) {
            field.setFont(AppFonts.inputText());
        }

        descriptionArea.setFont(AppFonts.inputText());
        descriptionCounter.setFont(AppFonts.chipText());
        errorLabel.setFont(AppFonts.metaStrong());
        saveProfileButton.setFont(AppFonts.buttonText());
    }

    private void populateOrganizationDetails() {
        organizationNameField.setText(TextUtils.safe(currentOrganization.getOrganizationName()));
        firstNameField.setText(TextUtils.safe(currentOrganization.getFirstName()));
        lastNameField.setText(TextUtils.safe(currentOrganization.getLastName()));
        emailField.setText(TextUtils.safe(currentOrganization.getEmail()));
        phoneField.setText(TextUtils.safe(currentOrganization.getPhone()));
        websiteField.setText(TextUtils.safe(currentOrganization.getWebsite()));
        emailField.setEditable(false);
    }

    private void updateBanner() {
        String name = TextUtils.safeOrFallback(organizationNameField.getText(), "Organization");
        String headline = TextUtils.safe(headlineField.getText());
        String industry = ComboBoxUtils.getText(industryComboBox);
        String email = TextUtils.safe(emailField.getText());

        bannerAvatar.setText(TextUtils.extractInitials(name, "OR"));
        bannerName.setText(name);
        if (!headline.isEmpty()) {
            bannerSubtitle.setText(headline);
        } else if (!industry.isEmpty()) {
            bannerSubtitle.setText(industry);
        } else {
            bannerSubtitle.setText(email.isEmpty() ? "Complete your organization details to get started." : email);
        }
    }

    private void loadExistingProfile() {
        try {
            Properties profile = OrganizationProfileStorage.loadProfile(currentOrganization.getEmail());
            if (profile.isEmpty()) {
                return;
            }

            organizationNameField.setText(profile.getProperty("organizationName", organizationNameField.getText()));
            String savedIndustry = ProfileOptions.normalizeOption(
                    ProfileOptions.INDUSTRIES,
                    profile.getProperty("industry", "")
            );
            if (!savedIndustry.isEmpty()) {
                ComboBoxUtils.setValue(industryComboBox, savedIndustry);
            }
            setFixedComboValue(
                    organizationSizeComboBox,
                    ProfileOptions.ORGANIZATION_SIZES,
                    profile.getProperty("organizationSize", "")
            );
            headlineField.setText(profile.getProperty("headline", ""));
            descriptionArea.setText(profile.getProperty("description", ""));

            firstNameField.setText(profile.getProperty("firstName", firstNameField.getText()));
            lastNameField.setText(profile.getProperty("lastName", lastNameField.getText()));
            phoneField.setText(profile.getProperty("phone", phoneField.getText()));
            websiteField.setText(profile.getProperty("website", websiteField.getText()));
            addressField.setText(profile.getProperty("address", ""));
            linkedInField.setText(profile.getProperty("linkedIn", ""));
            otherOnlineField.setText(profile.getProperty("otherOnline", ""));

            internshipAreasField.setText(profile.getProperty("internshipAreas", ""));
            preferredFieldsField.setText(profile.getProperty("preferredFields", ""));
            requiredSkillsField.setText(profile.getProperty("requiredSkills", ""));
            academicLevelsField.setText(profile.getProperty("academicLevels", ""));
            setFixedComboValue(
                    workModeComboBox,
                    ProfileOptions.WORK_MODES,
                    profile.getProperty("workMode", "")
            );
            setFixedComboValue(
                    compensationComboBox,
                    ProfileOptions.COMPENSATION_TYPES,
                    profile.getProperty("compensation", "")
            );
            setFixedComboValue(
                    durationComboBox,
                    ProfileOptions.INTERNSHIP_DURATIONS,
                    profile.getProperty("duration", "")
            );
            workingHoursField.setText(profile.getProperty("workingHours", ""));
            positionsField.setText(profile.getProperty("positions", ""));
            benefitsField.setText(profile.getProperty("benefits", ""));
            languagesField.setText(profile.getProperty("languages", ""));

            hideError();
        } catch (IOException exception) {
            showError("Could not load your existing organization profile.");
            exception.printStackTrace();
        }
    }

    private void setFixedComboValue(
            ComboBox<String> comboBox,
            List<String> options,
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

        if (currentOrganization == null) {
            showError("Organization information could not be loaded.");
            return;
        }
        if (!validateProfile()) {
            return;
        }

        Map<String, String> profileData = new LinkedHashMap<>();
        profileData.put("organizationName", organizationNameField.getText().trim());
        profileData.put("industry", ComboBoxUtils.getText(industryComboBox));
        profileData.put("organizationSize", ComboBoxUtils.getText(organizationSizeComboBox));
        profileData.put("headline", headlineField.getText().trim());
        profileData.put("description", descriptionArea.getText().trim());

        profileData.put("firstName", firstNameField.getText().trim());
        profileData.put("lastName", lastNameField.getText().trim());
        profileData.put("phone", phoneField.getText().trim());
        profileData.put("website", websiteField.getText().trim());
        profileData.put("address", addressField.getText().trim());
        profileData.put("linkedIn", linkedInField.getText().trim());
        profileData.put("otherOnline", otherOnlineField.getText().trim());

        profileData.put("internshipAreas", ComboBoxUtils.formatCommaSeparated(internshipAreasField.getText()));
        profileData.put("preferredFields", ComboBoxUtils.formatCommaSeparated(preferredFieldsField.getText()));
        profileData.put("positions", positionsField.getText().trim());
        profileData.put("duration", ComboBoxUtils.getText(durationComboBox));
        profileData.put("requiredSkills", ComboBoxUtils.formatCommaSeparated(requiredSkillsField.getText()));
        profileData.put("academicLevels", ComboBoxUtils.formatCommaSeparated(academicLevelsField.getText()));
        profileData.put("languages", ComboBoxUtils.formatCommaSeparated(languagesField.getText()));
        profileData.put("workMode", ComboBoxUtils.getText(workModeComboBox));
        profileData.put("workingHours", workingHoursField.getText().trim());
        profileData.put("compensation", ComboBoxUtils.getText(compensationComboBox));
        profileData.put("benefits", ComboBoxUtils.formatCommaSeparated(benefitsField.getText()));

        try {
            OrganizationProfileStorage.saveProfile(currentOrganization.getEmail(), profileData);
            AlertUtils.showInfo(
                    "Profile Saved",
                    "Organization Profile Saved",
                    "Your organization profile has been saved successfully."
            );

            try {
                SceneNavigator.LoadedView view = SceneNavigator.load(SceneNavigator.ORGANIZATION_DASHBOARD_FXML);
                OrganizationDashboardController controller = view.getController();
                controller.setApplication(primaryStage, currentOrganization, loginRoot);
                SceneNavigator.setRoot(primaryStage, view.getRoot(), "ABOL - Organization Dashboard");
            } catch (IOException exception) {
                showError("Your profile was saved, but the dashboard could not be opened.");
                exception.printStackTrace();
            }
        } catch (IOException exception) {
            showError("Could not save your organization profile. Please try again.");
            exception.printStackTrace();
        }
    }

    private boolean validateProfile() {
        String orgName = organizationNameField.getText().trim();
        if (orgName.isEmpty()) {
            return fail("Please enter your organization name.", organizationNameField);
        }
        if (orgName.length() < 2 || orgName.length() > 100) {
            return fail("Organization name must be between 2 and 100 characters.", organizationNameField);
        }
        if (ComboBoxUtils.getText(industryComboBox).isEmpty()) {
            return fail("Please select or enter your organization's industry.", industryComboBox);
        }
        if (headlineField.getText().trim().isEmpty()) {
            return fail("Please enter an organization headline.", headlineField);
        }
        if (descriptionArea.getText().trim().isEmpty()) {
            return fail("Please provide an organization description.", descriptionArea);
        }

        String firstName = firstNameField.getText().trim();
        if (firstName.isEmpty()) {
            return fail("Please enter the contact person's first name.", firstNameField);
        }
        if (!ValidationUtils.isValidName(firstName)) {
            return fail("Please enter a valid first name.", firstNameField);
        }

        String lastName = lastNameField.getText().trim();
        if (lastName.isEmpty()) {
            return fail("Please enter the contact person's last name.", lastNameField);
        }
        if (!ValidationUtils.isValidName(lastName)) {
            return fail("Please enter a valid last name.", lastNameField);
        }

        if (!ValidationUtils.isValidEmail(currentOrganization.getEmail())) {
            return fail("The organization account email is invalid.", emailField);
        }

        String phoneError = ValidationUtils.validateOptionalPhone(phoneField.getText());
        if (phoneError != null) {
            return fail(phoneError, phoneField);
        }

        String websiteError = ValidationUtils.validateOptionalWebsite(websiteField.getText(), "website");
        if (websiteError != null) {
            return fail(websiteError, websiteField);
        }

        String linkedInError = ValidationUtils.validateOptionalWebsite(linkedInField.getText(), "LinkedIn URL");
        if (linkedInError != null) {
            return fail(linkedInError, linkedInField);
        }

        String otherOnlineError = ValidationUtils.validateOptionalWebsite(otherOnlineField.getText(), "online link");
        if (otherOnlineError != null) {
            return fail(otherOnlineError, otherOnlineField);
        }

        String positionsError = ValidationUtils.validatePositions(positionsField.getText());
        if (positionsError != null) {
            return fail(positionsError, positionsField);
        }

        return true;
    }

    private boolean fail(String message, Control control) {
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
