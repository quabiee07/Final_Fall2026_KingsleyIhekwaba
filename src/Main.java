
import javafx.application.Application;
import javafx.application.Platform;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DateCell;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Vehicle Service Booking System.
 * BorderPane is the main layout; the booking form is a GridPane.
 */
public class Main extends Application {

    private static final String[] SERVICE_TYPES = {
            "Oil Change", "Tire Service", "Brake Inspection", "General Maintenance",
            "Battery Check", "Wheel Alignment"
    };

    private final DatabaseManager db = new DatabaseManager();
    private final ObservableList<ServiceBooking> bookings = FXCollections.observableArrayList();

    private TextField customerIdField;
    private TextField customerNameField;
    private TextField phoneField;
    private TextField registrationField;
    private TextField modelField;
    private ComboBox<String> serviceTypeBox;
    private DatePicker datePicker;
    private ComboBox<String> timeBox;
    private Button bookButton;
    private Button viewButton;
    private Label statusLabel;

    @Override
    public void start(Stage stage) {
        // Last line of defence: any uncaught error is shown in the status label instead of crashing the app.
        Thread.setDefaultUncaughtExceptionHandler((thread, ex) ->
                Platform.runLater(() -> {
                    setBusy(false);
                    showError("Unexpected error: " + ex.getMessage());
                }));

        BorderPane root = new BorderPane();
        root.setPadding(new Insets(16));
        root.setTop(buildHeader());
        root.setLeft(buildForm());
        root.setCenter(buildTable());
        root.setBottom(buildStatusBar());

        stage.setTitle("Vehicle Service Booking System");
        stage.setScene(new Scene(root, 1200, 580));
        stage.setMinWidth(900);
        stage.setMinHeight(500);
        stage.show();
    }

    // ---------------------------------------------------------------- UI

    private VBox buildHeader() {
        Label title = new Label("Vehicle Service Booking System");
        title.setStyle("-fx-font-size: 22px; -fx-font-weight: bold;");
        Label subtitle = new Label("Book customer service appointments and view existing bookings.");
        subtitle.setStyle("-fx-text-fill: #555;");
        VBox header = new VBox(4, title, subtitle);
        header.setPadding(new Insets(0, 0, 14, 0));
        return header;
    }

    private GridPane buildForm() {
        customerIdField = new TextField();
        customerIdField.setPromptText("e.g. C1001");

        customerNameField = new TextField();
        customerNameField.setPromptText("e.g. Jane Smith");

        phoneField = new TextField();
        phoneField.setPromptText("e.g. 416-555-0123");

        registrationField = new TextField();
        registrationField.setPromptText("e.g. ABCD 123");

        modelField = new TextField();
        modelField.setPromptText("e.g. Toyota Corolla");

        serviceTypeBox = new ComboBox<>(FXCollections.observableArrayList(SERVICE_TYPES));
        serviceTypeBox.setPromptText("Select service");
        serviceTypeBox.setMaxWidth(Double.MAX_VALUE);

        datePicker = new DatePicker();
        datePicker.setPromptText("Select date");
        datePicker.setMaxWidth(Double.MAX_VALUE);
        // Grey out past dates in the calendar popup (typed dates are still validated).
        datePicker.setDayCellFactory(picker -> new DateCell() {
            @Override
            public void updateItem(LocalDate date, boolean empty) {
                super.updateItem(date, empty);
                setDisable(empty || date.isBefore(LocalDate.now()));
            }
        });

        timeBox = new ComboBox<>(FXCollections.observableArrayList(buildTimeSlots()));
        timeBox.setPromptText("Select time");
        timeBox.setMaxWidth(Double.MAX_VALUE);

        bookButton = new Button("Book Service");
        bookButton.setDefaultButton(true);
        bookButton.setOnAction(event -> handleBookService());

        viewButton = new Button("View Bookings");
        viewButton.setOnAction(event -> handleViewBookings());

        Button clearButton = new Button("Clear");
        clearButton.setOnAction(event -> {
            clearForm();
            showInfo("Form cleared.");
        });

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(0, 20, 0, 0));
        grid.setPrefWidth(400);

