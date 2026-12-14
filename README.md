# Music Playlist Engine

Music Playlist Engine is a terminal-based Java application for managing a song library, creating a playlist and playing local MP3 files. It uses MySQL and JDBC to store song details and listening history, and JavaFX MediaPlayer for audio playback.

## Features

### Song Library
- Import MP3 files using a file-selection window.
- Detect song duration and available metadata automatically.
- View, search, filter and sort songs.
- Get song recommendations based on artist and genre.
- Delete songs and attach audio to existing song records.

### My Playlist
- Add, view and remove songs.
- Undo playlist changes.
- Shuffle songs and sort by title or artist.
- Save and load playlists using text files.

### Music Player
- Play a song by its ID.
- Play the next or previous song from the playlist.
- Pause, resume and stop playback.
- Manage the playback queue and view playback status.

### Listening History
- View recently played songs.
- View the most-played songs.

## Technologies Used

- Java 17 or later
- MySQL and JDBC
- JavaFX MediaPlayer and FileChooser
- ArrayList, Stack, Queue and LinkedList
- Java file handling

## Project Structure

```text
MusicPlaylist/
├── src/com/musicplaylist/
│   ├── Main.java
│   ├── db/
│   ├── model/
│   └── service/
├── database/
│   └── create_database.sql
├── lib/
│   ├── javafx/
│   ├── licenses/
│   └── JDBC and supporting JAR files
├── run.bat
├── .gitignore
└── README.md
```

The application stores imported audio in the `music/` folder. The `out/` folder is created during compilation.

## Requirements

- 64-bit Windows and a 64-bit Java JDK 17 or later.
- MySQL Server installed and running.
- MySQL Workbench or another MySQL client to execute the database script.
- Local MP3 files for audio playback.

The required external JAR libraries are included in the `lib/` folder. Ensure all project files are present in the same folder before running the application.

## Setup and Run

### 1. Open the project

Clone or download the complete repository and open the project folder in VS Code.

### 2. Set up MySQL

Start MySQL Server. Open `database/create_database.sql` in MySQL Workbench and execute the script to create the `music_playlist` database and its tables.

### 3. Configure your own MySQL credentials

Open the following file in your local project folder:

```text
src/com/musicplaylist/db/DBConnection.java
```

In the `getConnection()` method, find the `user` and `password` variables. Enter your own MySQL username and password in the second argument of their respective `System.getenv().getOrDefault()` calls. Keep the environment variable names unchanged. If needed, update the database URL to match your local MySQL configuration.

Each user must use their own MySQL credentials. Keep these changes local and do not commit or push real credentials to GitHub.

Alternatively, you can keep `DBConnection.java` unchanged and set the `MUSIC_DB_USER` and `MUSIC_DB_PASSWORD` environment variables in your local PowerShell session before running the application.

### 4. Run the application

Open a PowerShell terminal in the project folder and enter:

```powershell
.\run.bat
```

The batch file compiles the source code with `javac` and starts the application using `java` and the bundled libraries.

## Using the Application

1. Choose **Song Library > Import audio file** and select an MP3 file.
2. Enter or confirm the song details.
3. Choose **View all songs** to find its song ID.
4. Choose **Music Player > Play song by ID** and enter the ID to listen to the song.
5. Use **My Playlist** to manage a playlist or **Listening History** to view playback records.

## Libraries

- MySQL Connector/J: JDBC driver for MySQL connectivity.
- Protocol Buffers: supporting dependency for MySQL Connector/J.
- JavaFX Base, Graphics and Media: JavaFX runtime, file selection and real audio playback.

Library licences and source information are available in `lib/licenses/`.

## Troubleshooting

- **JDK not found:** Check that Java is installed and `PATH` or `JAVA_HOME` is configured correctly.
- **Database connection failed:** Check that MySQL Server is running, the database exists and your local credentials are correct.
- **Missing libraries:** Check that the complete `lib/` folder is present.
- **Audio cannot play:** Check that the selected MP3 is valid, its imported file is available and your audio output is working.
