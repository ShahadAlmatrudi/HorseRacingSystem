package com.code.horseracingsystem;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class AdminController {

    /* ---------- FXML fields (present only on their own pages) ---------- */

    // Add Race page
    @FXML private Label statusAdmin;
    @FXML private TextField raceIdField, raceNameField, trackNameField, raceDateField, raceTimeField;

    // Delete Owner page
    @FXML private TextField ownerIdDeleteField;
    @FXML private Label statusAdminDelete;

    // Move Horse page
    @FXML private TextField horseIdMoveField, newStableIdField;
    @FXML private Label statusAdminMove;

    // Approve Trainer page
    @FXML private TextField trainerIdApproveField, stableIdApproveField;
    @FXML private Label statusAdminApprove;

    // DB status (optional, if you show it on some page/header)
    @FXML private Label dbStatus;

    // Old Info page
    @FXML private TableView<OldHorseInfo> oldInfoTable;
    @FXML private TableColumn<OldHorseInfo, String>  colOldHorseId, colOldHorseName, colOldGender, colOldStable, colDeletedAt;
    @FXML private TableColumn<OldHorseInfo, Integer> colOldAge, colOldRegistration;
    @FXML private Label statusOldInfo;

    /* ---------- Navigation (wired to Back buttons) ---------- */

    @FXML private void backToAdminHome() { MainApp.showAdminHome(); }
    @FXML private void backToStart()     { MainApp.showStart(); }

    /* ---------- Old Info ---------- */

    @FXML
    private void loadOldInfo() {
        final String query =
                "SELECT horseId, horseName, age, gender, registration, stableId, deleted_at " +
                        "FROM old_info ORDER BY deleted_at DESC";


        if (oldInfoTable == null) return;

        ObservableList<OldHorseInfo> data = FXCollections.observableArrayList();

        try (Connection c = Db.get();
             PreparedStatement ps = c.prepareStatement(query);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                data.add(new OldHorseInfo(
                        rs.getString("horseId"),
                        rs.getString("horseName"),
                        rs.getInt("age"),
                        rs.getString("gender"),
                        rs.getInt("registration"),
                        rs.getString("stableId"),
                        rs.getString("deleted_at")
                ));
            }

            // Link columns (safe even if already linked)
            if (colOldHorseId != null)      colOldHorseId.setCellValueFactory(new PropertyValueFactory<>("horseId"));
            if (colOldHorseName != null)    colOldHorseName.setCellValueFactory(new PropertyValueFactory<>("horseName"));
            if (colOldAge != null)          colOldAge.setCellValueFactory(new PropertyValueFactory<>("age"));
            if (colOldGender != null)       colOldGender.setCellValueFactory(new PropertyValueFactory<>("gender"));
            if (colOldRegistration != null) colOldRegistration.setCellValueFactory(new PropertyValueFactory<>("registration"));
            if (colOldStable != null)       colOldStable.setCellValueFactory(new PropertyValueFactory<>("stableId"));
            if (colDeletedAt != null)       colDeletedAt.setCellValueFactory(new PropertyValueFactory<>("deletedAt"));

            oldInfoTable.setItems(data);
            setOk(statusOldInfo, "Loaded " + data.size() + " archived horses.");
        } catch (Exception e) {
            setErr(statusOldInfo, e.getMessage());
        }
    }

    /* ---------- Add Race ---------- */

    @FXML
    private void insertRace() {
        String id    = t(raceIdField);
        String name  = t(raceNameField);
        String track = t(trackNameField);
        String dStr  = t(raceDateField); // yyyy-MM-dd
        String tStr  = t(raceTimeField); // HH:mm or HH:mm:ss

        if (id.isBlank() || name.isBlank() || track.isBlank() || dStr.isBlank() || tStr.isBlank()) {
            setErr(statusAdmin, "⚠️ Please fill all race fields.");
            return;
        }

        java.sql.Date sqlDate;
        java.sql.Time sqlTime;
        try {
            sqlDate = java.sql.Date.valueOf(dStr);
            if (tStr.length() == 5) tStr += ":00"; // allow HH:mm
            sqlTime = java.sql.Time.valueOf(tStr);
        } catch (IllegalArgumentException badFormat) {
            setErr(statusAdmin, "❌ Date/Time format invalid. Use YYYY-MM-DD and HH:MM or HH:MM:SS.");
            return;
        }

        final String checkTrack = "SELECT 1 FROM Track WHERE trackName = ? LIMIT 1";
        final String insertSql  = "INSERT INTO Race (raceId, raceName, trackName, raceDate, raceTime) VALUES (?,?,?,?,?)";

        try (Connection c = Db.get()) {
            try (PreparedStatement chk = c.prepareStatement(checkTrack)) {
                chk.setString(1, track);
                try (ResultSet rs = chk.executeQuery()) {
                    if (!rs.next()) {
                        setErr(statusAdmin, "❌ Track '"+track+"' does not exist. Create it in Track first.");
                        return;
                    }
                }
            }
            try (PreparedStatement ps = c.prepareStatement(insertSql)) {
                ps.setString(1, id);
                ps.setString(2, name);
                ps.setString(3, track);
                ps.setDate(4, sqlDate);
                ps.setTime(5, sqlTime);
                int rows = ps.executeUpdate();
                setOk(statusAdmin, "✅ Inserted race: " + id + " (" + rows + " row).");
            }
        } catch (java.sql.SQLIntegrityConstraintViolationException dup) {
            String msg = dup.getMessage();
            if (msg != null && (msg.contains("PRIMARY") || msg.contains("Duplicate"))) {
                setErr(statusAdmin, "❌ Race ID '"+id+"' already exists. Choose a unique ID.");
            } else if (msg != null && (msg.contains("FOREIGN") || msg.toLowerCase().contains("foreign key"))) {
                setErr(statusAdmin, "❌ Invalid Track '"+track+"' (FK). Create it in Track first.");
            } else {
                setErr(statusAdmin, "⚠️ Constraint error: " + dup.getMessage());
            }
        } catch (SQLException e) {
            setErr(statusAdmin, "❌ SQL error: " + e.getMessage());
        }
    }

    /* ---------- Delete Owner (+ related) ---------- */
    @FXML
    private void deleteOwnerCascade() {
        String ownerId = t(ownerIdDeleteField);
        if (ownerId.isEmpty()) {
            setErr(statusAdminDelete, "Please enter an ownerId.");
            return;
        }

        // Call the stored procedure created in MySQL (option B)
        final String callSql = "{ CALL sp_delete_owner_cascade(?) }";

        try (Connection c = Db.get();
             java.sql.CallableStatement cs = c.prepareCall(callSql)) {

            cs.setString(1, ownerId);

            // Execute the procedure
            boolean hasResult = cs.execute();

            // Option B returns a result set ONLY when the owner doesn't exist
            if (hasResult) {
                try (ResultSet rs = cs.getResultSet()) {
                    if (rs.next()) {
                        // In option B we SELECT '... not found' AS error_message and LEAVE
                        String msg = rs.getString(1); // or rs.getString("error_message")
                        setErr(statusAdminDelete, msg);
                        return;
                    }
                }
            }

            // If we get here: procedure ran and committed successfully
            setOk(statusAdminDelete,
                    "Deleted owner '" + ownerId + "'. " +
                            "Horses exclusively owned were archived automatically.");
        } catch (SQLException e) {
            setErr(statusAdminDelete, "SQL error: " + e.getMessage());
        }
    }

    /* ---------- Move Horse ---------- */

    @FXML
    private void moveHorseToStable() {
        String horseId = t(horseIdMoveField), newStable = t(newStableIdField);
        if (horseId.isEmpty() || newStable.isEmpty()) {
            setErr(statusAdminMove,"Please enter both Horse ID and new Stable ID."); return;
        }

        final String qHorse   = "SELECT stableId FROM Horse WHERE horseId=?";
        final String qStable  = "SELECT COUNT(*) FROM Stable WHERE stableId=?";
        final String doUpdate = "UPDATE Horse SET stableId=? WHERE horseId=?";

        try (Connection c = Db.get()) {
            c.setAutoCommit(false);

            String currentStable;
            try (PreparedStatement ps = c.prepareStatement(qHorse)) {
                ps.setString(1, horseId);
                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) { c.rollback(); setErr(statusAdminMove,"Horse '"+horseId+"' not found."); return; }
                    currentStable = rs.getString("stableId");
                }
            }

            int stableCount;
            try (PreparedStatement ps = c.prepareStatement(qStable)) {
                ps.setString(1, newStable);
                try (ResultSet rs = ps.executeQuery()) { rs.next(); stableCount = rs.getInt(1); }
            }
            if (stableCount == 0) { c.rollback(); setErr(statusAdminMove,"Stable '"+newStable+"' does not exist."); return; }

            if (newStable.equals(currentStable)) {
                c.rollback(); setOk(statusAdminMove,"Horse '"+horseId+"' is already in stable '"+newStable+"'."); return;
            }

            int rows;
            try (PreparedStatement ps = c.prepareStatement(doUpdate)) {
                ps.setString(1, newStable);
                ps.setString(2, horseId);
                rows = ps.executeUpdate();
            }

            c.commit();
            setOk(statusAdminMove,"Moved horse '"+horseId+"' from "+
                    (currentStable==null? "no stable" : "'"+currentStable+"'")+
                    " to '"+newStable+"'. Rows: "+rows+".");
        } catch (Exception e) {
            setErr(statusAdminMove, e.getMessage());
        }
    }

    /* ---------- Approve Trainer ---------- */

    @FXML
    private void approveTrainerForStable() {
        String trainerId = t(trainerIdApproveField).trim();
        String stableId  = t(stableIdApproveField).trim();

        if (trainerId.isEmpty() || stableId.isEmpty()) { setErr(statusAdminApprove, "Please enter both Trainer ID and Stable ID."); return; }
        if (!trainerId.matches("[A-Za-z0-9_\\-]{3,30}") || !stableId.matches("[A-Za-z0-9_\\-]{3,30}")) {
            setErr(statusAdminApprove, "IDs should be 3–30 chars (letters, numbers, _ or -).");
            return;
        }

        final String qStable  = "SELECT COUNT(*) FROM Stable WHERE stableId = ?";
        final String qTrainer = "SELECT stableId FROM Trainer WHERE trainerId = ?";
        final String doUpdate =
                "UPDATE Trainer SET stableId = ? WHERE trainerId = ? AND (stableId IS NULL OR stableId <> ?)";

        Connection c = null;
        try {
            c = Db.get();
            c.setAutoCommit(false);

            int stableCount;
            try (PreparedStatement ps = c.prepareStatement(qStable)) {
                ps.setString(1, stableId);
                try (ResultSet rs = ps.executeQuery()) { rs.next(); stableCount = rs.getInt(1); }
            }
            if (stableCount == 0) { c.rollback(); setErr(statusAdminApprove, "Stable '" + stableId + "' does not exist."); return; }

            String currentStable;
            try (PreparedStatement ps = c.prepareStatement(qTrainer)) {
                ps.setString(1, trainerId);
                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) { c.rollback(); setErr(statusAdminApprove, "Trainer '" + trainerId + "' not found."); return; }
                    currentStable = rs.getString("stableId"); // may be null
                }
            }

            if (stableId.equals(currentStable)) {
                c.rollback(); setOk(statusAdminApprove,"Trainer '" + trainerId + "' is already in stable '" + stableId + "'."); return;
            }

            int rows;
            try (PreparedStatement ps = c.prepareStatement(doUpdate)) {
                ps.setString(1, stableId);
                ps.setString(2, trainerId);
                ps.setString(3, stableId);
                rows = ps.executeUpdate();
            }

            if (rows == 0) { c.rollback(); setErr(statusAdminApprove,"No changes applied. Please retry."); return; }

            c.commit();
            setOk(statusAdminApprove,
                    "Approved trainer '" + trainerId + "' for stable '" + stableId +
                            "'. Previous: " + (currentStable == null ? "none" : currentStable) +
                            ". Rows updated: " + rows + ".");

            if (trainerIdApproveField != null) trainerIdApproveField.clear();
            if (stableIdApproveField  != null) stableIdApproveField.clear();

        } catch (Exception e) {
            try { if (c != null) c.rollback(); } catch (Exception ignored) {}
            setErr(statusAdminApprove, e.getMessage());
            new Alert(Alert.AlertType.ERROR, e.getMessage()).show();
        } finally {
            try { if (c != null) c.setAutoCommit(true); } catch (Exception ignored) {}
        }
    }

    /* ---------- Optional: quick DB check ---------- */
    @FXML
    private void reconnect() {
        try (Connection conn = Db.get()) {
            if (dbStatus != null) {
                dbStatus.setStyle("-fx-text-fill:#2e7d32;");
                dbStatus.setText("DB: connected ✅");
            }
            System.out.println("✅ Database connected successfully!");
        } catch (Exception e) {
            if (dbStatus != null) {
                dbStatus.setStyle("-fx-text-fill:#c62828;");
                dbStatus.setText("DB: failed ❌");
            }
            System.out.println("❌ Database connection failed: " + e.getMessage());
        }
    }

    /* ---------- helpers ---------- */
    private static String t(TextField tf){ return tf==null||tf.getText()==null? "" : tf.getText().trim(); }
    private void setOk (Label l,String m){ if(l!=null){ l.setStyle("-fx-text-fill:#2e7d32;"); l.setText(m);} }
    private void setErr(Label l,String m){ if(l!=null){ l.setStyle("-fx-text-fill:#c62828;"); l.setText("Error: "+m);} }
}