        ColumnConstraints labelCol = new ColumnConstraints();
        labelCol.setMinWidth(170);
        ColumnConstraints fieldCol = new ColumnConstraints();
        fieldCol.setHgrow(Priority.ALWAYS);
        fieldCol.setMinWidth(200);
        grid.getColumnConstraints().addAll(labelCol, fieldCol);

        int row = 0;
        grid.addRow(row++, new Label("Customer ID:"), customerIdField);
        grid.addRow(row++, new Label("Customer Name:"), customerNameField);
        grid.addRow(row++, new Label("Phone Number:"), phoneField);
        grid.addRow(row++, new Label("Vehicle Registration No.:"), registrationField);
        grid.addRow(row++, new Label("Vehicle Make and Model:"), modelField);
        grid.addRow(row++, new Label("Service Type:"), serviceTypeBox);
        grid.addRow(row++, new Label("Appointment Date:"), datePicker);
        grid.addRow(row++, new Label("Appointment Time:"), timeBox);

        HBox buttons = new HBox(10, bookButton, viewButton, clearButton);
        buttons.setAlignment(Pos.CENTER_LEFT);
        grid.add(buttons, 1, row);

        return grid;
    }

    private TableView<ServiceBooking> buildTable() {
        TableView<ServiceBooking> table = new TableView<>(bookings);
        table.setPlaceholder(new Label("No bookings to show. Click \"View Bookings\" to load them."));

        table.getColumns().add(intColumn("ID", 50));
        table.getColumns().add(textColumn("Customer ID", 95, ColumnField.CUSTOMER_ID));
        table.getColumns().add(textColumn("Name", 130, ColumnField.NAME));
        table.getColumns().add(textColumn("Phone", 110, ColumnField.PHONE));
        table.getColumns().add(textColumn("Registration", 100, ColumnField.REGISTRATION));
        table.getColumns().add(textColumn("Vehicle", 130, ColumnField.MODEL));
        table.getColumns().add(textColumn("Service", 135, ColumnField.SERVICE));
        table.getColumns().add(dateColumn("Date", 95));
        table.getColumns().add(textColumn("Time", 60, ColumnField.TIME));
        return table;
    }

    private HBox buildStatusBar() {
        statusLabel = new Label("Ready.");
        statusLabel.setWrapText(true);
        HBox bar = new HBox(statusLabel);
        bar.setPadding(new Insets(12, 0, 0, 0));
        return bar;
    }

    private enum ColumnField { CUSTOMER_ID, NAME, PHONE, REGISTRATION, MODEL, SERVICE, TIME }

    private TableColumn<ServiceBooking, String> textColumn(String title, double width, ColumnField field) {
        TableColumn<ServiceBooking, String> col = new TableColumn<>(title);
        col.setPrefWidth(width);
        col.setCellValueFactory(cell -> {
            ServiceBooking b = cell.getValue();
            String value = switch (field) {
                case CUSTOMER_ID -> b.getCustomerId();
                case NAME -> b.getCustomerName();
                case PHONE -> b.getPhoneNumber();
                case REGISTRATION -> b.getVehicleRegistration();
                case MODEL -> b.getVehicleModel();
                case SERVICE -> b.getServiceType();
                case TIME -> b.getAppointmentTime();
            };
            return new ReadOnlyStringWrapper(value);
        });
        return col;
    }

    private TableColumn<ServiceBooking, Integer> intColumn(String title, double width) {
        TableColumn<ServiceBooking, Integer> col = new TableColumn<>(title);
        col.setPrefWidth(width);
        col.setCellValueFactory(cell -> new ReadOnlyObjectWrapper<>(cell.getValue().getBookingId()));
        return col;
    }

    private TableColumn<ServiceBooking, LocalDate> dateColumn(String title, double width) {
        TableColumn<ServiceBooking, LocalDate> col = new TableColumn<>(title);
        col.setPrefWidth(width);
        col.setCellValueFactory(cell -> new ReadOnlyObjectWrapper<>(cell.getValue().getAppointmentDate()));
        return col;
    }

    private static List<String> buildTimeSlots() {
        List<String> slots = new ArrayList<>();
        for (LocalTime t = LocalTime.of(8, 0); !t.isAfter(LocalTime.of(17, 0)); t = t.plusMinutes(30)) {
            slots.add(t.toString()); // HH:mm
        }
        return slots;
    }

    // ---------------------------------------------------------------- Events

    private void handleBookService() {
        try {
            LocalDate date;
            try {
                date = readDate();
            } catch (DateTimeParseException e) {
                showError("Appointment Date is not a valid date. Pick one from the calendar.");
                return;
            }

            ServiceBooking booking = new ServiceBooking(
                    0,
                    text(customerIdField),
                    text(customerNameField),
                    text(phoneField),
                    text(registrationField).toUpperCase(Locale.ROOT),
                    text(modelField),
                    serviceTypeBox.getValue(),
                    date,
                    timeBox.getValue());

            String error = BookingValidator.validate(booking, LocalDateTime.now());
            if (error != null) {
                showError(error);
                return;
            }

            setBusy(true);
            showInfo("Saving booking...");
            InsertBookingTask task = new InsertBookingTask(db, booking,
                    newId -> onBookingSaved(newId, booking),
                    this::onDatabaseError);
            Thread thread = new Thread(task, "insert-booking");
            thread.setDaemon(true);
            thread.start(); // runs task.run() on the background thread
        } catch (RuntimeException e) {
            setBusy(false);
            showError("Unexpected error: " + e.getMessage());
        }
    }

    private void handleViewBookings() {
        try {
            setBusy(true);
            showInfo("Loading bookings...");
            startLoad(true);
        } catch (RuntimeException e) {
            setBusy(false);
            showError("Unexpected error: " + e.getMessage());
        }
    }

    private void startLoad(boolean announce) {
        LoadBookingsTask task = new LoadBookingsTask(db,
                list -> {
                    bookings.setAll(list);
                    setBusy(false);
                    if (announce) {
                        showSuccess(list.isEmpty()
                                ? "No bookings found."
                                : "Showing " + list.size() + " booking(s).");
                    }
                },
                this::onDatabaseError);
        Thread thread = new Thread(task, "load-bookings");
        thread.setDaemon(true);
        thread.start();
    }

    // Called on the JavaFX Application Thread (via Platform.runLater in the task).
    private void onBookingSaved(int newId, ServiceBooking booking) {
        String idText = newId > 0 ? " #" + newId : "";
        showSuccess("Booking" + idText + " saved for " + booking.getCustomerName() + " on "
                + booking.getAppointmentDate() + " at " + booking.getAppointmentTime() + ".");
        clearForm();
        startLoad(false); // refresh the table, keep the success message
    }

    // Called on the JavaFX Application Thread (via Platform.runLater in the task).
    private void onDatabaseError(String message) {
        setBusy(false);
        showError(message);
    }

    // ---------------------------------------------------------------- Helpers

    /** Reads the date, including a date typed into the editor that hasn't been committed yet. */
    private LocalDate readDate() {
        String typed = datePicker.getEditor().getText();
        if (typed == null || typed.isBlank()) {
            return null;
        }
        return datePicker.getConverter().fromString(typed.trim());
    }

    private static String text(TextField field) {
        return field.getText() == null ? "" : field.getText().trim();
    }

    private void clearForm() {
        customerIdField.clear();
        customerNameField.clear();
        phoneField.clear();
        registrationField.clear();
        modelField.clear();
        serviceTypeBox.getSelectionModel().clearSelection();
        serviceTypeBox.setValue(null);
        datePicker.setValue(null);
        datePicker.getEditor().clear();
        timeBox.getSelectionModel().clearSelection();
        timeBox.setValue(null);
        customerIdField.requestFocus();
    }

    private void setBusy(boolean busy) {
        bookButton.setDisable(busy);
        viewButton.setDisable(busy);
    }

    private void showSuccess(String message) {
        statusLabel.setStyle("-fx-text-fill: #1b7f3a; -fx-font-weight: bold;");
        statusLabel.setText(message);
    }

    private void showError(String message) {
        statusLabel.setStyle("-fx-text-fill: #c62828; -fx-font-weight: bold;");
        statusLabel.setText(message);
    }

    private void showInfo(String message) {
        statusLabel.setStyle("-fx-text-fill: #333;");
        statusLabel.setText(message);
    }

}
