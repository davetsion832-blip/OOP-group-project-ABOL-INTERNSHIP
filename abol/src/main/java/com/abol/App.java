package com.abol;

import com.abol.common.AppFonts;
import com.abol.common.SceneNavigator;
import com.abol.fxml.auth.LoginController;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.stage.Stage;

/**
 * Main JavaFX entry point for the ABOL Internship application.
 */
public class App extends Application {

    private static final double INITIAL_WIDTH = 1200;
    private static final double INITIAL_HEIGHT = 700;
    private static final String LOGIN_CSS = "/css/auth/login.css";
    private static final String LOGO_PATH = "/images/logo.png";

    @Override
    public void start(Stage stage) throws Exception {
        AppFonts.loadFonts();

        SceneNavigator.LoadedView loginView = SceneNavigator.load(SceneNavigator.LOGIN_FXML);
        LoginController controller = loginView.getController();
        controller.setApplication(stage, loginView.getRoot());

        Scene scene = new Scene(loginView.getRoot(), INITIAL_WIDTH, INITIAL_HEIGHT);
        SceneNavigator.addStylesheets(scene, SceneNavigator.COMMON_CSS, LOGIN_CSS);

        stage.setTitle("ABOL - Login");
        stage.getIcons().add(new Image(getClass().getResourceAsStream(LOGO_PATH)));
        stage.setScene(scene);
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
