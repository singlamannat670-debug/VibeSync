@echo off
setlocal
cd /d "%~dp0"

rem Compile and run using the JDK and bundled libraries (no Maven).
set "JAVA=java"
set "JAVAC=javac"
if defined JAVA_HOME if exist "%JAVA_HOME%\bin\javac.exe" (
    set "JAVA=%JAVA_HOME%\bin\java.exe"
    set "JAVAC=%JAVA_HOME%\bin\javac.exe"
)

"%JAVAC%" -version >nul 2>&1
if errorlevel 1 (
    echo JDK not found. Install JDK 17 or later and set JAVA_HOME or PATH.
    goto failed
)

if not exist "lib\javafx\javafx-media-17.0.15-win.jar" (
    echo JavaFX libraries missing. Extract the complete ZIP file.
    goto failed
)
if not exist "lib\mysql-connector-j-9.5.0.jar" (
    echo MySQL JDBC driver missing. Extract the complete ZIP file.
    goto failed
)

if not exist out mkdir out
"%JAVAC%" --release 17 -encoding UTF-8 --module-path "lib\javafx" --add-modules javafx.media -cp "lib\*" -sourcepath src -d out src\com\musicplaylist\Main.java
if errorlevel 1 goto failed

"%JAVA%" --enable-native-access=javafx.graphics,javafx.media --module-path "lib\javafx" --add-modules javafx.media -cp "out;lib\*" com.musicplaylist.Main
if errorlevel 1 goto failed
exit /b 0

:failed
echo.
echo Could not compile or run the music player.
pause
exit /b 1
