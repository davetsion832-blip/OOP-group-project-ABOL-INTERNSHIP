package com.abol.common;

import java.util.Locale;
import java.util.Optional;

import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Rectangle2D;
import javafx.scene.Node;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.DialogPane;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.stage.Screen;
import javafx.stage.Window;

import org.kordamp.ikonli.fontawesome5.FontAwesomeSolid;
import org.kordamp.ikonli.javafx.FontIcon;

/**
 * Shared helper for displaying styled JavaFX alert and confirmation dialogs.
 * All dialog styling is applied through CSS classes defined in common.css.
 */
public final class AlertUtils {

    private static final String COMMON_CSS = "/css/common.css";
    private static final String DASHBOARD_CSS = "/css/dashboard-common.css";
    private static final String DIALOG_STYLE_CLASS = "abol-dialog";
    private static final double DEFAULT_ALERT_MIN_WIDTH = 440;
    private static final double MAX_SCREEN_WIDTH_RATIO = 0.90;
    private static final double MAX_SCREEN_HEIGHT_RATIO = 0.85;
    private static final int LONG_MESSAGE_CHAR_THRESHOLD = 260;
    private static final int LONG_MESSAGE_LINE_THRESHOLD = 6;
    private static final double LONG_ALERT_VIEWPORT_HEIGHT = 380;

    private AlertUtils() {
    }

    /**
     * Displays an informational alert dialog.
     */
    public static void showInfo(String title, String header, String message) {
        showAlert(Alert.AlertType.INFORMATION, title, header, message);
    }

    /**
     * Displays a warning alert dialog.
     */
    public static void showWarning(String title, String header, String message) {
        showAlert(Alert.AlertType.WARNING, title, header, message);
    }

    /**
     * Displays an error alert dialog.
     */
    public static void showError(String title, String header, String message) {
        showAlert(Alert.AlertType.ERROR, title, header, message);
    }

    /**
     * Displays a simple message alert without a separate header.
     */
    public static void showMessage(Alert.AlertType type, String title, String message) {
        showAlert(type, title, title, message);
    }

    /**
     * Displays an alert dialog with a configurable type, header, and content.
     */
    public static void showAlert(
            Alert.AlertType type,
            String title,
            String header,
            String message
    ) {
        Alert alert = createStyledAlert(type, title, header, message);
        alert.showAndWait();
    }

    /**
     * Displays a confirmation dialog and returns true if the user clicked OK.
     */
    public static boolean confirm(String title, String header, String message) {
        Alert alert = createStyledAlert(Alert.AlertType.CONFIRMATION, title, header, message);
        DialogPane pane = alert.getDialogPane();
        Node okNode = pane.lookupButton(ButtonType.OK);
        if (okNode instanceof Button okButton) {
            String combined = (TextUtils.safe(title) + " " + TextUtils.safe(header))
                    .toLowerCase(Locale.ROOT);
            if (combined.contains("delete")) {
                okButton.setText("Delete");
                okButton.getStyleClass().add("dialog-danger-button");
                applyVariant(pane, "abol-dialog-error", FontAwesomeSolid.TRASH_ALT, "abol-dialog-icon-error");
            } else if (combined.contains("remove")) {
                okButton.setText("Remove");
                okButton.getStyleClass().add("dialog-danger-button");
                applyVariant(pane, "abol-dialog-error", FontAwesomeSolid.TRASH_ALT, "abol-dialog-icon-error");
            } else if (combined.contains("logout") || combined.contains("log out")) {
                okButton.setText("Log Out");
                okButton.getStyleClass().add("dialog-danger-button");
                applyVariant(pane, "abol-dialog-warning", FontAwesomeSolid.SIGN_OUT_ALT, "abol-dialog-icon-warning");
            } else {
                okButton.setText("Confirm");
            }
            okButton.setMinWidth(Region.USE_PREF_SIZE);
        }
        Optional<ButtonType> response = alert.showAndWait();
        return response.isPresent() && response.get() == ButtonType.OK;
    }

