
package com.musicplaylist;

import com.musicplaylist.db.DatabaseSetup;
import com.musicplaylist.model.Playlist;
import com.musicplaylist.model.Song;
import com.musicplaylist.service.HistoryDAO;
import com.musicplaylist.service.AudioRuntime;
import com.musicplaylist.service.AudioImporter;
import com.musicplaylist.service.PlaybackService;
import com.musicplaylist.service.PlaylistFileManager;
import com.musicplaylist.service.PlaylistUndoService;
import com.musicplaylist.service.SongDAO;
import com.musicplaylist.service.SongSearchService;

import javafx.stage.FileChooser;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.NoSuchElementException;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class Main {

    private static final Scanner input = new Scanner(System.in);

    private static final SongDAO songDAO = new SongDAO();
    private static final HistoryDAO historyDAO = new HistoryDAO();
    private static final PlaybackService playback = new PlaybackService();
    private static final AudioImporter importer = new AudioImporter();

    private static final Playlist playlist =
            new Playlist("My Playlist");

    private static final PlaylistUndoService undoService =
            new PlaylistUndoService();

    private static final SongSearchService searchService =
            new SongSearchService();

    private static final PlaylistFileManager fileManager =
            new PlaylistFileManager();

    public static void main(String[] args) {

        try {
            DatabaseSetup.createTables();
        } catch (SQLException e) {
            System.out.println("Database connection failed: " + e.getMessage());
            System.out.println("Check MySQL configuration.");
            return;
        }

        try {
            AudioRuntime.start();
        } catch (RuntimeException | LinkageError e) {
            System.out.println("Could not initialize JavaFX audio: " + e.getMessage());
            System.out.println("Run on a desktop with compatible audio and JavaFX libraries.");
            return;
        }

        try {
            boolean running = true;

            while (running) {
                showHomeMenu();
                int choice = readInt("Choose: ");

                try {
                    switch (choice) {
                        case 1: songLibraryMenu(); break;
                        case 2: playlistMenu(); break;
                        case 3: playerMenu(); break;
                        case 4: historyMenu(); break;
                        case 0:
                            running = false;
                            break;
                        default: System.out.println("Invalid choice.");
                    }
                } catch (SQLException e) {
                    System.out.println("Database operation failed: " + e.getMessage());
                } catch (IOException e) {
                    System.out.println("File operation failed: " + e.getMessage());
                } catch (IllegalStateException e) {
                    System.out.println("Operation failed: " + e.getMessage());
                }
            }

        } catch (NoSuchElementException e) {
            System.out.println("\nInput closed.");
        } finally {
            try {
                playback.stop();
            } finally {
                AudioRuntime.shutdown();
            }
        }
        System.out.println("Thank you for using Music Playlist Engine!");
    }

    private static void showHomeMenu() {
        System.out.println("\n========== MUSIC PLAYLIST ENGINE =========="
                + "\n1. Song Library"
                + "\n2. My Playlist"
                + "\n3. Music Player"
                + "\n4. Listening History"
                + "\n0. Exit"
                + "\n===========================================");
    }

    private static void songLibraryMenu() throws SQLException, IOException {
        while (true) {
            System.out.println("\n----- SONG LIBRARY -----"
                    + "\n1. Import audio file"
                    + "\n2. View all songs"
                    + "\n3. Search songs"
                    + "\n4. Filter by genre"
                    + "\n5. Song recommendations"
                    + "\n6. Sort by artist and title"
                    + "\n7. Delete song"
                    + "\n8. Attach audio to existing song"
                    + "\n0. Back to Home");

            int choice = readInt("Choose: ");

            switch (choice) {
                case 1: addSong(); break;
                case 2: showSongs(); break;
                case 3: searchSongs(); break;
                case 4: filterSongsByGenre(); break;
                case 5: showRecommendations(); break;
                case 6: sortByArtistAndTitle(); break;
                case 7: deleteSong(); break;
                case 8: attachAudio(); break;
                case 0: return;
                default: System.out.println("Invalid choice.");
            }
        }
    }

    private static void playlistMenu() throws SQLException, IOException {
        while (true) {
            System.out.println("\n----- MY PLAYLIST -----"
                    + "\n1. View playlist"
                    + "\n2. Add song"
                    + "\n3. Remove song"
                    + "\n4. Undo last change"
                    + "\n5. Shuffle"
                    + "\n6. Sort by title"
                    + "\n7. Sort by artist"
                    + "\n8. Save playlist"
                    + "\n9. Load playlist"
                    + "\n0. Back to Home");

            int choice = readInt("Choose: ");

            switch (choice) {
                case 1: showPlaylist(); break;
                case 2: addToPlaylist(); break;
                case 3: removeSongFromPlaylist(); break;
                case 4: undoPlaylistChange(); break;
                case 5:
                    undoService.saveState(playlist);
                    playlist.shuffle();
                    System.out.println("Playlist shuffled.");
                    break;
                case 6:
                    undoService.saveState(playlist);
                    playlist.sortByTitle();
                    System.out.println("Sorted by title.");
                    break;
                case 7:
                    undoService.saveState(playlist);
                    playlist.sortByArtist();
                    System.out.println("Sorted by artist.");
                    break;
                case 8: savePlaylist(); break;
                case 9: loadPlaylist(); break;
                case 0: return;
                default: System.out.println("Invalid choice.");
            }
        }
    }

    private static void playerMenu() throws SQLException {
        while (true) {
            System.out.println("\n----- MUSIC PLAYER -----"
                    + "\n1. Play song by ID"
                    + "\n2. Play next song from playlist"
                    + "\n3. Play previous song from playlist"
                    + "\n4. Pause"
                    + "\n5. Resume"
                    + "\n6. Stop"
                    + "\n7. Queue options"
                    + "\n8. Playback status"
                    + "\n0. Back to Home");

            int choice = readInt("Choose: ");
            switch (choice) {
                case 1: playSongById(); break;
                case 2: playNextFromPlaylist(); break;
                case 3: playPreviousFromPlaylist(); break;
                case 4: playback.pause(); break;
                case 5: playback.resume(); break;
                case 6: playback.stop(); break;
                case 7: queueMenu(); break;
                case 8: playback.showStatus(); break;
                case 0: return;
                default: System.out.println("Invalid choice.");
            }
        }
    }

    private static void playSongById() throws SQLException {
        Song song = songDAO.getById(readInt("Song ID: "));
        if (song == null) System.out.println("Song ID not found.");
        else playback.play(song);
    }

    private static void queueMenu() throws SQLException {
        while (true) {
            System.out.println("\n----- PLAYBACK QUEUE -----"
                    + "\n1. Add song to queue"
                    + "\n2. Play next from queue"
                    + "\n3. Play previous from queue"
                    + "\n4. View queue"
                    + "\n0. Back to Music Player");

            int choice = readInt("Choose: ");

            switch (choice) {
                case 1: addToPlaybackQueue(); break;
                case 2: playNextFromQueue(); break;
                case 3: playPreviousFromQueue(); break;
                case 4: playback.showQueue(); break;
                case 0: return;
                default: System.out.println("Invalid choice.");
            }
        }
    }

    private static void historyMenu() throws SQLException {
        while (true) {
            System.out.println("\n----- LISTENING HISTORY -----"
                    + "\n1. Recent history"
                    + "\n2. Most played songs"
                    + "\n0. Back to Home");

            int choice = readInt("Choose: ");

            switch (choice) {
                case 1: showHistory(); break;
                case 2: showMostPlayed(); break;
                case 0: return;
                default: System.out.println("Invalid choice.");
            }
        }
    }

    // Opens the operating system's file picker; the rest of the app is terminal-based.
    private static String chooseAudioPath() {
        System.out.println("Select an MP3 file in the file selection window.");

        File selectedFile = AudioRuntime.call(() -> {
            FileChooser chooser = new FileChooser();
            chooser.setTitle("Select MP3 file");
            chooser.getExtensionFilters().add(
                    new FileChooser.ExtensionFilter("MP3 audio", "*.mp3", "*.MP3")
            );
            return chooser.showOpenDialog(null);
        });

        if (selectedFile == null) {
            System.out.println("File selection cancelled.");
            return null;
        }

        System.out.println("Selected: " + selectedFile.getName());
        return selectedFile.getAbsolutePath();
    }

    private static String readDetails(String label, String fallback) {
        System.out.print(label + (fallback.isBlank() ? "" : " [" + fallback + "]") + ": ");
        String value = input.nextLine().trim();
        return value.isEmpty() ? fallback : value;
    }

    private static void addSong() throws SQLException, IOException {
        String path = chooseAudioPath();
        if (path == null) return;

        AudioImporter.ImportedAudio audio = importer.importMp3(path);
        boolean saved = false;
        try {
            System.out.println("Duration detected: " + PlaybackService.formatTime(audio.duration()));
            String title = readDetails("Title", audio.title());
            String artist = readDetails("Artist", audio.artist().isBlank() ? "Unknown" : audio.artist());
            String genre = readDetails("Genre", audio.genre().isBlank() ? "Unknown" : audio.genre());
            if (title.isBlank() || artist.isBlank() || genre.isBlank()
                    || title.length() > 150 || artist.length() > 150 || genre.length() > 80
                    || title.contains("\t") || artist.contains("\t") || genre.contains("\t")) {
                System.out.println("Enter valid details (title/artist up to 150, genre up to 80 characters; no tabs).");
                return;
            }
            Song song = new Song(0, title, artist, audio.duration(), genre, audio.path());
            System.out.println("Added: " + songDAO.add(song));
            saved = true;
        } finally {
            if (!saved) Files.deleteIfExists(Path.of(audio.path()));
        }
    }

    private static void attachAudio() throws SQLException, IOException {
        int id = readInt("Existing song ID: ");
        Song existing = songDAO.getById(id);
        if (existing == null) {
            System.out.println("Song ID not found.");
            return;
        }
        if (existing.hasAudio()) {
            System.out.print("Replace currently attached audio? (y/N): ");
            if (!input.nextLine().trim().equalsIgnoreCase("y")) return;
        }
        String path = chooseAudioPath();
        if (path == null) return;

        AudioImporter.ImportedAudio audio = importer.importMp3(path);
        boolean saved = false;
        try {
            saved = songDAO.attachAudio(id, audio.path(), audio.duration());
            if (!saved) {
                System.out.println("Song ID not found.");
                return;
            }
            playlist.refreshAudio(id, audio.path(), audio.duration());
            undoService.refreshAudio(id, audio.path(), audio.duration());
            playback.refreshAudio(id, audio.path(), audio.duration());
            System.out.println("Audio attached. Duration: " + PlaybackService.formatTime(audio.duration()));
        } finally {
            if (!saved) Files.deleteIfExists(Path.of(audio.path()));
        }
    }

    private static void showSongs() throws SQLException {
        printSongs(songDAO.getAll());
    }

    private static void searchSongs() throws SQLException {

        System.out.print("Search title/artist: ");
        String keyword = input.nextLine().trim();

        printSongs(songDAO.search(keyword));
    }

    private static void deleteSong() throws SQLException {

        int id = readInt("Song ID to delete: ");

        boolean deleted = songDAO.delete(id);

        if (deleted) {

            playlist.removeAll(id);
            playback.removeSong(id);
            undoService.removeSong(id);

            System.out.println("Song deleted successfully.");
            System.out.println("Song removed from playlist, playback and undo history.");

        } else {
            System.out.println("Song ID not found.");
        }
    }

    private static void addToPlaylist() throws SQLException {

        int id = readInt("Song ID to add: ");

        for (Song song : songDAO.getAll()) {

            if (song.getId() == id) {

                undoService.saveState(playlist);
                playlist.addSong(song);

                System.out.println("Added to playlist.");
                return;
            }
        }

        System.out.println("Song ID not found.");
    }

    private static void showPlaylist() {

        System.out.println("\n" + playlist.getName());
        printSongs(playlist.getSongs());
    }

    private static void playNextFromPlaylist() throws SQLException {
        play(playlist.next());
    }

    private static void playPreviousFromPlaylist() throws SQLException {
        play(playlist.previous());
    }

    private static void play(Song song) throws SQLException {

        playback.play(song == null ? null : songDAO.getById(song.getId()));
    }

    private static void removeSongFromPlaylist() {

        int id = readInt("Song ID to remove: ");

        boolean found = false;

        for (Song song : playlist.getSongs()) {

            if (song.getId() == id) {
                found = true;
                break;
            }
        }

        if (found) {

            undoService.saveState(playlist);
            playlist.removeSong(id);

            System.out.println("Song removed from playlist.");

        } else {
            System.out.println("Song not found in playlist.");
        }
    }

    private static void undoPlaylistChange() {

        if (undoService.undo(playlist)) {
            System.out.println("Last playlist change undone.");
        } else {
            System.out.println("No previous change to undo.");
        }
    }

    private static void addToPlaybackQueue() throws SQLException {

        int id = readInt("Enter song ID: ");

        for (Song song : songDAO.getAll()) {

            if (song.getId() == id) {
                playback.addToQueue(song);
                return;
            }
        }

        System.out.println("Song ID not found.");
    }

    private static void playNextFromQueue() {
        playback.playNext();
    }

    private static void playPreviousFromQueue() {
        playback.playPrevious();
    }

    private static void showHistory() throws SQLException {

        List<String> history = historyDAO.getRecent();

        if (history.isEmpty()) {
            System.out.println("No listening history yet.");
        } else {
            for (String row : history) {
                System.out.println(row);
            }
        }
    }

    private static void filterSongsByGenre() throws SQLException {

        System.out.print("Enter genre: ");
        String genre = input.nextLine().trim();

        if (genre.isEmpty()) {
            System.out.println("Please enter a genre.");
            return;
        }

        printSongs(songDAO.filterByGenre(genre));
    }

    private static void showRecommendations() throws SQLException {

        int id = readInt("Enter song ID for recommendations: ");

        List<Song> recommendations =
                songDAO.getRecommendations(id);

        System.out.println("\n===== RECOMMENDED SONGS =====");

        if (recommendations.isEmpty()) {
            System.out.println("No similar songs found.");
        } else {
            printSongs(recommendations);
        }
    }

    private static void sortByArtistAndTitle() throws SQLException {

        List<Song> songs =
                searchService.sortByArtistAndTitle(songDAO.getAll());

        System.out.println("\n===== SORTED BY ARTIST AND TITLE =====");
        printSongs(songs);
    }

    private static void savePlaylist() throws IOException {

        if (playlist.getSongs().isEmpty()) {
            System.out.println("Playlist is empty.");
            return;
        }

        System.out.print("Enter file name (example: myplaylist.txt): ");
        String fileName = input.nextLine().trim();

        if (fileName.isEmpty()) {
            System.out.println("File name cannot be empty.");
            return;
        }

        fileManager.savePlaylist(playlist.getSongs(), fileName);

        System.out.println("Playlist saved successfully.");
    }

    private static void loadPlaylist() throws IOException, SQLException {

        System.out.print("Enter file name to load: ");
        String fileName = input.nextLine().trim();

        if (fileName.isEmpty()) {
            System.out.println("File name cannot be empty.");
            return;
        }

        List<Song> loadedSongs = fileManager.loadPlaylist(fileName);

        if (loadedSongs.isEmpty()) {
            System.out.println("No valid songs found in file.");
            return;
        }

        List<Song> databaseSongs = songDAO.getAll();
        List<Song> validSongs = new ArrayList<>();

        for (Song loadedSong : loadedSongs) {

            boolean exists = false;

            for (Song databaseSong : databaseSongs) {

                if (loadedSong.getId() == databaseSong.getId()) {
                    validSongs.add(databaseSong);
                    exists = true;
                    break;
                }
            }

            if (!exists) {
                System.out.println("Skipped deleted song: " + loadedSong.getTitle());
            }
        }

        if (validSongs.isEmpty()) {
            System.out.println("No existing songs found in the database.");
            return;
        }

        undoService.saveState(playlist);
        playlist.restoreSongs(validSongs);

        System.out.println("Playlist loaded successfully.");
        printSongs(playlist.getSongs());
    }

    private static void showMostPlayed() throws SQLException {

        List<String> songs = historyDAO.getMostPlayed();

        System.out.println("\n===== MOST PLAYED SONGS =====");

        if (songs.isEmpty()) {
            System.out.println("No listening data available.");
        } else {
            for (String song : songs) {
                System.out.println(song);
            }
        }
    }

    private static void printSongs(List<Song> songs) {

        if (songs.isEmpty()) {
            System.out.println("No songs found.");
        } else {
            for (Song song : songs) {
                System.out.println(song);
            }
        }
    }

    private static int readInt(String prompt) {

        while (true) {

            System.out.print(prompt);

            try {
                return Integer.parseInt(input.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("Please enter a number.");
            }
        }
    }
}
