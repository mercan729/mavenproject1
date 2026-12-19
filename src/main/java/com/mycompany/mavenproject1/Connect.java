/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.mavenproject1;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
/**
 *
 * @author User
 */
public class Connect implements AutoCloseable {
    private static final String DEFAULT_URL = "jdbc:sqlite:library.db";
    private Connection conn;
    public Connection getConnection() throws SQLException {
        if (conn == null || conn.isClosed()) {
            conn = DriverManager.getConnection(DEFAULT_URL);
            // SQLite does not enforce foreign keys unless enabled per connection.
            try (java.sql.Statement statement = conn.createStatement()) {
                statement.execute("PRAGMA foreign_keys = ON");
            }
        }
        return conn;
    }
    @Override
    public void close() throws SQLException {
        if (conn != null && !conn.isClosed()) {
            conn.close();
        }
    }
}