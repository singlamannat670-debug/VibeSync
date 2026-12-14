
package com.musicplaylist.model;

public class Song {
    private int id;
    private String title;
    private String artist;
    private int durationSeconds;
    private String genre;
    private String filePath;
    public Song(int id, String title, String artist, int durationSeconds, String genre) {
        this(id, title, artist, durationSeconds, genre, null);
    }
    
    public Song(int id, String title, String artist, int durationSeconds, String genre, String filePath) {
        this.id = id;
        this.title = title;
        this.artist = artist;
        this.durationSeconds = durationSeconds;
        this.genre = genre;
        this.filePath = filePath;
    }

    public Song(String title, String artist, int durationSeconds, String genre) {
        this(0, title, artist, durationSeconds, genre);
    }

    public Song(int id, String title, String artist, int durationSeconds) {
        this(id, title, artist, durationSeconds, "Unknown");
    }

    public Song(String title, String artist, int durationSeconds) {
        this(0, title, artist, durationSeconds, "Unknown");
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public String getArtist() {
        return artist;
    }

    public int getDurationSeconds() {
        return durationSeconds;
    }

    public String getGenre() {
        return genre;
    }

    public String getFilePath() { return filePath; }

    public boolean hasAudio() { return filePath != null && !filePath.isBlank(); }

    public void attachAudio(String path, int duration) {
        filePath = path;
        durationSeconds = duration;
    }

    @Override
    public String toString() {
        return id + ". " + title + " - " + artist
                + " (" + durationSeconds + " sec) | Genre: " + genre
                + (hasAudio() ? " | Audio: MP3" : " | No audio attached");
    }
}
