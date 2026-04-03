package com.example;
import java.sql.*;
import java.util.Scanner;

public class bookTrackerApp {
    
    private static final String DB_URL = "jdbc:sqlite:C:/Users/Adam/Documents/VSCode Block 3/booktracker.db";

    public static void main(String[] args) {
        try {
            Class.forName("org.sqlite.JDBC");
        } catch (ClassNotFoundException e) {
            System.err.println("SQLite JDBC driver not found.");
            e.printStackTrace();
            return;
        }
        try (Connection conn = DriverManager.getConnection(DB_URL);
             Scanner scanner = new Scanner(System.in)) {

            System.out.println("=== Booktracker CLI Application ===");

            while (true) {
                System.out.println("\nMenu:");
                System.out.println("1. Add a user");
                System.out.println("2. Show all reading habit data for a user");
                System.out.println("3. Change the title of a book");
                System.out.println("4. Delete a record from ReadingHabit");
                System.out.println("5. Mean age of users");
                System.out.println("6. Number of users who read a specific book");
                System.out.println("7. Total pages read by all users");
                System.out.println("8. Number of users who read more than one book");
                System.out.println("9. Add 'Name' column to User table");
                System.out.println("0. Exit");
                System.out.print("Choose option: ");

                int choice;
                try {
                    choice = Integer.parseInt(scanner.nextLine().trim());
                } catch (NumberFormatException e) {
                    System.out.println("Invalid input (must be a number). Try again.");
                    continue;
                }

                switch (choice) {
                    case 1 -> addUser(conn, scanner);
                    case 2 -> showReadingHabits(conn, scanner);
                    case 3 -> changeBookTitle(conn, scanner);
                    case 4 -> deleteReadingHabit(conn, scanner);
                    case 5 -> showMeanAge(conn);
                    case 6 -> usersForSpecificBook(conn, scanner);
                    case 7 -> totalPagesRead(conn);
                    case 8 -> usersMoreThanOneBook(conn);
                    case 9 -> addNameColumn(conn);
                    case 0 -> {
                        System.out.println("Goodbye!");
                        return;
                    }
                    default -> System.out.println("Invalid option.");
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private static void addUser(Connection conn, Scanner sc) throws SQLException {
        System.out.print("userID: ");
        int userID;
        try {
            userID = Integer.parseInt(sc.nextLine().trim());
        } catch (NumberFormatException e) {
            System.out.println("Invalid userID. Must be an integer.");
            return;
        }

        System.out.print("age: ");
        int age;
        try {
            age = Integer.parseInt(sc.nextLine().trim());
        } catch (NumberFormatException e) {
            System.out.println("Invalid age. Must be an integer.");
            return;
        }

        System.out.print("gender (f/m): ");
        String gender = sc.nextLine().trim();

        String sql = "INSERT INTO User (userID, age, gender) VALUES (?, ?, ?)";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, userID);
            pstmt.setInt(2, age);
            pstmt.setString(3, gender);
            pstmt.executeUpdate();
            System.out.println("User added!");
        }
    }

    private static void showReadingHabits(Connection conn, Scanner sc) throws SQLException {
        System.out.print("Enter userID: ");
        int userID = sc.nextInt();

        String sql = "SELECT * FROM ReadingHabit WHERE userID = ?";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, userID);
            ResultSet rs = pstmt.executeQuery();
            System.out.println("Reading habits for user " + userID + ":");
            while (rs.next()) {
                System.out.printf("habitID=%d | book=%s | pages=%d | submission=%s%n",
                        rs.getInt("habitID"), rs.getString("book"),
                        rs.getInt("pagesRead"), rs.getString("submissionMoment"));
            }
        }
    }

    private static void changeBookTitle(Connection conn, Scanner sc) throws SQLException {
        System.out.print("Current book title: ");
        String oldTitle = sc.nextLine();
        System.out.print("New book title: ");
        String newTitle = sc.nextLine();

        String sql = "UPDATE ReadingHabit SET book = ? WHERE book = ?";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, newTitle);
            pstmt.setString(2, oldTitle);
            int rows = pstmt.executeUpdate();
            System.out.println(rows + " record(s) updated.");
        }
    }

    private static void deleteReadingHabit(Connection conn, Scanner sc) throws SQLException {
        System.out.print("habitID to delete: ");
        int habitID = sc.nextInt();

        String sql = "DELETE FROM ReadingHabit WHERE habitID = ?";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, habitID);
            int rows = pstmt.executeUpdate();
            System.out.println(rows + " record deleted.");
        }
    }

    private static void showMeanAge(Connection conn) throws SQLException {
        String sql = "SELECT AVG(age) AS mean FROM User";
        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            if (rs.next()) System.out.println("Mean age: " + rs.getDouble("mean"));
        }
    }

    private static void usersForSpecificBook(Connection conn, Scanner sc) throws SQLException {
        System.out.print("Book title: ");
        String book = sc.nextLine();

        String sql = "SELECT COUNT(DISTINCT userID) AS count FROM ReadingHabit WHERE book = ?";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, book);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) System.out.println("Users who read this book: " + rs.getInt("count"));
        }
    }

    private static void totalPagesRead(Connection conn) throws SQLException {
        String sql = "SELECT SUM(pagesRead) AS total FROM ReadingHabit";
        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            if (rs.next()) System.out.println("Total pages read: " + rs.getInt("total"));
        }
    }

    private static void usersMoreThanOneBook(Connection conn) throws SQLException {
        String sql = """
            SELECT COUNT(*) AS count
            FROM (SELECT userID FROM ReadingHabit GROUP BY userID HAVING COUNT(*) > 1)
            """;
        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            if (rs.next()) System.out.println("Users who read >1 book: " + rs.getInt("count"));
        }
    }

    private static void addNameColumn(Connection conn) throws SQLException {
        String sql = "ALTER TABLE User ADD COLUMN Name TEXT";
        try (Statement stmt = conn.createStatement()) {
            stmt.execute(sql);
            System.out.println("Column 'Name' added successfully.");
        } catch (SQLException e) {
            if (e.getMessage().contains("duplicate")) {
                System.out.println("Column 'Name' already exists.");
            } else throw e;
        }
    }
}
