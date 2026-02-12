package com.code.horseracingsystem;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class MainApp extends Application {

    private static Stage stage;
    private static Scene scene;

    private static final String BASE = "/com/code/horseracingsystem/";
    private static final String CSS_PATH = BASE + "global.css";

    @Override
    public void start(Stage s) {
        stage = s;
        stage.setTitle("Horse Racing System");
        showStart();      // landing page with Guest/Admin buttons
    }

    /* ---------- Public navigation API ---------- */


    public static void showStart()          { setRoot("start-view.fxml"); }


    public static void showGuestHome()      { setRoot("guest-home.fxml"); }


    public static void showAdmin()          { setRoot("admin-view.fxml"); }

    public static void showGuestOwners()          { setRoot("guest-owners.fxml"); }
    public static void showGuestWinners()         { setRoot("guest-winners.fxml"); }
    public static void showGuestTrainerWinnings() { setRoot("guest-trainerwinnings.fxml"); }
    public static void showGuestTracks()          { setRoot("guest-tracks.fxml"); }

    public static void showAdminHome()         { setRoot("admin-home.fxml"); }
    public static void showAdminAddRace()      { setRoot("admin-add-race.fxml"); }
    public static void showAdminDeleteOwner()  { setRoot("admin-delete-owner.fxml"); }
    public static void showAdminMoveHorse()    { setRoot("admin-move-horse.fxml"); }
    public static void showAdminApproveTrainer(){ setRoot("admin-approve-trainer.fxml"); }
    public static void showAdminOldInfo()      { setRoot("admin-old-info.fxml"); }



    /* ---------- Internal helpers ---------- */

    private static void setRoot(String fxmlName) {
        try {
            Parent root = load(fxmlName);
            if (scene == null) {
                scene = new Scene(root, 1000, 650);
                // attach CSS once; it stays with the Scene
                scene.getStylesheets().add(
                        MainApp.class.getResource(CSS_PATH).toExternalForm()
                );
            } else {
                scene.setRoot(root);
            }
            stage.setScene(scene);
            stage.show();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private static Parent load(String fxmlName) throws Exception {
        FXMLLoader fx = new FXMLLoader(MainApp.class.getResource(BASE + fxmlName));
        return fx.load();
    }




    public static void main(String[] args) {

        launch(args);

    }
}
