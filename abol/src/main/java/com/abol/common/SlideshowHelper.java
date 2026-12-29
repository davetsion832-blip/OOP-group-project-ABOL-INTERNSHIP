package com.abol.common;

import javafx.animation.FadeTransition;
import javafx.animation.Interpolator;
import javafx.animation.KeyFrame;
import javafx.animation.ParallelTransition;
import javafx.animation.PauseTransition;
import javafx.animation.ScaleTransition;
import javafx.animation.SequentialTransition;
import javafx.animation.Timeline;
import javafx.animation.TranslateTransition;
import javafx.scene.control.Label;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.shape.Rectangle;
import javafx.util.Duration;

/**
 * Shared animated Ken Burns slideshow helper used by Login, Student Signup, and Organization Signup.
 */
public final class SlideshowHelper {

    private static final Duration SLIDE_INTERVAL = Duration.seconds(5);
    private static final Duration BACKGROUND_FADE = Duration.millis(650);
    private static final Duration TEXT_FADE_OUT = Duration.millis(250);
    private static final Duration TEXT_FADE_IN = Duration.millis(400);
    private static final double ZOOM_SCALE = 1.12;
    private static final double SLIDE_UP_OFFSET = 30.0;

    private final StackPane[] slidePanes;
    private final Label headingLabel;
    private final Label descriptionLabel;
    private final String[] titles;
    private final String[] descriptions;
    private final boolean animateTextSlideUp;

    private int currentIndex;
    private Timeline timeline;
    private ScaleTransition initialZoom;
    private SequentialTransition initialTextAnimation;
    private ParallelTransition currentTransition;

    public SlideshowHelper(
            StackPane[] slidePanes,
            Label headingLabel,
            Label descriptionLabel,
            String[] titles,
            String[] descriptions,
            boolean animateTextSlideUp
    ) {
        this.slidePanes = slidePanes == null ? new StackPane[0] : slidePanes;
        this.headingLabel = headingLabel;
        this.descriptionLabel = descriptionLabel;
        this.titles = titles == null ? new String[0] : titles;
        this.descriptions = descriptions == null ? new String[0] : descriptions;
        this.animateTextSlideUp = animateTextSlideUp;
    }

    /**
     * Applies rounded corner clipping that stays synced to a container's dimensions.
     */
    public static void applyRoundedClip(Region container, double arc) {
        if (container == null) {
            return;
        }
        Rectangle clip = new Rectangle();
        clip.setArcWidth(arc);
        clip.setArcHeight(arc);
        clip.widthProperty().bind(container.widthProperty());
        clip.heightProperty().bind(container.heightProperty());
        container.setClip(clip);
    }

    /**
     * Initializes slide visibility and text, then starts the automatic slideshow.
     */
    public void start() {
        stop();
        if (slidePanes.length == 0 || titles.length == 0) {
            return;
        }

        currentIndex = 0;
        for (int i = 0; i < slidePanes.length; i++) {
            StackPane pane = slidePanes[i];
            if (pane != null) {
                pane.setOpacity(i == 0 ? 1.0 : 0.0);
                pane.setScaleX(1.0);
                pane.setScaleY(1.0);
                pane.setVisible(true);
            }
        }

        setSlideText(0);
        initialZoom = createZoomTransition(slidePanes[0]);
        initialZoom.play();

        if (animateTextSlideUp) {
            initialTextAnimation = createInitialTextSequence();
            initialTextAnimation.play();
        }

        timeline = new Timeline(new KeyFrame(SLIDE_INTERVAL, event -> nextSlide()));
        timeline.setCycleCount(Timeline.INDEFINITE);
        timeline.play();
    }

    /**
     * Stops all active slideshow timers and transitions.
     */
    public void stop() {
        if (timeline != null) {
            timeline.stop();
        }
        if (initialZoom != null) {
            initialZoom.stop();
        }
        if (initialTextAnimation != null) {
            initialTextAnimation.stop();
        }
        if (currentTransition != null) {
            currentTransition.stop();
        }
    }

    /**
     * Advances to the next slide with cross-fade and Ken Burns zoom animation.
     */
    public void nextSlide() {
        if (slidePanes.length == 0 || titles.length == 0) {
            return;
        }
        showSlide((currentIndex + 1) % slidePanes.length);
    }

