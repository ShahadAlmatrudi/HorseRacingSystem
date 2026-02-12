package com.code.horseracingsystem;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.time.LocalDate;

public class GuestController {

    // ---------- G1: Owners ----------
    @FXML private TextField ownerLastField;
    @FXML private TableView<OwnerHorseRow> ownerHorseTable;
    @FXML private TableColumn<OwnerHorseRow,String>  colOH_HorseId, colOH_HorseName, colOH_Trainer;
    @FXML private TableColumn<OwnerHorseRow,Integer> colOH_Age;
    @FXML private Label statusG1;

    // ---------- G2: Winners ----------
    @FXML private TableView<WinnerRow> winnersTable;
    @FXML private TableColumn<WinnerRow,String> colW_TrainerId, colW_TrainerFirst, colW_TrainerLast,
            colW_HorseId, colW_HorseName, colW_RaceId, colW_RaceName, colW_TrackName;
    @FXML private TableColumn<WinnerRow, LocalDate>  colW_RaceDate;
    @FXML private TableColumn<WinnerRow, BigDecimal> colW_Prize;
    @FXML private Label statusG2;

    // ---------- G3: Trainer winnings ----------
    @FXML private TableView<TrainerWinRow> winningsTable;
    @FXML private TableColumn<TrainerWinRow,String>     colTW_TrainerId, colTW_First, colTW_Last;
    @FXML private TableColumn<TrainerWinRow,BigDecimal> colTW_Total;
    @FXML private TableColumn<TrainerWinRow,Integer>    colTW_Wins, colTW_Starts;
    @FXML private Label statusG3;

    // ---------- G4: Track stats ----------
    @FXML private TableView<TrackStatRow> trackTable;
    @FXML private TableColumn<TrackStatRow,String>  colTS_Track;
    @FXML private TableColumn<TrackStatRow,Integer> colTS_Races, colTS_PartTotal, colTS_PartDistinct;
    @FXML private Label statusG4;

    // ---------- Navigation (from guest-home and subpages) ----------
    @FXML private void openOwners()          { MainApp.showGuestOwners(); }
    @FXML private void openWinners()         { MainApp.showGuestWinners(); }
    @FXML private void openTrainerWinnings() { MainApp.showGuestTrainerWinnings(); }
    @FXML private void openTracks()          { MainApp.showGuestTracks(); }
    @FXML private void backToGuestHome()     { MainApp.showGuestHome(); }

    // ---------- Safe wiring ----------
    @FXML
    private void initialize() {
        // Only wire columns that exist on the currently loaded FXML.
        if (ownerHorseTable != null) {
            colOH_HorseId.setCellValueFactory(new PropertyValueFactory<>("horseId"));
            colOH_HorseName.setCellValueFactory(new PropertyValueFactory<>("horseName"));
            colOH_Age.setCellValueFactory(new PropertyValueFactory<>("age"));
            colOH_Trainer.setCellValueFactory(new PropertyValueFactory<>("trainer"));
        }

        if (winnersTable != null) {
            colW_TrainerId.setCellValueFactory(new PropertyValueFactory<>("trainerId"));
            colW_TrainerFirst.setCellValueFactory(new PropertyValueFactory<>("trainerFirst"));
            colW_TrainerLast.setCellValueFactory(new PropertyValueFactory<>("trainerLast"));
            colW_HorseId.setCellValueFactory(new PropertyValueFactory<>("horseId"));
            colW_HorseName.setCellValueFactory(new PropertyValueFactory<>("horseName"));
            colW_RaceId.setCellValueFactory(new PropertyValueFactory<>("raceId"));
            colW_RaceName.setCellValueFactory(new PropertyValueFactory<>("raceName"));
            colW_TrackName.setCellValueFactory(new PropertyValueFactory<>("trackName"));
            colW_RaceDate.setCellValueFactory(new PropertyValueFactory<>("raceDate"));
            colW_Prize.setCellValueFactory(new PropertyValueFactory<>("prize"));
        }

        if (winningsTable != null) {
            colTW_TrainerId.setCellValueFactory(new PropertyValueFactory<>("trainerId"));
            colTW_First.setCellValueFactory(new PropertyValueFactory<>("firstName"));
            colTW_Last.setCellValueFactory(new PropertyValueFactory<>("lastName"));
            colTW_Total.setCellValueFactory(new PropertyValueFactory<>("totalWinnings"));
            colTW_Wins.setCellValueFactory(new PropertyValueFactory<>("wins"));
            colTW_Starts.setCellValueFactory(new PropertyValueFactory<>("starts"));
        }

        if (trackTable != null) {
            colTS_Track.setCellValueFactory(new PropertyValueFactory<>("trackName"));
            colTS_Races.setCellValueFactory(new PropertyValueFactory<>("racesHeld"));
            colTS_PartTotal.setCellValueFactory(new PropertyValueFactory<>("participantsTotal"));
            colTS_PartDistinct.setCellValueFactory(new PropertyValueFactory<>("participantsDistinct"));
        }
    }