    /**
     * Applies the shared ABOL dialog stylesheet, semantic header tint, and icon badge to any Alert.
     */
    public static Alert createStyledAlert(
            Alert.AlertType type,
            String title,
            String header,
            String message
    ) {
        Alert alert = new Alert(type);
        alert.setResizable(true);
        alert.setTitle(title);
        String resolvedHeader = (header == null || header.isBlank()) ? title : header;
        alert.setHeaderText(resolvedHeader);
        alert.setContentText(message);

        DialogPane pane = alert.getDialogPane();
        if (isLongMessage(message)) {
            pane.setContent(createScrollableAlertContent(message));
        }

        styleDialogPane(pane);
        pane.setMinWidth(DEFAULT_ALERT_MIN_WIDTH);
        pane.setMinHeight(Region.USE_PREF_SIZE);

        switch (type) {
            case ERROR -> applyVariant(
                    pane,
                    "abol-dialog-error",
                    FontAwesomeSolid.TIMES_CIRCLE,
                    "abol-dialog-icon-error"
            );
            case WARNING -> applyVariant(
                    pane,
                    "abol-dialog-warning",
                    FontAwesomeSolid.EXCLAMATION_TRIANGLE,
                    "abol-dialog-icon-warning"
            );
            case CONFIRMATION -> applyVariant(
                    pane,
                    "abol-dialog-confirm",
                    FontAwesomeSolid.QUESTION_CIRCLE,
                    "abol-dialog-icon-confirm"
            );
            default -> applyVariant(
                    pane,
                    "abol-dialog-info",
                    FontAwesomeSolid.INFO_CIRCLE,
                    "abol-dialog-icon-info"
            );
        }

        return alert;
    }

    /**
     * Attaches the shared CSS dialog styling without inline CSS and prevents content cropping.
     */
    public static void styleDialogPane(DialogPane dialogPane) {
        if (dialogPane == null) {
            return;
        }
        if (!dialogPane.getStyleClass().contains(DIALOG_STYLE_CLASS)) {
            dialogPane.getStyleClass().add(DIALOG_STYLE_CLASS);
        }
        dialogPane.setMinHeight(Region.USE_PREF_SIZE);
        attachStylesheet(dialogPane, COMMON_CSS);
        attachStylesheet(dialogPane, DASHBOARD_CSS);
        dialogPane.sceneProperty().addListener((obs, oldScene, newScene) -> {
            if (newScene != null) {
                applyDialogFonts(dialogPane);
                Window window = newScene.getWindow();
                if (window != null) {
                    window.showingProperty().addListener((wObs, wasShowing, isShowing) -> {
                        if (isShowing) {
                            Platform.runLater(() -> {
                                applyDialogFonts(dialogPane);
                                fitWindowToContent(dialogPane, window);
                            });
                        }
                    });
                }
                Platform.runLater(() -> {
                    applyDialogFonts(dialogPane);
                    if (newScene.getWindow() != null) {
                        fitWindowToContent(dialogPane, newScene.getWindow());
                    }
                });
            }
        });
        Platform.runLater(() -> applyDialogFonts(dialogPane));
    }

    /**
     * Attaches the shared CSS dialog styling and a rounded header icon badge.
     */
    public static void styleDialogPane(DialogPane dialogPane, FontAwesomeSolid iconType) {
        styleDialogPane(dialogPane);
        if (dialogPane == null || iconType == null) {
            return;
        }
        dialogPane.setGraphic(createIconBadge(iconType, "abol-dialog-icon-neutral"));
    }

    private static boolean isLongMessage(String message) {
        if (message == null || message.isEmpty()) {
            return false;
        }
        if (message.length() > LONG_MESSAGE_CHAR_THRESHOLD) {
            return true;
        }
        int lineBreaks = 0;
        for (int i = 0; i < message.length(); i++) {
            if (message.charAt(i) == '\n') {
                lineBreaks++;
                if (lineBreaks >= LONG_MESSAGE_LINE_THRESHOLD) {
                    return true;
                }
            }
        }
        return false;
    }

    private static ScrollPane createScrollableAlertContent(String message) {
        Label textLabel = new Label(TextUtils.safe(message));
        textLabel.setFont(AppFonts.description());
        textLabel.setWrapText(true);
        textLabel.setMinHeight(Region.USE_PREF_SIZE);
        textLabel.setMaxWidth(Double.MAX_VALUE);
        textLabel.setPadding(new Insets(2, 12, 6, 2));
        textLabel.getStyleClass().addAll("content-text", "abol-dialog-scroll-label");

        ScrollPane scrollPane = new ScrollPane(textLabel);
        scrollPane.setFitToWidth(true);
        scrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scrollPane.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
        scrollPane.setPrefViewportHeight(computeMaxViewportHeight(LONG_ALERT_VIEWPORT_HEIGHT));
        scrollPane.setMinHeight(120);
        scrollPane.getStyleClass().add("abol-dialog-scroll");
        return scrollPane;
    }