    /**
     * Transitions smoothly to the given slide index.
     */
    public void showSlide(int index) {
        if (slidePanes.length == 0 || titles.length == 0) {
            return;
        }
        int nextIndex = Math.floorMod(index, slidePanes.length);
        if (nextIndex == currentIndex) {
            return;
        }

        if (currentTransition != null) {
            currentTransition.stop();
        }

        StackPane currentPane = slidePanes[currentIndex];
        StackPane nextPane = slidePanes[nextIndex];

        nextPane.setOpacity(0.0);
        nextPane.setScaleX(1.0);
        nextPane.setScaleY(1.0);
        nextPane.toFront();

        FadeTransition fadeOutCurrent = createFade(currentPane, BACKGROUND_FADE, 1.0, 0.0);
        fadeOutCurrent.setOnFinished(event -> {
            currentPane.setScaleX(1.0);
            currentPane.setScaleY(1.0);
        });

        FadeTransition fadeInNext = createFade(nextPane, BACKGROUND_FADE, 0.0, 1.0);
        ScaleTransition zoomNext = createZoomTransition(nextPane);

        if (animateTextSlideUp) {
            SequentialTransition textSequence = createSlideUpTextTransition(nextIndex);
            currentTransition = new ParallelTransition(
                    fadeOutCurrent,
                    fadeInNext,
                    zoomNext,
                    textSequence
            );
        } else {
            ParallelTransition textFade = createCrossFadeTextTransition(nextIndex);
            currentTransition = new ParallelTransition(
                    fadeOutCurrent,
                    fadeInNext,
                    zoomNext,
                    textFade
            );
        }

        currentTransition.play();
        currentIndex = nextIndex;
    }

    private void setSlideText(int index) {
        if (headingLabel != null && index < titles.length) {
            headingLabel.setText(titles[index]);
        }
        if (descriptionLabel != null && index < descriptions.length) {
            descriptionLabel.setText(descriptions[index]);
        }
    }

    private ScaleTransition createZoomTransition(StackPane pane) {
        ScaleTransition zoom = new ScaleTransition(SLIDE_INTERVAL, pane);
        zoom.setFromX(1.0);
        zoom.setFromY(1.0);
        zoom.setToX(ZOOM_SCALE);
        zoom.setToY(ZOOM_SCALE);
        zoom.setInterpolator(Interpolator.LINEAR);
        return zoom;
    }

    private FadeTransition createFade(javafx.scene.Node node, Duration duration, double from, double to) {
        FadeTransition fade = new FadeTransition(duration, node);
        fade.setFromValue(from);
        fade.setToValue(to);
        fade.setInterpolator(Interpolator.EASE_BOTH);
        return fade;
    }

    private ParallelTransition createSlideIn(Label label) {
        label.setOpacity(0.0);
        label.setTranslateY(SLIDE_UP_OFFSET);

        FadeTransition fade = createFade(label, TEXT_FADE_IN, 0.0, 1.0);
        TranslateTransition move = new TranslateTransition(TEXT_FADE_IN, label);
        move.setFromY(SLIDE_UP_OFFSET);
        move.setToY(0.0);
        move.setInterpolator(Interpolator.EASE_BOTH);
        return new ParallelTransition(fade, move);
    }

    private SequentialTransition createInitialTextSequence() {
        return new SequentialTransition(
                createSlideIn(headingLabel),
                new PauseTransition(Duration.millis(100)),
                createSlideIn(descriptionLabel)
        );
    }

    private SequentialTransition createSlideUpTextTransition(int nextIndex) {
        FadeTransition headingOut = createFade(headingLabel, Duration.millis(300), 1.0, 0.0);
        headingOut.setOnFinished(event -> {
            setSlideText(nextIndex);
            headingLabel.setOpacity(0.0);
            headingLabel.setTranslateY(SLIDE_UP_OFFSET);
            descriptionLabel.setOpacity(0.0);
            descriptionLabel.setTranslateY(SLIDE_UP_OFFSET);
        });

        ParallelTransition headingIn = createSlideIn(headingLabel);
        SequentialTransition delayedDescription = new SequentialTransition(
                new PauseTransition(Duration.millis(100)),
                createSlideIn(descriptionLabel)
        );

        return new SequentialTransition(
                headingOut,
                new ParallelTransition(headingIn, delayedDescription)
        );
    }

    private ParallelTransition createCrossFadeTextTransition(int nextIndex) {
        FadeTransition headingOut = createFade(headingLabel, TEXT_FADE_OUT, 1.0, 0.0);
        FadeTransition descriptionOut = createFade(descriptionLabel, TEXT_FADE_OUT, 1.0, 0.0);

        headingOut.setOnFinished(event -> {
            setSlideText(nextIndex);
            headingLabel.setOpacity(0.0);
            descriptionLabel.setOpacity(0.0);
            createFade(headingLabel, TEXT_FADE_IN, 0.0, 1.0).play();
            createFade(descriptionLabel, TEXT_FADE_IN, 0.0, 1.0).play();
        });

        return new ParallelTransition(headingOut, descriptionOut);
    }
}
