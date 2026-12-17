
import javafx.application.Platform;

import java.sql.SQLException;
import java.util.List;
import java.util.function.Consumer;

/**
 * Background task that SELECTs all bookings. Run it with new Thread(task).start()
 * so the JavaFX window stays responsive. Results go back to the UI through Platform.runLater().
 */
public class LoadBookingsTask implements Runnable {

    private final DatabaseManager db;
    private final Consumer<List<ServiceBooking>> onSuccess;
    private final Consumer<String> onFailure;

    public LoadBookingsTask(DatabaseManager db, Consumer<List<ServiceBooking>> onSuccess,
                            Consumer<String> onFailure) {
        this.db = db;
        this.onSuccess = onSuccess;
        this.onFailure = onFailure;
    }

    @Override
    public void run() {
        try {
            List<ServiceBooking> bookings = db.getAllBookings();
            Platform.runLater(() -> onSuccess.accept(bookings));
        } catch (SQLException e) {
            String message = "Could not load bookings. " + DatabaseManager.describe(e);
            Platform.runLater(() -> onFailure.accept(message));
        } catch (RuntimeException e) {
            String message = "Unexpected error while loading bookings: " + e.getMessage();
            Platform.runLater(() -> onFailure.accept(message));
        }
    }
}
