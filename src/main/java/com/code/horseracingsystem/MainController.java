package com.code.horseracingsystem;

import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.layout.StackPane;

public class MainController {
    // Present only on main-view.fxml
    @FXML private StackPane screenHost;
    @FXML private StackPane paneGuest;
    @FXML private StackPane paneAdmin;

    /** called from MainApp after loading main-view. */
    public void init() { }




    @javafx.fxml.FXML private void showGuest() { MainApp.showGuestHome(); }
    @FXML private void showAdmin() { MainApp.showAdminHome(); }



    @FXML
    public void returnToStart() {
        MainApp.showStart();
    }
    // Run after main-view.fxml is loaded to show the correct pane.
    public void switchTo(String which) {
        if (screenHost == null) return; // not on main-view yet
        boolean admin = "admin".equalsIgnoreCase(which);
        setVisible(paneAdmin, admin);
        setVisible(paneGuest, !admin);
    }

    private void setVisible(Node n, boolean v) {
        if (n != null) { n.setVisible(v); n.setManaged(v); }
    }
}
