package com.code.horseracingsystem;

import javafx.fxml.FXML;

public class AdminHomeController {

    @FXML private void openAddRace()          { MainApp.showAdminAddRace(); }
    @FXML private void openDeleteOwner()      { MainApp.showAdminDeleteOwner(); }
    @FXML private void openMoveHorse()        { MainApp.showAdminMoveHorse(); }
    @FXML private void openApproveTrainer()   { MainApp.showAdminApproveTrainer(); }
    @FXML private void openOldHorseInfo()     { MainApp.showAdminOldInfo(); }

    @FXML private void backToStart()          { MainApp.showStart(); }
}
