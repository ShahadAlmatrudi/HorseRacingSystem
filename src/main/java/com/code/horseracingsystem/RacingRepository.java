package com.code.horseracingsystem;

import com.code.horseracingsystem.Records.ArchivedHorse;
import com.code.horseracingsystem.Records.Horse;
import com.code.horseracingsystem.Records.Option;
import com.code.horseracingsystem.Records.Totals;
import com.code.horseracingsystem.Records.TrackTotal;
import com.code.horseracingsystem.Records.TrainerTotal;
import com.code.horseracingsystem.Records.Win;

import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Time;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

/** Every query and update the app makes. Values are always passed as parameters, never joined into the SQL. */
public final class RacingRepository {
    private final Database database;

    public RacingRepository(Database database) { this.database = database; }

    // ---------- reading ----------

    public Totals totals() throws SQLException {
        return query("""
                SELECT (SELECT COUNT(*) FROM Horse) AS horses, (SELECT COUNT(*) FROM Trainer) AS trainers,
                       (SELECT COUNT(*) FROM Race) AS races, (SELECT COALESCE(SUM(prize), 0) FROM RaceResults) AS prizes
                """, row -> new Totals(row.getInt("horses"), row.getInt("trainers"),
                row.getInt("races"), row.getBigDecimal("prizes"))).get(0);
    }

    /** All horses. A horse with several owners appears once, with the owners listed together. */
    public List<Horse> horses() throws SQLException {
        return query("""
                SELECT h.horseId, h.horseName, h.age, h.gender, h.stableId,
                       GROUP_CONCAT(o.lname ORDER BY o.lname SEPARATOR ', ') AS owners
                FROM Horse h
                LEFT JOIN Owns ow ON ow.horseId = h.horseId
                LEFT JOIN Owner o ON o.ownerId = ow.ownerId
                GROUP BY h.horseId, h.horseName, h.age, h.gender, h.stableId
                ORDER BY h.horseName
                """, row -> new Horse(row.getString("horseId"), row.getString("horseName"), row.getInt("age"),
                row.getString("gender"), text(row, "stableId"), text(row, "owners")));
    }

    public List<Win> wins() throws SQLException {
        return query("""
                SELECT r.raceDate, r.raceName, r.trackName, h.horseName,
                       CONCAT(t.fname, ' ', t.lname) AS trainer, rr.prize
                FROM RaceResults rr
                JOIN Race r ON r.raceId = rr.raceId
                JOIN Horse h ON h.horseId = rr.horseId
                LEFT JOIN Trainer t ON t.stableId = h.stableId
                WHERE rr.results IN ('1', 'first')
                ORDER BY r.raceDate DESC, r.raceId, t.trainerId
                """, row -> new Win(row.getDate("raceDate").toLocalDate(), row.getString("raceName"),
                row.getString("trackName"), row.getString("horseName"), text(row, "trainer"), row.getBigDecimal("prize")));
    }

    public List<TrainerTotal> trainers() throws SQLException {
        return query("""
                SELECT CONCAT(t.fname, ' ', t.lname) AS name, t.stableId,
                       COALESCE(SUM(CASE WHEN rr.results IN ('1', 'first') THEN rr.prize ELSE 0 END), 0) AS winnings,
                       COALESCE(SUM(CASE WHEN rr.results IN ('1', 'first') THEN 1 ELSE 0 END), 0) AS wins,
                       COUNT(rr.raceId) AS starts
                FROM Trainer t
                LEFT JOIN Horse h ON h.stableId = t.stableId
                LEFT JOIN RaceResults rr ON rr.horseId = h.horseId
                GROUP BY t.trainerId, t.fname, t.lname, t.stableId
                ORDER BY winnings DESC, wins DESC, t.lname
                """, row -> new TrainerTotal(row.getString("name"), text(row, "stableId"),
                row.getBigDecimal("winnings"), row.getInt("wins"), row.getInt("starts")));
    }

    public List<TrackTotal> tracks() throws SQLException {
        return query("""
                SELECT tr.trackName, COUNT(DISTINCT r.raceId) AS races, COUNT(rr.horseId) AS entries,
                       COUNT(DISTINCT rr.horseId) AS horses
                FROM Track tr
                LEFT JOIN Race r ON r.trackName = tr.trackName
                LEFT JOIN RaceResults rr ON rr.raceId = r.raceId
                GROUP BY tr.trackName
                ORDER BY races DESC, tr.trackName
                """, row -> new TrackTotal(row.getString("trackName"), row.getInt("races"),
                row.getInt("entries"), row.getInt("horses")));
    }

    public List<ArchivedHorse> archive() throws SQLException {
        return query("""
                SELECT horseId, horseName, age, gender, stableId, deleted_at FROM old_info ORDER BY deleted_at DESC
                """, row -> new ArchivedHorse(row.getString("horseId"), row.getString("horseName"), row.getInt("age"),
                row.getString("gender"), text(row, "stableId"), text(row, "deleted_at").replaceAll("\\.\\d+$", "")));
    }