    /**
     * Clamps a preferred ScrollPane viewport height so dialogs never overflow smaller screens.
     */
    public static double computeMaxViewportHeight(double desiredHeight) {
        Rectangle2D visualBounds = Screen.getPrimary().getVisualBounds();
        double maxViewport = Math.max(220, visualBounds.getHeight() * 0.62);
        return Math.min(desiredHeight, maxViewport);
    }

    private static void applyDialogFonts(DialogPane dialogPane) {
        if (dialogPane == null) {
            return;
        }
        for (Node node : dialogPane.lookupAll(".header-panel .label")) {
            if (node instanceof Label label) {
                label.setFont(AppFonts.poppinsBold(17));
                label.setWrapText(true);
                label.setMinHeight(Region.USE_PREF_SIZE);
                label.setMaxWidth(Double.MAX_VALUE);
            }
        }
        for (Node node : dialogPane.lookupAll(".content.label")) {
            if (node instanceof Label label) {
                label.setFont(AppFonts.description());
                label.setWrapText(true);
                label.setMinHeight(Region.USE_PREF_SIZE);
                label.setMaxWidth(Double.MAX_VALUE);
            }
        }
        for (Node node : dialogPane.lookupAll(".content-text")) {
            if (node instanceof Label label) {
                label.setWrapText(true);
                label.setMinHeight(Region.USE_PREF_SIZE);
            }
        }
        for (Node node : dialogPane.lookupAll(".button-bar .button")) {
            if (node instanceof Button button) {
                button.setFont(AppFonts.buttonText());
                button.setMinWidth(Region.USE_PREF_SIZE);
                button.setMinHeight(Region.USE_PREF_SIZE);
            }
        }
        Node content = dialogPane.getContent();
        if (content instanceof Region region && !(content instanceof ScrollPane)) {
            region.setMinHeight(Region.USE_PREF_SIZE);
        }
    }

    private static void fitWindowToContent(DialogPane dialogPane, Window window) {
        if (dialogPane == null || window == null) {
            return;
        }
        dialogPane.applyCss();
        dialogPane.layout();
        window.sizeToScene();

        Rectangle2D visualBounds = Screen.getPrimary().getVisualBounds();
        double maxWidth = visualBounds.getWidth() * MAX_SCREEN_WIDTH_RATIO;
        double maxHeight = visualBounds.getHeight() * MAX_SCREEN_HEIGHT_RATIO;

        boolean resized = false;
        if (window.getWidth() > maxWidth) {
            window.setWidth(maxWidth);
            resized = true;
        }
        if (window.getHeight() > maxHeight) {
            window.setHeight(maxHeight);
            resized = true;
        }
        if (resized) {
            window.centerOnScreen();
        }
    }

    private static void applyVariant(
            DialogPane pane,
            String dialogVariantClass,
            FontAwesomeSolid iconType,
            String badgeVariantClass
    ) {
        pane.getStyleClass().removeAll(
                "abol-dialog-info",
                "abol-dialog-warning",
                "abol-dialog-error",
                "abol-dialog-confirm"
        );
        pane.getStyleClass().add(dialogVariantClass);
        pane.setGraphic(createIconBadge(iconType, badgeVariantClass));
    }

    private static StackPane createIconBadge(FontAwesomeSolid iconType, String badgeVariantClass) {
        FontIcon icon = new FontIcon(iconType);
        icon.setIconSize(18);
        StackPane badge = new StackPane(icon);
        badge.getStyleClass().addAll("abol-dialog-icon-badge", badgeVariantClass);
        return badge;
    }

    private static void attachStylesheet(DialogPane dialogPane, String path) {
        java.net.URL cssUrl = AlertUtils.class.getResource(path);
        if (cssUrl != null && !dialogPane.getStylesheets().contains(cssUrl.toExternalForm())) {
            dialogPane.getStylesheets().add(cssUrl.toExternalForm());
        }
    }
}
