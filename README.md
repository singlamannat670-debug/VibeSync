# Music Playlist Engine — No Maven (Windows x64)

The final terminal-based music player, converted to a regular Java 17 project.
It retains the original 13 Java source files, terminal menus, file picker, real MP3
playback, playlists, queue, sorting, search, recommendations, undo and listening
history. It has no full graphical player interface and no volume control.

## Requirements

- 64-bit Windows desktop and a 64-bit Java JDK 17 or newer (not only a JRE).
- MySQL Server running locally.
- Local MP3 files.
- The required MySQL and Windows JavaFX libraries are already in the lib folder.
  Maven and internet access are not required to compile or run the extracted project.

## Run in VS Code

1. Extract the entire ZIP; open the MusicPlaylist_No_Maven folder in VS Code.
2. Start MySQL Server. Run database/create_database.sql in MySQL Workbench if
   the database does not already exist. Existing database data is preserved.
3. Open the VS Code PowerShell terminal in the project folder and run:

   ```powershell
   .\run.bat
   ```

The batch file compiles the Java code with javac to the out folder and launches
com.musicplaylist.Main with java. You may also double-click run.bat.

## JDBC connection

The connection is in src/com/musicplaylist/db/DBConnection.java.
DriverManager connects directly to MySQL using:
- URL: jdbc:mysql://localhost:3306/music_playlist
- Username: root
- Password: root (your local practical database)

These defaults are for a local classroom project only. If your credentials or
database address differ, override them in the same PowerShell terminal without
editing source code:

```powershell
$env:MUSIC_DB_USER="root"
$env:MUSIC_DB_PASSWORD="your_actual_password"
$env:MUSIC_DB_URL="jdbc:mysql://localhost:3306/music_playlist"
.\run.bat
```

The MySQL Connector/J JAR provides the JDBC driver. JavaFX is used only for
actual audio and the file-selection dialog, not for the database connection.

## Manual compilation and execution (optional)

From the project folder in PowerShell:

```powershell
New-Item -ItemType Directory -Force out | Out-Null
javac --release 17 -encoding UTF-8 --module-path "lib\javafx" --add-modules javafx.media -cp "lib\*" -sourcepath src -d out src\com\musicplaylist\Main.java
java --module-path "lib\javafx" --add-modules javafx.media -cp "out;lib\*" com.musicplaylist.Main
```

## Moving from the previous project

Keep the existing MySQL database. If you imported MP3s in an older project,
copy its music folder beside run.bat in this new project before running.
The database stores relative file paths. Playlist text files can also be copied
to the new folder. Do not move or delete the original files until playback is
confirmed in the new project. No data reset is performed.

## First song

Choose Song Library > Import audio file, select an MP3, then enter or accept
the song details. View songs for the ID. In Music Player choose Play song by ID.
Use Song Library > Attach audio to existing song for older records without MP3s.

## Libraries

lib/mysql-connector-j-9.5.0.jar is the direct JDBC driver.
lib/protobuf-java-4.31.1.jar is its declared dependency.
lib/javafx/ contains JavaFX 17.0.15 Windows x64 base, graphics and media JARs
(including native runtime libraries). These are the same MySQL and JavaFX
versions as the former Maven project, with the matching Windows binaries.
License information and upstream source locations are in lib/licenses/.

## Troubleshooting

- JDK not found: install JDK 17+ and make javac available on PATH or set JAVA_HOME.
- Database connection failed: start MySQL, check the database and credentials.
- JavaFX cannot start: use 64-bit Windows and a matching 64-bit JDK.
- A previous song has no audio: copy the previous music folder or attach its MP3.