    // ===================== G1 =====================
    @FXML
    private void onBrowseByOwner() {
        String last = ownerLastField.getText() == null ? "" : ownerLastField.getText().trim();
        if (last.isEmpty()) {
            setErr(statusG1, "Enter owner last name.");
            if (ownerHorseTable != null) ownerHorseTable.setItems(FXCollections.observableArrayList());
            return;
        }
        String sql = """
            SELECT h.horseId, h.horseName, h.age,
                   CONCAT(t.fname,' ',t.lname) AS trainer
            FROM Owner o
            JOIN Owns ow   ON ow.ownerId = o.ownerId
            JOIN Horse h   ON h.horseId  = ow.horseId
            LEFT JOIN Trainer t ON t.stableId = h.stableId
            WHERE o.lname = ?
            ORDER BY h.horseName
        """;
        ObservableList<OwnerHorseRow> rows = FXCollections.observableArrayList();
        try (Connection c = Db.get(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, last);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    rows.add(new OwnerHorseRow(
                            rs.getString("horseId"),
                            rs.getString("horseName"),
                            rs.getInt("age"),
                            rs.getString("trainer")));
                }
            }
            if (ownerHorseTable != null) ownerHorseTable.setItems(rows);
            setOk(statusG1, "Loaded " + rows.size() + " horses.");
        } catch (Exception e) { setErr(statusG1, e.getMessage()); }
    }

    // ===================== G2 =====================
    @FXML
    private void onLoadWinners() {
        final String sql = """
        WITH winners AS (
          SELECT rr.raceId, rr.horseId, rr.prize
          FROM RaceResults rr
          WHERE rr.results IN ('1','first')
        )
        SELECT
            t.trainerId              AS trainerId,
            t.fname                  AS trainerFirst,
            t.lname                  AS trainerLast,
            h.horseId                AS horseId,
            h.horseName              AS horseName,
            w.raceId                 AS raceId,
            r.raceName               AS raceName,
            r.trackName              AS trackName,
            r.raceDate               AS raceDate,
            w.prize                  AS prize
        FROM winners w
        JOIN Horse   h ON h.horseId   = w.horseId
        JOIN Trainer t ON t.stableId  = h.stableId
        JOIN Race    r ON r.raceId    = w.raceId
        ORDER BY t.trainerId, r.raceDate, r.raceId, h.horseId
        """;

        ObservableList<WinnerRow> rows = FXCollections.observableArrayList();
        try (Connection c = Db.get();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                rows.add(new WinnerRow(
                        rs.getString("trainerId"),
                        rs.getString("trainerFirst"),
                        rs.getString("trainerLast"),
                        rs.getString("horseId"),
                        rs.getString("horseName"),
                        rs.getString("raceId"),
                        rs.getString("raceName"),
                        rs.getString("trackName"),
                        rs.getDate("raceDate").toLocalDate(),
                        rs.getBigDecimal("prize")
                ));
            }
            if (winnersTable != null) winnersTable.setItems(rows);
            setOk(statusG2, "Loaded " + rows.size() + " winning entries.");
        } catch (Exception e) {
            setErr(statusG2, e.getMessage());
        }
    }

    // ===================== G3 =====================
    /** FXML expects onAction="#onLoadTrainerWinnings". */
    @FXML
    private void onLoadTrainerWinnings() {
        final String sql = """
            SELECT
                t.trainerId                        AS trainerId,
                t.fname                            AS firstName,
                t.lname                            AS lastName,
                COALESCE(SUM(CASE
                    WHEN rr.results IN ('1','first') THEN rr.prize
                    ELSE 0 END), 0)                AS totalWinnings,
                COALESCE(SUM(CASE
                    WHEN rr.results IN ('1','first') THEN 1
                    ELSE 0 END), 0)                AS wins,
                COALESCE(COUNT(rr.raceId), 0)      AS starts
            FROM Trainer t
            JOIN Horse h
                ON h.stableId = t.stableId
            LEFT JOIN RaceResults rr
                ON rr.horseId = h.horseId
            GROUP BY t.trainerId, t.fname, t.lname
            ORDER BY totalWinnings DESC, wins DESC, lastName, firstName
        """;

        ObservableList<TrainerWinRow> rows = FXCollections.observableArrayList();
        try (Connection c = Db.get();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                rows.add(new TrainerWinRow(
                        rs.getString("trainerId"),
                        rs.getString("firstName"),
                        rs.getString("lastName"),
                        rs.getBigDecimal("totalWinnings"),
                        rs.getInt("wins"),
                        rs.getInt("starts")
                ));
            }
            if (winningsTable != null) winningsTable.setItems(rows);
            setOk(statusG3, "Loaded " + rows.size() + " trainers.");
        } catch (Exception e) {
            setErr(statusG3, e.getMessage());
        }
    }

    // ===================== G4 =====================
    @FXML
    private void onLoadTrackStats() {
        String sql = """
            SELECT
                r.trackName                                  AS trackName,
                COUNT(DISTINCT r.raceId)                     AS racesHeld,
                COUNT(rr.horseId)                            AS participantsTotal,
                COUNT(DISTINCT rr.horseId)                   AS participantsDistinct
            FROM Race r
            LEFT JOIN RaceResults rr ON rr.raceId = r.raceId
            GROUP BY r.trackName
            ORDER BY r.trackName
        """;

        ObservableList<TrackStatRow> rows = FXCollections.observableArrayList();
        try (Connection c = Db.get();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                rows.add(new TrackStatRow(
                        rs.getString("trackName"),
                        rs.getInt("racesHeld"),
                        rs.getInt("participantsTotal"),
                        rs.getInt("participantsDistinct")
                ));
            }
            if (trackTable != null) trackTable.setItems(rows);
            setOk(statusG4, "Loaded " + rows.size() + " tracks.");
        } catch (Exception e) { setErr(statusG4, e.getMessage()); }
    }

    // ---------- helpers ----------
    private void setOk(Label l, String msg){
        if (l != null) { l.setStyle("-fx-text-fill:#2e7d32;"); l.setText(msg); }
    }
    private void setErr(Label l, String msg){
        if (l != null) { l.setStyle("-fx-text-fill:#c62828;"); l.setText("Error: " + msg); }
    }
}
