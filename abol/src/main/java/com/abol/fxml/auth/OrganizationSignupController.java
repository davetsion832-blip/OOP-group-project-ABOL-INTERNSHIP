package com.abol.fxml.auth;

import com.abol.common.AlertUtils;
import com.abol.common.AppFonts;
import com.abol.common.PasswordFieldUtils;
import com.abol.common.SceneNavigator;
import com.abol.common.SlideshowHelper;
import com.abol.common.ValidationUtils;
import com.abol.model.Organization;
import com.abol.storage.AccountStorage;

import java.io.IOException;

import javafx.fxml.FXML;
import javafx.scene.Parent;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;

/**
 * Controller for the organization registration screen.
 */
public class OrganizationSignupController {

    private static final String PASSWORD_ICON_CLASS = "password-toggle-icon";
    private static final int PASSWORD_ICON_SIZE = 16;

    private static final String[] HEADINGS = {
            "Connect With Future Talent.",
            "Find The Right People.",
            "Build Your Organization's Future."
    };

    private static final String[] DESCRIPTIONS = {
            "Connect with students who are ready to learn, grow, and contribute.",
            "Discover talented students and connect with people who match your organization's needs.",
            "Share opportunities, meet future professionals, and grow together with ABOL."
    };

    private Stage stage;
    private Parent loginPage;
    private Parent signupChoicePage;
    private SlideshowHelper slideshowHelper;

    @FXML
    private StackPane contentContainer;

    @FXML
    private StackPane slide0;

    @FXML
    private StackPane slide1;

    @FXML
    private StackPane slide2;

    @FXML
    private Label slideHeading;

    @FXML
    private Label slideDescription;

    @FXML
    private Label logoText;

    @FXML
    private Label heading;

    @FXML
    private Label description;

    @FXML
    private Label organizationNameLabel;

    @FXML
    private Label firstNameLabel;

    @FXML
    private Label lastNameLabel;

    @FXML
    private Label emailLabel;

    @FXML
    private Label phoneLabel;

    @FXML
    private Label websiteLabel;

    @FXML
    private Label passwordLabel;

    @FXML
    private Label confirmPasswordLabel;

    @FXML
    private TextField organizationNameField;

    @FXML
    private TextField firstNameField;

    @FXML
    private TextField lastNameField;

    @FXML
    private TextField emailField;

    @FXML
    private TextField phoneField;

    @FXML
    private TextField websiteField;

    @FXML
    private PasswordField passwordField;

    @FXML
    private TextField visiblePasswordField;

    @FXML
    private PasswordField confirmPasswordField;

    @FXML
    private TextField visibleConfirmPasswordField;

    @FXML
    private Button backButton;

    @FXML
    private Button passwordToggle;

    @FXML
    private Button confirmPasswordToggle;

    @FXML
    private Button createAccountButton;

    @FXML
    private CheckBox termsCheckBox;

    @FXML
    private Label errorLabel;

    @FXML
    private Label alreadyAccountText;

    @FXML
    private Label loginLink;

    @FXML
    private void initialize() {
        AppFonts.loadFonts();

        SlideshowHelper.applyRoundedClip(contentContainer, 20);
        slideshowHelper = new SlideshowHelper(
                new StackPane[]{slide0, slide1, slide2},
                slideHeading,
                slideDescription,
                HEADINGS,
                DESCRIPTIONS,
                false
        );
        slideshowHelper.start();

        applyFonts();
        errorLabel.setVisible(false);
        errorLabel.setManaged(false);
    }

    public void setApplication(Stage stage, Parent loginPage, Parent signupChoicePage) {
        this.stage = stage;
        this.loginPage = loginPage;
        this.signupChoicePage = signupChoicePage;
    }

    private void applyFonts() {
        logoText.setFont(AppFonts.authLogo());
        heading.setFont(AppFonts.authHeading());
        description.setFont(AppFonts.description());
        slideHeading.setFont(AppFonts.heroSlideHeading());
        slideDescription.setFont(AppFonts.description());

        Label[] fieldLabels = {
                organizationNameLabel,
                firstNameLabel,
                lastNameLabel,
                emailLabel,
                phoneLabel,
                websiteLabel,
                passwordLabel,
                confirmPasswordLabel
        };
        for (Label label : fieldLabels) {
            label.setFont(AppFonts.fieldLabel());
        }

        alreadyAccountText.setFont(AppFonts.description());

        TextField[] textFields = {
                organizationNameField,
                firstNameField,
                lastNameField,
                emailField,
                phoneField,
                websiteField,
                passwordField,
                visiblePasswordField,
                confirmPasswordField,
                visibleConfirmPasswordField
        };
        for (TextField field : textFields) {
            field.setFont(AppFonts.inputText());
        }

        termsCheckBox.setFont(AppFonts.description());
        errorLabel.setFont(AppFonts.metaStrong());
        loginLink.setFont(AppFonts.linkText());
        backButton.setFont(AppFonts.linkText());
        createAccountButton.setFont(AppFonts.buttonText());
    }

