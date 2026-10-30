package com.streetfood.util;

import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

public final class Database {

    private static final Properties P = new Properties();

    static {
        try (InputStream in = Database.class.getResourceAsStream("/database.properties")) {
            if (in == null) {
                throw new IllegalStateException("database.properties is missing from classpath");
            }
            P.load(in);
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (Exception e) {
            throw new ExceptionInInitializerError(e);
        }
    }

    private Database() {}

    public static Connection connection() throws SQLException {
        String url = P.getProperty("db.url");
        String user = P.getProperty("db.username");
        String pass = P.getProperty("db.password");

        try {
            return DriverManager.getConnection(url, user, pass);
        } catch (SQLException primaryEx) {
            // Smart fallback: try alternating between 'mysql' and empty password
            try {
                String altPass = ("mysql".equalsIgnoreCase(pass)) ? "" : "mysql";
                return DriverManager.getConnection(url, user, altPass);
            } catch (SQLException fallbackEx) {
                throw primaryEx; // throw original exception if fallback also fails
            }
        }
    }
}
