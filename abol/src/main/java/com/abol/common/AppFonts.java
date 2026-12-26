package com.abol.common;

import javafx.scene.text.Font;

import java.io.InputStream;

/**
 * Loads bundled Poppins font weights and provides consistent semantic typography
 * sizes and weights across every screen in the application.
 */
public class AppFonts {

    private static final String[] FONT_FILES = {
            "/fonts/Poppins-Thin.ttf",
            "/fonts/Poppins-ExtraLight.ttf",
            "/fonts/Poppins-Light.ttf",
            "/fonts/Poppins-Regular.ttf",
            "/fonts/Poppins-Medium.ttf",
            "/fonts/Poppins-SemiBold.ttf",
            "/fonts/Poppins-Bold.ttf",
            "/fonts/Poppins-Black.ttf"
    };

    private static boolean fontsLoaded = false;

    public static void loadFonts() {
        if (fontsLoaded) {
            return;
        }
        for (String fontPath : FONT_FILES) {
            try (InputStream stream = AppFonts.class.getResourceAsStream(fontPath)) {
                if (stream != null) {
                    Font.loadFont(stream, 14);
                }
            } catch (Exception ignored) {
                // Skip unreadable font resource.
            }
        }
        fontsLoaded = true;
    }

    // ========================================
    // SEMANTIC ROLE FONTS (UNIFIED SCALE)
    // ========================================

    public static Font heroSlideHeading() {
        return poppinsBold(36);
    }

    public static Font authHeading() {
        return poppinsBold(28);
    }

    public static Font authLogo() {
        return poppinsBold(28);
    }

    public static Font headerLogo() {
        return poppinsBold(24);
    }

    public static Font pageHeading() {
        return poppinsBold(26);
    }

    public static Font modalHeading() {
        return poppinsSemiBold(20);
    }

    public static Font sectionHeading() {
        return poppinsSemiBold(18);
    }

    public static Font accordionHeading() {
        return poppinsSemiBold(15);
    }

    public static Font cardTitle() {
        return poppinsSemiBold(15);
    }

    public static Font kpiNumber() {
        return poppinsBold(26);
    }

    public static Font subKpiNumber() {
        return poppinsBold(22);
    }

    public static Font description() {
        return poppinsRegular(13);
    }

    public static Font fieldLabel() {
        return poppinsSemiBold(13);
    }

    public static Font inputText() {
        return poppinsRegular(13);
    }

    public static Font buttonText() {
        return poppinsSemiBold(13);
    }

    public static Font compactButtonText() {
        return poppinsSemiBold(12);
    }

    public static Font linkText() {
        return poppinsSemiBold(13);
    }

    public static Font metaText() {
        return poppinsRegular(12);
    }

    public static Font metaStrong() {
        return poppinsSemiBold(12);
    }

    public static Font badgeText() {
        return poppinsSemiBold(11);
    }

    public static Font chipText() {
        return poppinsRegular(11);
    }

    // ========================================
    // POPPINS WEIGHT HELPERS
    // ========================================

    public static Font poppinsThin(double size) {
        return Font.font("Poppins Thin", size);
    }

    public static Font poppinsExtraLight(double size) {
        return Font.font("Poppins ExtraLight", size);
    }

    public static Font poppinsLight(double size) {
        return Font.font("Poppins Light", size);
    }

    public static Font poppinsRegular(double size) {
        return Font.font("Poppins", size);
    }

    public static Font poppinsMedium(double size) {
        return Font.font("Poppins Medium", size);
    }

    public static Font poppinsSemiBold(double size) {
        return Font.font("Poppins SemiBold", size);
    }

    public static Font poppinsBold(double size) {
        return Font.font("Poppins Bold", size);
    }

    public static Font poppinsExtraBold(double size) {
        return Font.font("Poppins ExtraBold", size);
    }

    public static Font poppinsBlack(double size) {
        return Font.font("Poppins Black", size);
    }
}
