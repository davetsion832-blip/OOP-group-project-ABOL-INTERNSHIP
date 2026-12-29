package com.abol.fxml.auth;

import com.abol.common.AlertUtils;
import com.abol.common.AppFonts;
import com.abol.common.DashboardViews;
import com.abol.common.PasswordFieldUtils;
import com.abol.common.SceneNavigator;
import com.abol.common.SlideshowHelper;
import com.abol.common.TextUtils;
import com.abol.common.ValidationUtils;
import com.abol.fxml.admin.AdminDashboardController;
import com.abol.fxml.organization.OrganizationDashboardController;
import com.abol.fxml.student.StudentDashboardController;
import com.abol.model.Account;
import com.abol.model.Admin;
import com.abol.model.Organization;
import com.abol.model.Student;
import com.abol.storage.AccountStorage;
import com.abol.storage.OrganizationProfileStorage;
import com.abol.storage.StudentProfileStorage;

import java.io.IOException;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import org.kordamp.ikonli.fontawesome5.FontAwesomeSolid;

/**
 * Controller for the ABOL login screen.
 */
public class LoginController {

    private static final String PASSWORD_ICON_CLASS = "password-toggle-icon";
    private static final int PASSWORD_ICON_SIZE = 16;

    private static final String[] SLIDE_HEADINGS = {
            "Discover Your Potential.",
            "Turn Knowledge Into Experience.",
            "Your Future Starts Here."
    };

    private static final String[] SLIDE_DESCRIPTIONS = {
            "Explore internship opportunities that match your interests, skills, and ambitions.",
            "Work with organizations, develop practical skills, and gain experience beyond the classroom.",
            "Take the next step toward your career and turn today's opportunities into tomorrow's achievements."
    };

    @FXML
    private StackPane heroPanel;

    @FXML
    private StackPane slideBgLayer;

    @FXML
    private Label slideHeading;

    @FXML
    private Label slideDescription;

    @FXML
    private VBox loginForm;

    @FXML
    private ImageView logo;

    @FXML
    private Label logoText;

    @FXML
    private Label welcomeLabel;

    @FXML
    private Label loginDescription;

    @FXML
    private Label emailLabel;

    @FXML
    private TextField emailField;

    @FXML
    private Label passwordLabel;

    @FXML
    private StackPane passwordContainer;

    @FXML
    private PasswordField passwordField;

    @FXML
    private TextField visiblePasswordField;

    @FXML
    private Button passwordToggle;

    @FXML
    private Label forgotPasswordLabel;

    @FXML
    private Label errorLabel;

    @FXML
    private Button signInButton;

    @FXML
    private Label signupDescription;

    @FXML
    private Label signupLink;

    private Stage primaryStage;
    private Parent loginRoot;
    private SlideshowHelper slideshowHelper;

    @FXML
    private void initialize() {
        AppFonts.loadFonts();

        Image logoImage = new Image(getClass().getResourceAsStream("/images/logo.png"));
        logo.setImage(logoImage);
        logo.setFitWidth(42);
        logo.setFitHeight(42);
        logo.setPreserveRatio(true);

        applyFonts();
        setupPasswordToggle();
        errorLabel.setVisible(false);
        errorLabel.setManaged(false);

        StackPane[] slidePanes = createBackgroundSlides();
        SlideshowHelper.applyRoundedClip(heroPanel, 20);
        slideshowHelper = new SlideshowHelper(
                slidePanes,
                slideHeading,
                slideDescription,
                SLIDE_HEADINGS,
                SLIDE_DESCRIPTIONS,
                true
        );
        slideshowHelper.start();
    }

    public void setApplication(Stage stage, Parent root) {
        this.primaryStage = stage;
        this.loginRoot = root;
    }

    public void stopAnimations() {
        if (slideshowHelper != null) {
            slideshowHelper.stop();
        }
    }

    private void applyFonts() {
        slideHeading.setFont(AppFonts.heroSlideHeading());
        slideDescription.setFont(AppFonts.description());
        logoText.setFont(AppFonts.authLogo());
        welcomeLabel.setFont(AppFonts.authHeading());
        loginDescription.setFont(AppFonts.description());

        Label[] fieldLabels = {
                emailLabel,
                passwordLabel
        };
        for (Label label : fieldLabels) {
            label.setFont(AppFonts.fieldLabel());
        }

        forgotPasswordLabel.setFont(AppFonts.metaStrong());
        errorLabel.setFont(AppFonts.metaStrong());
        signupDescription.setFont(AppFonts.description());

        emailField.setFont(AppFonts.inputText());
        passwordField.setFont(AppFonts.inputText());
        visiblePasswordField.setFont(AppFonts.inputText());
        signInButton.setFont(AppFonts.buttonText());
        signupLink.setFont(AppFonts.linkText());
    }

