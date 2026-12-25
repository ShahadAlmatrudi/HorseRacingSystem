package com.code.horseracingsystem;

import javafx.application.Platform;

import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.function.Consumer;

/** Runs database work away from the window, so a slow server never freezes it. */
final class Background {
    private static final ExecutorService WORKER = Executors.newSingleThreadExecutor(task -> {
        Thread thread = new Thread(task, "database");
        thread.setDaemon(true);
        return thread;
    });

    private Background() { }

    static <T> void run(Callable<T> work, Consumer<T> onSuccess, Consumer<String> onError) {
        WORKER.submit(() -> {
            try {
                T result = work.call();
                Platform.runLater(() -> onSuccess.accept(result));
            } catch (Exception e) {
                String reason = e instanceof IllegalArgumentException ? e.getMessage() : "The database said: " + e.getMessage();
                Platform.runLater(() -> onError.accept(reason));
            }
        });
    }
}
