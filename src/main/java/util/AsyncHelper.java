package util;

import java.awt.Component;
import java.awt.Cursor;
import java.util.concurrent.Callable;
import java.util.function.Consumer;
import javax.swing.JProgressBar;
import javax.swing.SwingWorker;

/**
 * Helper utilitas untuk memindahkan operasi background (seperti DB) keluar dari EDT
 * menggunakan SwingWorker dengan visual feedback berupa progress bar dan kursor wait.
 */
public final class AsyncHelper {
    private AsyncHelper() {}

    public static <T> void execute(Component parent, JProgressBar progressBar,
                                   Callable<T> task, Consumer<T> onSuccess, Consumer<Exception> onError) {
        if (progressBar != null) {
            progressBar.setVisible(true);
            progressBar.setIndeterminate(true);
        }
        if (parent != null) {
            parent.setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
        }

        new SwingWorker<T, Void>() {
            @Override
            protected T doInBackground() throws Exception {
                return task.call();
            }

            @Override
            protected void done() {
                try {
                    if (progressBar != null) {
                        progressBar.setIndeterminate(false);
                        progressBar.setVisible(false);
                    }
                    if (parent != null) {
                        parent.setCursor(Cursor.getDefaultCursor());
                    }
                    T result = get();
                    if (onSuccess != null) {
                        onSuccess.accept(result);
                    }
                } catch (Exception ex) {
                    if (progressBar != null) {
                        progressBar.setIndeterminate(false);
                        progressBar.setVisible(false);
                    }
                    if (parent != null) {
                        parent.setCursor(Cursor.getDefaultCursor());
                    }
                    Exception cause = (ex.getCause() instanceof Exception) ? (Exception) ex.getCause() : ex;
                    if (onError != null) {
                        onError.accept(cause);
                    }
                }
            }
        }.execute();
    }
}

