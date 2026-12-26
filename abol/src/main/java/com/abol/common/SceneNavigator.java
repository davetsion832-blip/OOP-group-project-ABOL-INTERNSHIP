package com.abol.common;

import com.abol.fxml.auth.LoginController;

import java.io.IOException;
import java.net.URL;

import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

/**
 * Centralized FXML loader and stage navigation helper.
 * Eliminates duplicated FXMLLoader boilerplate across page controllers.
 */
public final class SceneNavigator {

    public static final String LOGIN_FXML = "/fxml/auth/login.fxml";
    public static final String SIGNUP_CHOICE_FXML = "/fxml/auth/signup-choice.fxml";
    public static final String STUDENT_SIGNUP_FXML = "/fxml/auth/student-signup.fxml";
    public static final String ORGANIZATION_SIGNUP_FXML = "/fxml/auth/organization-signup.fxml";
    public static final String STUDENT_PROFILE_SETUP_FXML = "/fxml/auth/student-profile-setup.fxml";
    public static final String ORGANIZATION_PROFILE_SETUP_FXML = "/fxml/auth/organization-profile-setup.fxml";
    public static final String STUDENT_DASHBOARD_FXML = "/fxml/student/student-dashboard.fxml";
    public static final String ORGANIZATION_DASHBOARD_FXML = "/fxml/organization/organization-dashboard.fxml";
    public static final String ADMIN_DASHBOARD_FXML = "/fxml/admin/admin-dashboard.fxml";

    public static final String COMMON_CSS = "/css/common.css";
    public static final String DASHBOARD_COMMON_CSS = "/css/dashboard-common.css";

    private SceneNavigator() {
    }

    /**
     * Creates an FXMLLoader for a classpath FXML resource and fails clearly if missing.
     */
    public static FXMLLoader createLoader(String fxmlPath) {
        URL resource = SceneNavigator.class.getResource(fxmlPath);
        if (resource == null) {
            throw new IllegalStateException("Could not find FXML resource: " + fxmlPath);
        }
        return new FXMLLoader(resource);
    }

    /**
     * Loads an FXML resource into a Parent node and returns the loader so callers can access its controller.
     */
    public static LoadedView load(String fxmlPath) throws IOException {
        FXMLLoader loader = createLoader(fxmlPath);
        Parent root = loader.load();
        return new LoadedView(root, loader);
    }

    /**
     * Replaces the current scene root on the given stage and updates the window title.
     */
    public static void setRoot(Stage stage, Parent root, String title) {
        if (stage == null || root == null) {
            return;
        }
        if (stage.getScene() == null) {
            stage.setScene(new Scene(root));
        } else {
            stage.getScene().setRoot(root);
        }
        if (title != null && !title.isBlank()) {
            stage.setTitle(title);
        }
        stage.show();
    }

    /**
     * Attaches one or more classpath CSS stylesheets to a scene if not already present.
     */
    public static void addStylesheets(Scene scene, String... cssPaths) {
        if (scene == null || cssPaths == null) {
            return;
        }
        for (String cssPath : cssPaths) {
            URL cssUrl = SceneNavigator.class.getResource(cssPath);
            if (cssUrl != null) {
                String externalForm = cssUrl.toExternalForm();
                if (!scene.getStylesheets().contains(externalForm)) {
                    scene.getStylesheets().add(externalForm);
                }
            }
        }
    }

    /**
     * Navigates the given stage back to the login screen.
     */
    public static void navigateToLogin(Stage stage) {
        try {
            LoadedView view = load(LOGIN_FXML);
            LoginController controller = view.getController();
            if (controller == null) {
                throw new IllegalStateException("Login controller could not be initialized.");
            }
            controller.setApplication(stage, view.getRoot());
            setRoot(stage, view.getRoot(), "ABOL - Login");
        } catch (IOException exception) {
            AlertUtils.showError(
                    "Navigation Error",
                    "Unable To Load Login",
                    "Unable to load the login page. Please try again."
            );
        } catch (IllegalStateException exception) {
            AlertUtils.showError(
                    "Navigation Error",
                    "Unable To Load Login",
                    exception.getMessage()
            );
        }
    }

    /**
     * Holds the loaded root node together with its FXMLLoader instance.
     */
    public static final class LoadedView {
        private final Parent root;
        private final FXMLLoader loader;

        private LoadedView(Parent root, FXMLLoader loader) {
            this.root = root;
            this.loader = loader;
        }

        public Parent getRoot() {
            return root;
        }

        public <T> T getController() {
            return loader.getController();
        }
    }
}
