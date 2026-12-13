package com.musicplaylist.service;

import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;
import java.io.IOException;
import java.nio.file.*;
import java.util.UUID;
import java.util.concurrent.*;
import javafx.stage.FileChooser;
import java.io.File;

/** Reads actual audio duration, then copies a validated MP3 into the project. */
public class AudioImporter {
    public record ImportedAudio(String path, int duration, String title, String artist, String genre) {}
    private record Metadata(int duration, String title, String artist, String genre) {}

    public ImportedAudio importMp3(String source) throws IOException {
        Path original;
        try {
            original = Path.of(source).toAbsolutePath().normalize();
        } catch (InvalidPathException e) {
            throw new IOException("Invalid file path.", e);
        }
        if (!Files.isRegularFile(original) || !Files.isReadable(original)
                || original.getFileName() == null
                || !original.getFileName().toString().toLowerCase(java.util.Locale.ROOT).endsWith(".mp3")) {
            throw new IOException("Choose a readable MP3 file.");
        }
        Path folder = Path.of(System.getProperty("user.dir"), "music");
        Files.createDirectories(folder);
        Path target = folder.resolve(UUID.randomUUID() + ".mp3");
        try {
            Files.copy(original, target);
            Metadata metadata = inspect(target);
            String name = original.getFileName().toString();
            return new ImportedAudio(target.toString().replace('\\', '/'), metadata.duration(),
                    metadata.title().isBlank() ? name.substring(0, name.length() - 4) : metadata.title(),
                    metadata.artist(), metadata.genre());
        } catch (IOException | RuntimeException e) {
            Files.deleteIfExists(target);
            throw new IOException("Could not import MP3: " + e.getMessage(), e);
        }
    }

    private Metadata inspect(Path file) throws IOException {
        CompletableFuture<Metadata> ready = new CompletableFuture<>();
        MediaPlayer probe = AudioRuntime.call(() -> {
            Media media = new Media(file.toAbsolutePath().toUri().toString());
            MediaPlayer player = new MediaPlayer(media);
            Runnable fail = () -> ready.completeExceptionally(new IOException(
                    String.valueOf(player.getError() != null ? player.getError() : media.getError())));
            media.setOnError(fail);
            player.setOnError(fail);
            Runnable readMetadata = () -> {
                double seconds = player.getTotalDuration().toSeconds();
                if (!Double.isFinite(seconds) || seconds <= 0 || seconds > Integer.MAX_VALUE) {
                    ready.completeExceptionally(new IOException("Invalid audio duration."));
                } else {
                    ready.complete(new Metadata((int) Math.ceil(seconds),
                            value(media, "title"), value(media, "artist"), value(media, "genre")));
                }
            };
            player.setOnReady(readMetadata);
            if (player.getError() != null || media.getError() != null) fail.run();
            else if (player.getStatus() == MediaPlayer.Status.READY) readMetadata.run();
            return player;
        });
        try {
            return ready.get(20, TimeUnit.SECONDS);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IOException("Audio import interrupted.", e);
        } catch (ExecutionException | TimeoutException e) {
            throw new IOException("Could not read MP3 metadata: " + e.getMessage(), e);
        } finally {
            AudioRuntime.run(probe::dispose);
        }
    }

    private static String value(Media media, String key) {
        Object value = media.getMetadata().get(key);
        return value == null ? "" : value.toString().trim();
    }
}