    @FXML
    private void togglePasswordVisibility() {
        PasswordFieldUtils.toggle(
                passwordField,
                visiblePasswordField,
                passwordToggle,
                PASSWORD_ICON_SIZE,
                PASSWORD_ICON_CLASS
        );
    }

    @FXML
    private void toggleConfirmPasswordVisibility() {
        PasswordFieldUtils.toggle(
                confirmPasswordField,
                visibleConfirmPasswordField,
                confirmPasswordToggle,
                PASSWORD_ICON_SIZE,
                PASSWORD_ICON_CLASS
        );
    }

    @FXML
    private void createAccount() {
        errorLabel.setVisible(false);
        errorLabel.setManaged(false);

        String organizationName = organizationNameField.getText().trim();
        String firstName = firstNameField.getText().trim();
        String lastName = lastNameField.getText().trim();
        String email = emailField.getText().trim();
        String phone = phoneField.getText().trim();
        String website = websiteField.getText().trim();
        String password = PasswordFieldUtils.getPasswordText(passwordField, visiblePasswordField);
        String confirmPassword = PasswordFieldUtils.getPasswordText(confirmPasswordField, visibleConfirmPasswordField);

        String validationError = validateInputs(
                organizationName,
                firstName,
                lastName,
                email,
                phone,
                website,
                password,
                confirmPassword
        );
        if (validationError != null) {
            showError(validationError);
            return;
        }

        saveOrganizationAccount(email, password, organizationName, firstName, lastName, phone, website);
    }

    private String validateInputs(
            String organizationName,
            String firstName,
            String lastName,
            String email,
            String phone,
            String website,
            String password,
            String confirmPassword
    ) {
        if (organizationName.isEmpty()
                || firstName.isEmpty()
                || lastName.isEmpty()
                || email.isEmpty()
                || phone.isEmpty()
                || password.isEmpty()
                || confirmPassword.isEmpty()) {
            return "Please complete all required fields.";
        }
        if (organizationName.length() < 2 || organizationName.length() > 100) {
            return "Organization name must be between 2 and 100 characters.";
        }
        if (!ValidationUtils.isValidName(firstName)) {
            return "Please enter a valid first name.";
        }
        if (!ValidationUtils.isValidName(lastName)) {
            return "Please enter a valid last name.";
        }
        if (!ValidationUtils.isValidEmail(email)) {
            return "Please enter a valid organization email address.";
        }
        if (!ValidationUtils.isValidPhone(phone)) {
            return "Please enter a valid phone number using 7 to 15 digits. You may include a leading +.";
        }
        if (!ValidationUtils.isValidWebsite(website)) {
            return "Please enter a valid website address.";
        }

        String passwordError = ValidationUtils.validatePasswordStrength(password);
        if (passwordError != null) {
            return passwordError;
        }
        if (!password.equals(confirmPassword)) {
            return "Please make sure both password fields match.";
        }
        if (!termsCheckBox.isSelected()) {
            return "Please agree to the Terms and Conditions.";
        }
        return null;
    }

    private void saveOrganizationAccount(
            String email,
            String password,
            String organizationName,
            String firstName,
            String lastName,
            String phone,
            String website
    ) {
        try {
            if (AccountStorage.emailExists(email)) {
                showError("An account with this email already exists.");
                return;
            }

            Organization organization = new Organization(
                    email,
                    password,
                    organizationName,
                    firstName,
                    lastName,
                    phone,
                    website
            );
            AccountStorage.saveAccount(organization);

            errorLabel.setVisible(false);
            errorLabel.setManaged(false);
            stopSlideshow();

            AlertUtils.showMessage(
                    Alert.AlertType.INFORMATION,
                    "Account Created",
                    "Your organization account has been created successfully. Please log in."
            );
            SceneNavigator.setRoot(stage, loginPage, null);
        } catch (IOException exception) {
            AlertUtils.showMessage(
                    Alert.AlertType.ERROR,
                    "Saving Error",
                    "Something went wrong while saving your organization account."
            );
        }
    }

    private void showError(String message) {
        errorLabel.setText(message);
        errorLabel.setVisible(true);
        errorLabel.setManaged(true);
    }

    @FXML
    private void goBack() {
        stopSlideshow();
        SceneNavigator.setRoot(stage, signupChoicePage, null);
    }

    @FXML
    private void openLogin() {
        stopSlideshow();
        SceneNavigator.setRoot(stage, loginPage, null);
    }

    private void stopSlideshow() {
        if (slideshowHelper != null) {
            slideshowHelper.stop();
        }
    }
}
