package com.musicplaylist.service;

import javafx.application.Platform;
import java.util.concurrent.*;

/** All MediaPlayer operations are dispatched to the JavaFX application thread. */
public final class AudioRuntime {
    private AudioRuntime() {}

    public static void start() {
        Platform.startup(() -> Platform.setImplicitExit(false));
    }

    public static void run(Runnable action) {
        call(() -> { action.run(); return null; });
    }

    public static <T> T call(Callable<T> action) {
        FutureTask<T> task = new FutureTask<>(action);
        if (Platform.isFxApplicationThread()) task.run();
        else Platform.runLater(task);
        try {
            return task.get();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Audio operation interrupted.", e);
        } catch (ExecutionException e) {
            Throwable cause = e.getCause();
            throw new IllegalStateException(cause.getMessage(), cause);
        }
    }

    public static void shutdown() { Platform.exit(); }
}
