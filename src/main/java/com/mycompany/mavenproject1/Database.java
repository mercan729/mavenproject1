package com.mycompany.mavenproject1;

import java.sql.Connection;
import java.sql.DriverManager;

public class Database {
    public static void main(String[] args) {

        try {
            Connection connection =
                DriverManager.getConnection("jdbc:sqlite:test.db");
            System.out.println("SQLite connected successfully!");
            connection.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}