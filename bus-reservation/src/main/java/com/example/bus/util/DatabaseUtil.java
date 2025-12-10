package com.example.bus.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import com.mysql.cj.jdbc.AbandonedConnectionCleanupThread;

public class DatabaseUtil {
    private static final String URL = "jdbc:mysql://localhost:3306/busdb";
    private static final String USER = "root";
    private static final String PASSWORD = "your_password"; // 🔒 replace this

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }

    // ✅ Properly clean up MySQL background threads
    public static void shutdownCleanup() {
        try {
            AbandonedConnectionCleanupThread.checkedShutdown();
            System.out.println("MySQL connections cleaned up successfully.");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}