    private StackPane[] createBackgroundSlides() {
        StackPane[] slidePanes = new StackPane[SLIDE_HEADINGS.length];
        slideBgLayer.getChildren().clear();

        for (int i = 0; i < slidePanes.length; i++) {
            StackPane slidePane = new StackPane();
            slidePane.getStyleClass().addAll("slide-bg", "slide-bg-" + i);
            slidePane.setOpacity(i == 0 ? 1.0 : 0.0);
            slidePane.setMouseTransparent(true);
            slidePanes[i] = slidePane;
            slideBgLayer.getChildren().add(slidePane);
        }
        return slidePanes;
    }

    private void setupPasswordToggle() {
        visiblePasswordField.setMaxWidth(Double.MAX_VALUE);
        passwordToggle.setGraphic(
                PasswordFieldUtils.createHiddenIcon(PASSWORD_ICON_SIZE, PASSWORD_ICON_CLASS)
        );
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
    private void signIn() {
        String email = emailField.getText().trim();
        String password = PasswordFieldUtils.getPasswordText(passwordField, visiblePasswordField);

        if (email.isEmpty()) {
            showError("Please enter your email.");
            return;
        }
        if (!ValidationUtils.isValidEmail(email)) {
            showError("Please enter a valid email address.");
            return;
        }
        if (password.isEmpty()) {
            showError("Please enter your password.");
            return;
        }

        try {
            Account account = AccountStorage.authenticate(email, password);
            if (account == null) {
                showError("Incorrect email or password.");
                return;
            }

            errorLabel.setVisible(false);
            errorLabel.setManaged(false);
            stopAnimations();

            if (account instanceof Student student) {
                openStudentDestination(student);
            } else if (account instanceof Organization organization) {
                openOrganizationDestination(organization);
            } else if (account instanceof Admin admin) {
                openAdminDestination(admin);
            } else {
                AlertUtils.showInfo(
                        "Login Successful",
                        "Welcome To ABOL!",
                        "You Have Successfully Logged In As: " + account.getRole()
                );
            }
        } catch (IOException exception) {
            showError("Unable to open your account. Please try again.");
            exception.printStackTrace();
        }
    }

    private void openStudentDestination(Student student) throws IOException {
        if (!StudentProfileStorage.profileExists(student.getEmail())) {
            SceneNavigator.LoadedView view = SceneNavigator.load(SceneNavigator.STUDENT_PROFILE_SETUP_FXML);
            StudentProfileSetupController controller = view.getController();
            controller.setApplication(primaryStage, student, loginRoot);
            SceneNavigator.setRoot(primaryStage, view.getRoot(), null);
        } else {
            SceneNavigator.LoadedView view = SceneNavigator.load(SceneNavigator.STUDENT_DASHBOARD_FXML);
            StudentDashboardController controller = view.getController();
            controller.setApplication(primaryStage, student);
            SceneNavigator.setRoot(primaryStage, view.getRoot(), "ABOL - Student Dashboard");
        }
    }

    private void openOrganizationDestination(Organization organization) throws IOException {
        if (!OrganizationProfileStorage.profileExists(organization.getEmail())) {
            SceneNavigator.LoadedView view = SceneNavigator.load(SceneNavigator.ORGANIZATION_PROFILE_SETUP_FXML);
            OrganizationProfileSetupController controller = view.getController();
            controller.setApplication(primaryStage, organization, loginRoot);
            SceneNavigator.setRoot(primaryStage, view.getRoot(), null);
        } else {
            SceneNavigator.LoadedView view = SceneNavigator.load(SceneNavigator.ORGANIZATION_DASHBOARD_FXML);
            OrganizationDashboardController controller = view.getController();
            controller.setApplication(primaryStage, organization, loginRoot);
            SceneNavigator.setRoot(primaryStage, view.getRoot(), "ABOL - Organization Dashboard");
        }
    }

    private void openAdminDestination(Admin admin) throws IOException {
        SceneNavigator.LoadedView view = SceneNavigator.load(SceneNavigator.ADMIN_DASHBOARD_FXML);
        AdminDashboardController controller = view.getController();
        controller.setApplication(primaryStage, admin);
        SceneNavigator.setRoot(primaryStage, view.getRoot(), "ABOL - Admin Dashboard");
    }

    @FXML
    private void openForgotPassword(MouseEvent event) {
        Dialog<Boolean> dialog = new Dialog<>();
        dialog.setResizable(true);
        dialog.setTitle("Reset Password");
        dialog.setHeaderText("Reset your ABOL account password");
        AlertUtils.styleDialogPane(dialog.getDialogPane(), FontAwesomeSolid.KEY);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        TextField resetEmailField = new TextField(TextUtils.safe(emailField.getText()));
        resetEmailField.setPromptText("Enter your registered email");
        resetEmailField.setFont(AppFonts.inputText());
        resetEmailField.getStyleClass().add("common-input");

        PasswordField newPasswordField = new PasswordField();
        newPasswordField.setPromptText("8+ chars with upper, lower, and number");
        newPasswordField.setFont(AppFonts.inputText());
        newPasswordField.getStyleClass().add("common-input");

        PasswordField confirmPasswordField = new PasswordField();
        confirmPasswordField.setPromptText("Confirm new password");
        confirmPasswordField.setFont(AppFonts.inputText());
        confirmPasswordField.getStyleClass().add("common-input");

        VBox content = new VBox(
                10,
                DashboardViews.createLabel("Registered Email *", "common-label", 13, true),
                resetEmailField,
                DashboardViews.createLabel("New Password *", "common-label", 13, true),
                newPasswordField,
                DashboardViews.createLabel("Confirm Password *", "common-label", 13, true),
                confirmPasswordField
        );
        content.setPrefWidth(420);
        content.setMinHeight(Region.USE_PREF_SIZE);
        dialog.getDialogPane().setContent(content);

        Button resetButton = (Button) dialog.getDialogPane().lookupButton(ButtonType.OK);
        resetButton.setText("Reset Password");
        resetButton.addEventFilter(ActionEvent.ACTION, actionEvent -> {
            String targetEmail = TextUtils.safe(resetEmailField.getText());
            String newPass = newPasswordField.getText();
            String confirmPass = confirmPasswordField.getText();

            if (!ValidationUtils.isValidEmail(targetEmail)) {
                AlertUtils.showWarning("Invalid Email", "Check Your Email", "Please enter a valid registered email address.");
                actionEvent.consume();
                return;
            }
            try {
                if (!AccountStorage.emailExists(targetEmail)) {
                    AlertUtils.showWarning("Account Not Found", "Email Not Registered", "No ABOL account was found with that email address.");
                    actionEvent.consume();
                    return;
                }
            } catch (IOException exception) {
                AlertUtils.showError("Account Error", "Lookup Failed", "Unable to verify that email right now.");
                actionEvent.consume();
                return;
            }
            String passwordError = ValidationUtils.validatePasswordStrength(newPass);
            if (passwordError != null) {
                AlertUtils.showWarning("Weak Password", "Password Requirements Not Met", passwordError);
                actionEvent.consume();
                return;
            }
            if (!newPass.equals(confirmPass)) {
                AlertUtils.showWarning("Mismatch", "Passwords Do Not Match", "Please make sure both password fields match.");
                actionEvent.consume();
            }
        });

        dialog.setResultConverter(button -> {
            if (button != ButtonType.OK) {
                return false;
            }
            try {
                return AccountStorage.updatePassword(
                        TextUtils.safe(resetEmailField.getText()),
                        newPasswordField.getText()
                );
            } catch (IOException exception) {
                AlertUtils.showError("Reset Error", "Update Failed", "Unable to reset your password right now.");
                return false;
            }
        });

        if (dialog.showAndWait().orElse(false)) {
            emailField.setText(TextUtils.safe(resetEmailField.getText()));
            AlertUtils.showInfo(
                    "Password Updated",
                    "Password Reset Complete",
                    "Your password has been updated. You can now sign in with your new password."
            );
        }
    }

    @FXML
    private void openSignupChoice(MouseEvent event) {
        try {
            SceneNavigator.LoadedView view = SceneNavigator.load(SceneNavigator.SIGNUP_CHOICE_FXML);
            SignupChoiceController controller = view.getController();
            controller.setApplication(primaryStage, loginRoot, view.getRoot());
            SceneNavigator.setRoot(primaryStage, view.getRoot(), null);
        } catch (IOException exception) {
            AlertUtils.showError(
                    "Loading Error",
                    "Unable To Open Signup",
                    "Unable to load the signup choice page."
            );
            exception.printStackTrace();
        }
    }

    private void showError(String message) {
        errorLabel.setText(message);
        errorLabel.setVisible(true);
        errorLabel.setManaged(true);
    }
}
