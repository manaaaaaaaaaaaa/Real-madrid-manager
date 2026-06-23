package com.example.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/*
1️⃣ DATABASE CONNECTION MANAGER
2️⃣ HANDLES JDBC CONNECTION TO MYSQL (phpMyAdmin)
*/

public class DatabaseConnection {

    private static final String URL = "jdbc:mysql://localhost:3306/real_madrid_manager";
    private static final String USER = "root";
    private static final String PASSWORD = ""; // Default for XAMPP/phpMyAdmin

    private static Connection connection = null;

    public static Connection getConnection() {
        try {
            if (connection == null || connection.isClosed()) {
                // Register JDBC driver
                Class.forName("com.mysql.cj.jdbc.Driver");
                connection = DriverManager.getConnection(URL, USER, PASSWORD);
                System.out.println("✅ Connected to MySQL Database!");
            }
        } catch (ClassNotFoundException | SQLException e) {
            System.err.println("Connection Failed: " + e.getMessage());
        }
        return connection;
    }
}
