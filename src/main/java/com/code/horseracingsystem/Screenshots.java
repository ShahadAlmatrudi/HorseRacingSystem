package com.code.horseracingsystem;

import javafx.scene.Scene;
import javafx.scene.SnapshotParameters;
import javafx.scene.image.PixelFormat;
import javafx.scene.image.WritableImage;
import javafx.scene.transform.Transform;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/** Saves a picture of the window as a PNG, used for the images in the README. */
final class Screenshots {
    private static final double SCALE = 2;

    private Screenshots() { }

    static void save(Scene scene, Path file) throws IOException {
        SnapshotParameters settings = new SnapshotParameters();
        settings.setTransform(Transform.scale(SCALE, SCALE));
        WritableImage image = scene.getRoot().snapshot(settings, null);

        int width = (int) image.getWidth();
        int height = (int) image.getHeight();
        int[] pixels = new int[width * height];
        image.getPixelReader().getPixels(0, 0, width, height, PixelFormat.getIntArgbInstance(), pixels, 0, width);

        BufferedImage output = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
        output.setRGB(0, 0, width, height, pixels, 0, width);
        Files.createDirectories(file.toAbsolutePath().getParent());
        ImageIO.write(output, "png", file.toFile());
    }
}
