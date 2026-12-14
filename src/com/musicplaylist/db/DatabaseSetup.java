package com.musicplaylist.db;
import java.sql.*;
public class DatabaseSetup {
    public static void createTables() throws SQLException {
        try (Connection c = DBConnection.getConnection();
             Statement s = c.createStatement()) {
            s.executeUpdate("CREATE TABLE IF NOT EXISTS songs ("
                    + "id INT AUTO_INCREMENT PRIMARY KEY, title VARCHAR(150) NOT NULL, "
                    + "artist VARCHAR(150) NOT NULL, duration_seconds INT NOT NULL, "
                    + "genre VARCHAR(80) DEFAULT 'Unknown', file_path VARCHAR(1024))");
            s.executeUpdate("CREATE TABLE IF NOT EXISTS play_history ("
                    + "id INT AUTO_INCREMENT PRIMARY KEY, song_id INT NOT NULL, "
                    + "played_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP, "
                    + "FOREIGN KEY (song_id) REFERENCES songs(id) ON DELETE CASCADE)");
            // Migrate old practical databases without deleting songs or history.
            addColumn(s, "ALTER TABLE songs ADD COLUMN genre VARCHAR(80) DEFAULT 'Unknown'");
            addColumn(s, "ALTER TABLE songs ADD COLUMN file_path VARCHAR(1024)");
        }
        
    }
    private static void addColumn(Statement s, String sql) throws SQLException {
        try {
            s.executeUpdate(sql);
        } catch (SQLException e) {
            if (e.getErrorCode() != 1060) throw e; // already exists
        }
    }
}