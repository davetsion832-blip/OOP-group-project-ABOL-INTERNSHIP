package com.abol.common;

import javafx.scene.control.Button;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

import org.kordamp.ikonli.fontawesome5.FontAwesomeSolid;
import org.kordamp.ikonli.javafx.FontIcon;

/**
 * Shared helper for toggling visibility between a PasswordField and its paired plain TextField.
 */
public final class PasswordFieldUtils {

    private PasswordFieldUtils() {
    }

    /**
     * Toggles password visibility using a FontIcon and returns the new visible state.
     */
    public static boolean toggle(
            PasswordField passwordField,
            TextField visibleField,
            FontIcon toggleIcon
    ) {
        boolean showPlainText = passwordField != null && passwordField.isVisible();
        applyVisibility(passwordField, visibleField, showPlainText);
        if (toggleIcon != null) {
            toggleIcon.setIconCode(showPlainText ? FontAwesomeSolid.EYE : FontAwesomeSolid.EYE_SLASH);
        }
        return showPlainText;
    }

    /**
     * Toggles password visibility using a Button graphic FontIcon and returns the new visible state.
     */
    public static boolean toggle(
            PasswordField passwordField,
            TextField visibleField,
            Button toggleButton,
            int iconSize,
            String iconStyleClass
    ) {
        boolean showPlainText = passwordField != null && passwordField.isVisible();
        applyVisibility(passwordField, visibleField, showPlainText);
        if (toggleButton != null) {
            FontIcon icon = new FontIcon(
                    showPlainText ? FontAwesomeSolid.EYE : FontAwesomeSolid.EYE_SLASH
            );
            if (iconSize > 0) {
                icon.setIconSize(iconSize);
            }
            if (iconStyleClass != null && !iconStyleClass.isBlank()) {
                icon.getStyleClass().add(iconStyleClass);
            }
            toggleButton.setGraphic(icon);
        }
        return showPlainText;
    }

    /**
     * Creates a configured FontIcon for an initially hidden password toggle button.
     */
    public static FontIcon createHiddenIcon(int iconSize, String iconStyleClass) {
        FontIcon icon = new FontIcon(FontAwesomeSolid.EYE_SLASH);
        if (iconSize > 0) {
            icon.setIconSize(iconSize);
        }
        if (iconStyleClass != null && !iconStyleClass.isBlank()) {
            icon.getStyleClass().add(iconStyleClass);
        }
        return icon;
    }

    /**
     * Reads the active password text regardless of whether it is currently masked or shown.
     */
    public static String getPasswordText(PasswordField passwordField, TextField visibleField) {
        if (passwordField != null && passwordField.isVisible()) {
            return passwordField.getText() == null ? "" : passwordField.getText();
        }
        if (visibleField != null) {
            return visibleField.getText() == null ? "" : visibleField.getText();
        }
        return "";
    }

    private static void applyVisibility(
            PasswordField passwordField,
            TextField visibleField,
            boolean showPlainText
    ) {
        if (passwordField == null || visibleField == null) {
            return;
        }
        if (showPlainText) {
            if (!passwordField.textProperty().isBound()) {
                visibleField.setText(passwordField.getText());
            }
            setShown(passwordField, false);
            setShown(visibleField, true);
            focusAtEnd(visibleField);
        } else {
            if (!passwordField.textProperty().isBound()) {
                passwordField.setText(visibleField.getText());
            }
            setShown(visibleField, false);
            setShown(passwordField, true);
            focusAtEnd(passwordField);
        }
    }

    private static void setShown(TextField field, boolean shown) {
        field.setVisible(shown);
        field.setManaged(shown);
    }

    private static void focusAtEnd(TextField field) {
        field.requestFocus();
        String text = field.getText();
        field.positionCaret(text == null ? 0 : text.length());
    }
}
