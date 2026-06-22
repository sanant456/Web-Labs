package com.weblabs.lab14;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

final class Database {
    private static final String URL = "jdbc:h2:file:./data/lab14db;AUTO_SERVER=FALSE";
    private static final String USER = "sa";
    private static final String PASSWORD = "";

    private Database() {
    }

    static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }

    static void loadDriver() {
        try {
            Class.forName("org.h2.Driver");
        } catch (ClassNotFoundException exception) {
            throw new IllegalStateException("H2 JDBC driver not found.", exception);
        }
    }
}
