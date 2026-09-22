package com.streetfood.util;

import java.io.InputStream; import java.sql.*; import java.util.Properties;
public final class Database {
    private static final Properties P = new Properties();
    static { try (InputStream in=Database.class.getResourceAsStream("/database.properties")) { if(in==null) throw new IllegalStateException("database.properties is missing"); P.load(in); required("db.url"); required("db.username"); required("db.password"); Class.forName("com.mysql.cj.jdbc.Driver"); } catch(Exception e) { throw new ExceptionInInitializerError(e); } }
    private Database() { }
    private static String required(String key) { String value=P.getProperty(key); if(value==null||value.isBlank()) throw new IllegalStateException(key+" must be configured in database.properties"); return value; }
    public static Connection connection() throws SQLException { return DriverManager.getConnection(required("db.url"),required("db.username"),required("db.password")); }
    public static void verifyConnection() throws SQLException { try(Connection c=connection()){if(!c.isValid(2))throw new SQLException("MySQL connection validation failed.");} }
    public static String safeConnectionDetails() { return "Database URL: "+required("db.url")+"\nDatabase username: "+required("db.username")+"\nPassword configured: "+(!required("db.password").isBlank()?"YES":"NO"); }
}
