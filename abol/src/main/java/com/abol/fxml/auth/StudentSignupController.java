package com.abol.fxml.auth;

import com.abol.common.AlertUtils;
import com.abol.common.AppFonts;
import com.abol.common.ComboBoxUtils;
import com.abol.common.PasswordFieldUtils;
import com.abol.common.ProfileOptions;
import com.abol.common.SceneNavigator;
import com.abol.common.SlideshowHelper;
import com.abol.common.ValidationUtils;
import com.abol.model.Student;
import com.abol.storage.AccountStorage;

import java.io.IOException;

import javafx.fxml.FXML;
import javafx.scene.Parent;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;

import org.kordamp.ikonli.fontawesome5.FontAwesomeSolid;
import org.kordamp.ikonli.javafx.FontIcon;

/**
 * Controller for the student registration screen.
 */
public class StudentSignupController {

    private static final String[] HEADINGS = {
            "Discover Your Potential.",
            "Turn Knowledge Into Experience.",
            "Your Future Starts Here."
    };

    private static final String[] DESCRIPTIONS = {
            "Explore internship opportunities that match your interests, skills, and ambitions.",
            "Work with organizations, develop practical skills, and gain experience beyond the classroom.",
            "Take the next step toward your career and turn today's opportunities into tomorrow's achievements."
    };

    private Stage stage;
    private Parent loginPage;
    private Parent signupChoicePage;
    private SlideshowHelper slideshowHelper;

    @FXML
    private StackPane leftPanel;

    @FXML
    private StackPane contentContainer;

    @FXML
    private StackPane backgroundLayer;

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
    private Label firstNameLabel;

    @FXML
    private Label lastNameLabel;

    @FXML
    private Label emailLabel;

    @FXML
    private Label universityLabel;

    @FXML
    private Label fieldOfStudyLabel;

    @FXML
    private Label passwordLabel;

    @FXML
    private Label confirmPasswordLabel;

    @FXML
    private Label alreadyAccountText;

    @FXML
    private Label loginText;

    @FXML
    private Button backButton;

    @FXML
    private Button createAccountButton;

    @FXML
    private TextField firstNameField;

    @FXML
    private TextField lastNameField;

    @FXML
    private TextField emailField;

    @FXML
    private ComboBox<String> universityComboBox;

    @FXML
    private ComboBox<String> fieldOfStudyComboBox;

    @FXML
    private PasswordField passwordField;

    @FXML
    private TextField visiblePasswordField;

    @FXML
    private PasswordField confirmPasswordField;

    @FXML
    private TextField visibleConfirmPasswordField;

    @FXML
    private Button passwordToggle;

    @FXML
    private Button confirmPasswordToggle;

    @FXML
    private FontIcon passwordIcon;

    @FXML
    private FontIcon confirmPasswordIcon;

    @FXML
    private CheckBox termsCheckBox;

    @FXML
    private Label errorLabel;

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

        initializeComboBoxes();
        initializePasswordFields();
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
                firstNameLabel,
                lastNameLabel,
                emailLabel,
                universityLabel,
                fieldOfStudyLabel,
                passwordLabel,
                confirmPasswordLabel
        };
        for (Label label : fieldLabels) {
            label.setFont(AppFonts.fieldLabel());
        }

        alreadyAccountText.setFont(AppFonts.description());

        TextField[] textFields = {
                firstNameField,
                lastNameField,
                emailField,
                passwordField,
                visiblePasswordField,
                confirmPasswordField,
                visibleConfirmPasswordField,
                universityComboBox.getEditor(),
                fieldOfStudyComboBox.getEditor()
        };
        for (TextField field : textFields) {
            field.setFont(AppFonts.inputText());
        }

        termsCheckBox.setFont(AppFonts.description());
        errorLabel.setFont(AppFonts.metaStrong());
        backButton.setFont(AppFonts.linkText());
        createAccountButton.setFont(AppFonts.buttonText());
        loginText.setFont(AppFonts.linkText());
    }

    private void initializeComboBoxes() {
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
    }

    private void initializePasswordFields() {
        passwordField.textProperty().bindBidirectional(visiblePasswordField.textProperty());
        confirmPasswordField.textProperty().bindBidirectional(visibleConfirmPasswordField.textProperty());

        visiblePasswordField.setVisible(false);
        visiblePasswordField.setManaged(false);
        visibleConfirmPasswordField.setVisible(false);
        visibleConfirmPasswordField.setManaged(false);

        passwordIcon.setIconCode(FontAwesomeSolid.EYE_SLASH);
        confirmPasswordIcon.setIconCode(FontAwesomeSolid.EYE_SLASH);
    }

    @FXML
    private void togglePasswordVisibility() {
        PasswordFieldUtils.toggle(passwordField, visiblePasswordField, passwordIcon);
    }

    @FXML
    private void toggleConfirmPasswordVisibility() {
        PasswordFieldUtils.toggle(confirmPasswordField, visibleConfirmPasswordField, confirmPasswordIcon);
    }

    @FXML
    private void createAccount() {
        String firstName = firstNameField.getText().trim();
        String lastName = lastNameField.getText().trim();
        String email = emailField.getText().trim();
        String password = passwordField.getText();
        String confirmPassword = confirmPasswordField.getText();
        String university = ComboBoxUtils.getText(universityComboBox);
        String fieldOfStudy = ComboBoxUtils.getText(fieldOfStudyComboBox);

        String validationError = validateInputs(
                firstName,
                lastName,
                email,
                university,
                fieldOfStudy,
                password,
                confirmPassword
        );
        if (validationError != null) {
            showError(validationError);
            return;
        }

        try {
            if (AccountStorage.emailExists(email)) {
                showError("An account with this email already exists.");
                return;
            }

            Student student = new Student(
                    email,
                    password,
                    firstName,
                    lastName,
                    university,
                    fieldOfStudy
            );
            AccountStorage.saveAccount(student);
            stopSlideshow();

            AlertUtils.showMessage(
                    Alert.AlertType.INFORMATION,
                    "Account Created",
                    "Your student account has been created successfully. Please log in."
            );
            SceneNavigator.setRoot(stage, loginPage, null);
        } catch (IOException exception) {
            AlertUtils.showMessage(
                    Alert.AlertType.ERROR,
                    "Saving Error",
                    "Your account could not be saved. Please try again.\n\n" + exception.getMessage()
            );
        }
    }

    private String validateInputs(
            String firstName,
            String lastName,
            String email,
            String university,
            String fieldOfStudy,
            String password,
            String confirmPassword
    ) {
        if (firstName.isEmpty()
                || lastName.isEmpty()
                || email.isEmpty()
                || password.isEmpty()
                || confirmPassword.isEmpty()
                || university.isEmpty()
                || fieldOfStudy.isEmpty()) {
            return "Please complete all the required fields.";
        }
        if (!ValidationUtils.isValidName(firstName)) {
            return "Please enter a valid first name.";
        }
        if (!ValidationUtils.isValidName(lastName)) {
            return "Please enter a valid last name.";
        }
        if (!ValidationUtils.isValidEmail(email)) {
            return "Please enter a valid email address.";
        }
        if (university.length() < 2 || university.length() > 150) {
            return "University name must be between 2 and 150 characters.";
        }
        if (fieldOfStudy.length() < 2 || fieldOfStudy.length() > 100) {
            return "Field of study must be between 2 and 100 characters.";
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
