package com.code.horseracingsystem;

import javafx.scene.Group;
import javafx.scene.SnapshotParameters;
import javafx.scene.image.Image;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.SVGPath;
import javafx.scene.transform.Scale;

/** The app's badge: a plain horse inside a circle, drawn as shapes so it stays sharp at any size. */
final class Logo {
    private static final String HORSE = "M47 7 C50 12 52 16 53 20 C61 24 67 31 72 39 L84 56 C89 63 84 71 76 70 C67 69 58 69 51 63 C51 74 56 84 65 93 L24 93 C20 74 23 52 32 36 C36 28 40 22 43 19 C43 14 44 10 47 7 Z";
    private static final String MANE = "M38 13 C20 20 9 42 12 74 C14 78 17 80 20 80 C18 60 22 45 30 32 C34 25 37 19 38 13 Z";

    private Logo() { }

    /** The badge is drawn on a 100 by 100 grid and scaled to the given size. */
    static Group create(double size) {
        Group horse = new Group(shape(MANE, "#F0B9A6"), shape(HORSE, "#F2F2EA"));
        horse.getTransforms().add(new Scale(0.9, 0.9));
        horse.setTranslateX(7.5);
        horse.setTranslateY(15);
        Group clipped = new Group(horse);
        clipped.setClip(new Circle(50, 50, 48));

        Group badge = new Group(new Circle(50, 50, 48, Color.web("#B5533C")), clipped);
        badge.getTransforms().add(new Scale(size / 96, size / 96));
        return new Group(badge); // the outer group takes up the scaled size, not the original one
    }

    static Image icon() {
        SnapshotParameters settings = new SnapshotParameters();
        settings.setFill(Color.TRANSPARENT);
        return create(256).snapshot(settings, null);
    }

    private static SVGPath shape(String path, String color) {
        SVGPath shape = new SVGPath();
        shape.setContent(path);
        shape.setFill(Color.web(color));
        return shape;
    }
}
