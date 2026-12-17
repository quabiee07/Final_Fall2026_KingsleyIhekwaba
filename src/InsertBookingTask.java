import javafx.application.Platform;

import java.sql.SQLException;
import java.util.function.Consumer;
import java.util.function.IntConsumer;

/**
 * Background task that INSERTs a booking. Run it with new Thread(task).start()
 * so the JavaFX window stays responsive. Results go back to the UI through Platform.runLater().
 */
public class InsertBookingTask implements Runnable {

    private final DatabaseManager db;
    private final ServiceBooking booking;
    private final IntConsumer onSuccess;
    private final Consumer<String> onFailure;

    public InsertBookingTask(DatabaseManager db, ServiceBooking booking,
                             IntConsumer onSuccess, Consumer<String> onFailure) {
        this.db = db;
        this.booking = booking;
        this.onSuccess = onSuccess;
        this.onFailure = onFailure;
    }

    @Override
    public void run() {
        try {
            int newId = db.insertBooking(booking);
            Platform.runLater(() -> onSuccess.accept(newId));
        } catch (SQLException e) {
            String message = "Booking not saved. " + DatabaseManager.describe(e);
            Platform.runLater(() -> onFailure.accept(message));
        } catch (RuntimeException e) {
            String message = "Unexpected error while saving the booking: " + e.getMessage();
            Platform.runLater(() -> onFailure.accept(message));
        }
    }
}