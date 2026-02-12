package com.code.horseracingsystem;

public class GuestHomeController {
    // Buttons in guest-home.fxml should call these:
    public void openOwners()           { MainApp.showGuestOwners(); }
    public void openWinners()          { MainApp.showGuestWinners(); }
    public void openTrainerWinnings()  { MainApp.showGuestTrainerWinnings(); }
    public void openTracks()           { MainApp.showGuestTracks(); }
    public void back()                 { MainApp.showStart(); }
}
