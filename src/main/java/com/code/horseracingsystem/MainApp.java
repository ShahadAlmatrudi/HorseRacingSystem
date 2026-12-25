package com.code.horseracingsystem;

import javafx.animation.PauseTransition;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.ToggleGroup;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import javafx.util.Duration;

import java.io.IOException;
import java.nio.file.Path;
import java.sql.SQLException;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Supplier;

/** The window: a menu for guests or administrators on the left, and the chosen screen beside it. */
public final class MainApp extends Application {
    private final BorderPane root = new BorderPane();
    private final VBox menu = new VBox(4);
    private final ToggleButton guest = new ToggleButton("Guest");
    private final ToggleButton admin = new ToggleButton("Admin");
    private final Map<String, Supplier<Node>> guestScreens = new LinkedHashMap<>();
    private final Map<String, Supplier<Node>> adminScreens = new LinkedHashMap<>();

    @Override
    public void start(Stage stage) {
        root.getStyleClass().add("app");
        Scene scene = new Scene(root, 1160, 720);
        scene.getStylesheets().add(getClass().getResource("app.css").toExternalForm());
        try {
            Database database = Database.fromEnvironment();
            createScreens(new Screens(new RacingRepository(database)));
            root.setLeft(createSidebar(database.isDemo()));
            showMenu(guestScreens);
        } catch (SQLException e) {
            Label message = new Label("The demo database could not start: " + e.getMessage());
            message.setWrapText(true);
            root.setCenter(message);
        }
        stage.getIcons().add(Logo.icon());
        stage.setTitle("Horse Racing System");
        stage.setMinWidth(920);
        stage.setMinHeight(580);
        stage.setScene(scene);
        stage.show();
        if (getParameters().getRaw().contains("--screenshots")) takeScreenshots(scene);
    }

    private void createScreens(Screens screens) {
        guestScreens.put("Overview", screens::overview);
        guestScreens.put("Horses", screens::horses);
        guestScreens.put("Winners", screens::winners);
        guestScreens.put("Trainers", screens::trainers);
        guestScreens.put("Tracks", screens::tracks);
        adminScreens.put("Add a race", screens::addRace);
        adminScreens.put("Move a horse", screens::moveHorse);
        adminScreens.put("Approve a trainer", screens::approveTrainer);
        adminScreens.put("Delete an owner", screens::deleteOwner);
        adminScreens.put("Archived horses", screens::archive);
    }

    private Node createSidebar(boolean demo) {
        Label title = new Label("Horse Racing\nSystem");
        title.getStyleClass().add("title");
        Node logo = Logo.create(104);

        ToggleGroup roles = new ToggleGroup();
        guest.setToggleGroup(roles);
        admin.setToggleGroup(roles);
        guest.setSelected(true);
        guest.getStyleClass().addAll("role", "first");
        admin.getStyleClass().addAll("role", "last");
        guest.setOnAction(event -> { guest.setSelected(true); showMenu(guestScreens); });
        admin.setOnAction(event -> { admin.setSelected(true); showMenu(adminScreens); });
        for (ToggleButton button : new ToggleButton[]{guest, admin}) {
            button.setMaxWidth(Double.MAX_VALUE);
            HBox.setHgrow(button, Priority.ALWAYS);
        }

        Region space = new Region();
        VBox.setVgrow(space, Priority.ALWAYS);
        Label source = new Label(demo ? "Demo data. Changes are lost when you close the app." : "Connected to MySQL");
        source.setWrapText(true);
        source.getStyleClass().add("source");
        VBox header = new VBox(14, logo, title);
        header.setAlignment(Pos.CENTER);
        VBox sidebar = new VBox(22, header, new HBox(guest, admin), menu, space, source);
        sidebar.getStyleClass().add("sidebar");
        return sidebar;
    }

    private void showMenu(Map<String, Supplier<Node>> screens) {
        ToggleGroup group = new ToggleGroup();
        menu.getChildren().clear();
        screens.forEach((name, screen) -> {
            ToggleButton button = new ToggleButton(name);
            button.getStyleClass().add("menu-item");
            button.setToggleGroup(group);
            button.setMaxWidth(Double.MAX_VALUE);
            button.setOnAction(event -> {
                button.setSelected(true);
                root.setCenter(screen.get());
            });
            menu.getChildren().add(button);
        });
        open(0);
    }

    private void open(int index) { ((ToggleButton) menu.getChildren().get(index)).fire(); }

    // ---------- README pictures ----------

    private record Shot(String name, Runnable prepare) { }

    private void takeScreenshots(Scene scene) {
        Deque<Shot> shots = new ArrayDeque<>();
        shots.add(new Shot("overview", () -> { }));
        shots.add(new Shot("horses", () -> open(1)));
        shots.add(new Shot("winners", () -> open(2)));
        shots.add(new Shot("add-race", admin::fire));
        shots.add(new Shot("delete-form", () -> { admin.fire(); open(3); }));
        shots.add(new Shot("delete-owner", () -> ((ComboBox<?>) scene.lookup(".combo-box")).getSelectionModel().select(1)));
        shots.add(new Shot("confirm", () -> ((javafx.scene.control.Button) scene.lookup(".primary")).fire()));
        takeNext(scene, shots);
    }

    private void takeNext(Scene scene, Deque<Shot> shots) {
        if (shots.isEmpty()) {
            Platform.exit();
            return;
        }
        Shot shot = shots.remove();
        shot.prepare().run();
        PauseTransition wait = new PauseTransition(Duration.millis(900));
        wait.setOnFinished(event -> {
            Path file = Path.of("docs", shot.name() + ".png");
            try {
                Screenshots.save(scene, file);
                System.out.println("Saved " + file);
            } catch (IOException e) {
                System.err.println("Could not save " + file + ": " + e.getMessage());
            }
            takeNext(scene, shots);
        });
        wait.play();
    }

    public static void main(String[] args) {
        // ImageIO is only used to write PNG files, so keep AWT from starting its own window system
        System.setProperty("java.awt.headless", "true");
        launch(args);
    }
}
