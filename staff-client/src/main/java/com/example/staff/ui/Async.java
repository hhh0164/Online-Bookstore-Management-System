package com.example.staff.ui;

import com.example.staff.StaffClientApp;

import javax.swing.SwingWorker;
import java.util.function.Consumer;

final class Async {

    private Async() {
    }

    static <T> void run(ThrowingSupplier<T> task, Consumer<T> onSuccess) {
        new SwingWorker<T, Void>() {
            @Override
            protected T doInBackground() throws Exception {
                return task.get();
            }

            @Override
            protected void done() {
                try {
                    onSuccess.accept(get());
                } catch (Exception ex) {
                    Throwable cause = ex.getCause() != null ? ex.getCause() : ex;
                    StaffClientApp.showError(cause.getMessage());
                }
            }
        }.execute();
    }

    @FunctionalInterface
    interface ThrowingSupplier<T> {
        T get() throws Exception;
    }
}