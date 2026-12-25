package com.code.horseracingsystem;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

/** H2 has no SQL procedures, so the demo database runs this in place of the MySQL one. */
public final class DemoProcedures {
    private static final String ONLY_THIS_OWNER = """
            SELECT mine.horseId FROM Owns mine
            WHERE mine.ownerId = ?
              AND NOT EXISTS (SELECT 1 FROM Owns other WHERE other.horseId = mine.horseId AND other.ownerId <> mine.ownerId)
            """;

    private DemoProcedures() { }

    /** Deletes an owner and archives the horses nobody else owns. Returns an error message, or null. */
    public static String deleteOwner(Connection connection, String ownerId) throws SQLException {
        connection.createStatement().execute("CREATE LOCAL TEMPORARY TABLE IF NOT EXISTS leaving (horseId VARCHAR(30))");
        update(connection, "DELETE FROM leaving");
        update(connection, "INSERT INTO leaving " + ONLY_THIS_OWNER, ownerId);
        update(connection, """
                INSERT INTO old_info (horseId, horseName, age, gender, registration, stableId)
                SELECT horseId, horseName, age, gender, registration, stableId FROM Horse
                WHERE horseId IN (SELECT horseId FROM leaving)
                """);
        update(connection, "DELETE FROM Owns WHERE ownerId = ?", ownerId);
        update(connection, "DELETE FROM RaceResults WHERE horseId IN (SELECT horseId FROM leaving)");
        update(connection, "DELETE FROM Horse WHERE horseId IN (SELECT horseId FROM leaving)");
        int deleted = update(connection, "DELETE FROM Owner WHERE ownerId = ?", ownerId);
        return deleted == 0 ? "Owner " + ownerId + " was not found" : null;
    }

    private static int update(Connection connection, String sql, String... values) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            for (int i = 0; i < values.length; i++) statement.setString(i + 1, values[i]);
            return statement.executeUpdate();
        }
    }
}
