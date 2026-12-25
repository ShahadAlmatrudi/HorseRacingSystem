package com.code.horseracingsystem;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

/** Opens connections, either to a MySQL server or to a built-in database filled with made-up records. */
public final class Database {
    private final String url;
    private final String user;
    private final String password;
    private final boolean demo;

    private Database(String url, String user, String password, boolean demo) {
        this.url = url;
        this.user = user;
        this.password = password;
        this.demo = demo;
    }

    /** Uses MySQL when RACING_DB_URL is set, and the demo database otherwise. */
    public static Database fromEnvironment() throws SQLException {
        String url = System.getenv("RACING_DB_URL");
        if (url == null || url.isBlank()) return demo("racing");
        return new Database(url, System.getenv("RACING_DB_USER"), System.getenv("RACING_DB_PASSWORD"), false);
    }

    /** A new in-memory database. It disappears when the app closes. */
    static Database demo(String name) throws SQLException {
        Database database = new Database("jdbc:h2:mem:" + name
                + ";MODE=MySQL;DATABASE_TO_LOWER=TRUE;CASE_INSENSITIVE_IDENTIFIERS=TRUE;DB_CLOSE_DELAY=-1", "sa", "", true);
        try (Connection connection = database.connect(); Statement statement = connection.createStatement()) {
            for (String file : new String[]{"schema.sql", "demo-data.sql"}) {
                for (String sql : readResource(file).split(";\\s*\\n")) if (!sql.isBlank()) statement.execute(sql);
            }
            statement.execute("CREATE ALIAS sp_delete_owner_cascade FOR \"" + DemoProcedures.class.getName() + ".deleteOwner\"");
        }
        return database;
    }

    public Connection connect() throws SQLException { return DriverManager.getConnection(url, user, password); }

    public boolean isDemo() { return demo; }

    private static String readResource(String name) {
        try (InputStream in = Database.class.getResourceAsStream(name)) {
            return new String(in.readAllBytes(), StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
