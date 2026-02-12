package com.code.horseracingsystem;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public final class Db {

    private static final String URL =
            "jdbc:mysql://localhost:3306/RACING_CLEAN?allowPublicKeyRetrieval=true&useSSL=false&serverTimezone=UTC";


    private static final String USER = "student";
    private static final String PASS = "student123";

    private Db() {}

    public static Connection get() throws SQLException {

        return DriverManager.getConnection(URL, USER, PASS);
    }
}

