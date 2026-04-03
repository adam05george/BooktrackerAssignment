
package com.example;
import java.sql.*;
public class databaseSetup {
    public static void main(String[] args) {
        try {
            Class.forName("org.sqlite.JDBC");
        } catch (ClassNotFoundException e) {
            System.err.println("SQLite JDBC driver not found.");
            e.printStackTrace();
            return;
        }
        String url = "jdbc:sqlite:C:/Users/Adam/Documents/VSCode Block 3/booktracker.db";

        try (Connection conn = DriverManager.getConnection(url)) {
            System.out.println("Connected to SQLite database.");

            
            String createUser = "CREATE TABLE IF NOT EXISTS User (userID INTEGER PRIMARY KEY, age INTEGER, gender TEXT);";
            String createReadingHabit = """
                CREATE TABLE IF NOT EXISTS ReadingHabit (
                    habitID INTEGER PRIMARY KEY,
                    book TEXT,
                    pagesRead INTEGER,
                    submissionMoment DATETIME,
                    userID INTEGER,
                    FOREIGN KEY (userID) REFERENCES User(userID)
                );
                """;

            try (Statement stmt = conn.createStatement()) {
                stmt.execute(createUser);
                stmt.execute(createReadingHabit);
            }
            System.out.println("Tables created (or already existed).");
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
    