    // ---------- choices for the forms ----------

    public List<Option> trackOptions() throws SQLException {
        return options("SELECT trackName AS id, trackName AS label FROM Track ORDER BY trackName");
    }

    public List<Option> stableOptions() throws SQLException {
        return options("SELECT stableId AS id, stableId AS label FROM Stable ORDER BY stableId");
    }

    public List<Option> horseOptions() throws SQLException {
        return options("SELECT horseId AS id, CONCAT(horseName, ', now in ', COALESCE(stableId, 'no stable')) AS label "
                + "FROM Horse ORDER BY horseName");
    }

    public List<Option> trainerOptions() throws SQLException {
        return options("SELECT trainerId AS id, CONCAT(fname, ' ', lname, ', now in ', COALESCE(stableId, 'no stable')) AS label "
                + "FROM Trainer ORDER BY lname");
    }

    public List<Option> ownerOptions() throws SQLException {
        return options("SELECT ownerId AS id, CONCAT(lname, ' (', ownerId, ')') AS label FROM Owner ORDER BY lname");
    }

    /** The horses that would be archived if this owner were deleted. */
    public List<String> horsesOnlyOwnedBy(String ownerId) throws SQLException {
        return query("""
                SELECT h.horseName FROM Owns mine JOIN Horse h ON h.horseId = mine.horseId
                WHERE mine.ownerId = ?
                  AND NOT EXISTS (SELECT 1 FROM Owns other
                                  WHERE other.horseId = mine.horseId AND other.ownerId <> mine.ownerId)
                ORDER BY h.horseName
                """, row -> row.getString("horseName"), ownerId);
    }

    // ---------- changing ----------

    public void addRace(String id, String name, String track, LocalDate date, LocalTime time) throws SQLException {
        if (!query("SELECT raceId FROM Race WHERE raceId = ?", row -> row.getString(1), id).isEmpty()) {
            throw new IllegalArgumentException("Race ID " + id + " is already used. Choose another one.");
        }
        update("INSERT INTO Race (raceId, raceName, trackName, raceDate, raceTime) VALUES (?, ?, ?, ?, ?)",
                id, name, track, Date.valueOf(date), Time.valueOf(time));
    }

    public void moveHorse(String horseId, String stableId) throws SQLException {
        requireOne(update("UPDATE Horse SET stableId = ? WHERE horseId = ?", stableId, horseId), "horse");
    }

    public void approveTrainer(String trainerId, String stableId) throws SQLException {
        requireOne(update("UPDATE Trainer SET stableId = ? WHERE trainerId = ?", stableId, trainerId), "trainer");
    }

    /** Runs the stored procedure in one transaction, so a failure leaves everything as it was. */
    public void deleteOwner(String ownerId) throws SQLException {
        try (Connection connection = database.connect()) {
            connection.setAutoCommit(false);
            try (CallableStatement call = connection.prepareCall("{ CALL sp_delete_owner_cascade(?) }")) {
                call.setString(1, ownerId);
                // The procedure only answers with text when something was wrong
                if (call.execute()) {
                    try (ResultSet answer = call.getResultSet()) {
                        if (answer.next() && answer.getString(1) != null) {
                            throw new IllegalArgumentException(answer.getString(1));
                        }
                    }
                }
                connection.commit();
            } catch (SQLException | RuntimeException e) {
                connection.rollback();
                throw e;
            }
        }
    }

    // ---------- helpers ----------

    private interface RowReader<T> { T read(ResultSet row) throws SQLException; }

    private List<Option> options(String sql) throws SQLException {
        return query(sql, row -> new Option(row.getString("id"), row.getString("label")));
    }

    private <T> List<T> query(String sql, RowReader<T> reader, Object... values) throws SQLException {
        try (Connection connection = database.connect();
             PreparedStatement statement = prepare(connection, sql, values);
             ResultSet rows = statement.executeQuery()) {
            List<T> result = new ArrayList<>();
            while (rows.next()) result.add(reader.read(rows));
            return result;
        }
    }

    private int update(String sql, Object... values) throws SQLException {
        try (Connection connection = database.connect();
             PreparedStatement statement = prepare(connection, sql, values)) {
            return statement.executeUpdate();
        }
    }

    private static PreparedStatement prepare(Connection connection, String sql, Object... values) throws SQLException {
        PreparedStatement statement = connection.prepareStatement(sql);
        for (int i = 0; i < values.length; i++) statement.setObject(i + 1, values[i]);
        return statement;
    }

    private static void requireOne(int changed, String what) {
        if (changed != 1) throw new IllegalArgumentException("That " + what + " no longer exists.");
    }

    private static String text(ResultSet row, String column) throws SQLException {
        String value = row.getString(column);
        return value == null ? "" : value;
    }
}
