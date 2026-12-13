package com.musicplaylist.service;

import com.musicplaylist.model.Song;
import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;

import java.nio.file.*;
import java.sql.SQLException;
import java.util.Deque;
import java.util.LinkedList;
import java.util.Stack;

/** Real MP3 playback. The JavaFX media engine handles decoding and audio output. */
public class PlaybackService {
    private final Deque<Song> queue = new LinkedList<>();
    private final Stack<Song> history = new Stack<>();
    private final HistoryDAO historyDAO = new HistoryDAO();

    // All these fields are accessed only on the JavaFX application thread.
    private Song currentSong;
    private MediaPlayer player;
    private boolean historyRecorded;

    public void addToQueue(Song song) {
        AudioRuntime.run(() -> {
            if (isPlayable(song)) {
                queue.addLast(song);
                System.out.println("Added to playback queue: " + song.getTitle());
            }
        });
    }

    public void play(Song song) {
        AudioRuntime.run(() -> start(song, true));
    }

    public void playNext() {
        AudioRuntime.run(this::nextFromQueue);
    }

    public void playPrevious() {
        AudioRuntime.run(() -> {
            if (history.isEmpty()) {
                System.out.println("No previous song available.");
                return;
            }
            Song previous = history.pop();
            Song old = currentSong;
            if (start(previous, false) && old != null) queue.addFirst(old);
        });
    }

    private boolean isPlayable(Song song) {
        if (song == null) {
            System.out.println("No song selected.");
            return false;
        }
        if (!song.hasAudio()) {
            System.out.println("No audio attached to " + song.getTitle() + ". Use Song Library > Attach audio.");
            return false;
        }
        try {
            Path path = Path.of(song.getFilePath());
            if (Files.isRegularFile(path) && Files.isReadable(path)) return true;
        } catch (InvalidPathException ignored) { }
        System.out.println("Audio file missing or unreadable for " + song.getTitle() + ". Attach it again.");
        return false;
    }

    private boolean start(Song song, boolean rememberPrevious) {
        if (!isPlayable(song)) return false;
        final Media media;
        final MediaPlayer next;
        try {
            media = new Media(Path.of(song.getFilePath()).toAbsolutePath().toUri().toString());
            next = new MediaPlayer(media);
        } catch (RuntimeException e) {
            System.out.println("Cannot play audio: " + e.getMessage());
            return false;
        }
        if (rememberPrevious && currentSong != null) history.push(currentSong);
        releasePlayer();
        currentSong = song;
        player = next;
        historyRecorded = false;
        next.setOnPlaying(() -> {
            if (player != next) return;
            if (!historyRecorded) {
                historyRecorded = true;
                System.out.println("Now playing: " + song.getTitle() + " - " + song.getArtist());
                try {
                    historyDAO.record(song.getId());
                } catch (SQLException e) {
                    System.out.println("Could not record play: " + e.getMessage());
                }
            }
        });
        Runnable failed = () -> {
            if (player != next) return;
            System.out.println("Audio playback error: "
                    + (next.getError() == null ? media.getError() : next.getError()));
            releasePlayer();
        };
        next.setOnError(failed);
        media.setOnError(failed);
        next.setOnHalted(failed);
        next.setOnEndOfMedia(() -> {
            if (player != next) return;
            System.out.println("Finished: " + song.getTitle());
            history.push(song);
            releasePlayer();
            // Advance only through queued songs; do not start an endless loop.
            if (!queue.isEmpty()) nextFromQueue();
        });
        if (next.getError() != null || media.getError() != null) {
            failed.run();
            return false;
        }
        try {
            next.play();
        } catch (RuntimeException e) {
            System.out.println("Cannot start audio: " + e.getMessage());
            releasePlayer();
            return false;
        }
        return true;
    }

    private void nextFromQueue() {
        while (!queue.isEmpty()) {
            if (start(queue.removeFirst(), true)) return;
        }
        System.out.println("Playback queue is empty.");
    }

    public void pause() {
        AudioRuntime.run(() -> {
            if (player != null && player.getStatus() == MediaPlayer.Status.PLAYING) {
                player.pause();
                System.out.println("Playback paused.");
            } else System.out.println("No active playback to pause.");
        });
    }

    public void resume() {
        AudioRuntime.run(() -> {
            if (player != null && player.getStatus() == MediaPlayer.Status.PAUSED) {
                player.play();
                System.out.println("Playback resumed.");
            } else System.out.println("Playback is not paused.");
        });
    }

    public void stop() {
        AudioRuntime.run(() -> {
            releasePlayer();
            System.out.println("Playback stopped.");
        });
    }

    private void releasePlayer() {
        MediaPlayer old = player;
        player = null; // Ignore late callbacks belonging to this player.
        currentSong = null;
        historyRecorded = false;
        if (old != null) {
            try {
                old.stop();
            } finally {
                old.dispose();
            }
        }
    }

    public void showStatus() {
        AudioRuntime.run(() -> {
            System.out.println("\n===== PLAYBACK STATUS =====");
            if (player == null) {
                System.out.println("State: STOPPED");
            } else {
                System.out.println("Song: " + currentSong.getTitle() + " - " + currentSong.getArtist());
                System.out.println("State: " + player.getStatus());
                System.out.println("Position: " + formatTime(player.getCurrentTime().toSeconds())
                        + " / " + formatTime(player.getTotalDuration().toSeconds()));
            }
        });
    }

    public static String formatTime(double seconds) {
        if (!Double.isFinite(seconds)) return "--:--";
        long time = Math.max(0, (long) seconds);
        return String.format("%02d:%02d", time / 60, time % 60);
    }

    public void removeSong(int id) {
        AudioRuntime.run(() -> {
            queue.removeIf(song -> song.getId() == id);
            history.removeIf(song -> song.getId() == id);
            if (currentSong != null && currentSong.getId() == id) releasePlayer();
        });
    }

    public void refreshAudio(int id, String path, int duration) {
        AudioRuntime.run(() -> {
            for (Song song : queue) if (song.getId() == id) song.attachAudio(path, duration);
            for (Song song : history) if (song.getId() == id) song.attachAudio(path, duration);
        });
    }

    public void showQueue() {
        AudioRuntime.run(() -> {
            System.out.println("\n===== PLAYBACK QUEUE =====");
            if (queue.isEmpty()) System.out.println("Queue is empty.");
            else for (Song song : queue) System.out.println(song);
        });
    }
}
