
import java.sql.Connection;
import java.sql.Date;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * All JDBC work for the app. Every statement is a PreparedStatement and every
 * JDBC resource is closed with try-with-resources.
 *
 * Connection settings are read from DB_URL, DB_USER and DB_PASSWORD environment
 * variables. Local MySQL defaults are used when variables are not set.
 */
public class DatabaseManager {

    private static final String CONFIG_ERROR_STATE = "CONFIG";

    private static final String INSERT_SQL =
            "INSERT INTO service_booking (customer_id, customer_name, phone_number, vehicle_registration, "
                    + "vehicle_model, service_type, appointment_date, appointment_time) "
                    + "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

    private static final String SELECT_SQL =
            "SELECT booking_id, customer_id, customer_name, phone_number, vehicle_registration, "
                    + "vehicle_model, service_type, appointment_date, appointment_time "
                    + "FROM service_booking ORDER BY appointment_date, appointment_time";

    private String url;
    private String user;
    private String password;
    private String configError;

    public DatabaseManager() {
        url = environmentOrDefault("DB_URL", "jdbc:mysql://localhost:3306/vehicle_service_db");
        user = environmentOrDefault("DB_USER", "root");
        password = System.getenv().getOrDefault("DB_PASSWORD", "");
        DriverManager.setLoginTimeout(5); // fail fast if the server is down
    }

    public Connection getConnection() throws SQLException {
        if (configError != null) {
            throw new SQLException(configError, CONFIG_ERROR_STATE);
        }
        return DriverManager.getConnection(url, user, password == null ? "" : password);
    }

    /** Inserts the booking and returns the auto-generated booking_id (or -1 if none was returned). */
    public int insertBooking(ServiceBooking b) throws SQLException {
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(INSERT_SQL, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, b.getCustomerId());
            ps.setString(2, b.getCustomerName());
            ps.setString(3, b.getPhoneNumber());
            ps.setString(4, b.getVehicleRegistration());
            ps.setString(5, b.getVehicleModel());
            ps.setString(6, b.getServiceType());
            ps.setDate(7, Date.valueOf(b.getAppointmentDate()));
            ps.setString(8, b.getAppointmentTime());
            ps.executeUpdate();

            try (ResultSet keys = ps.getGeneratedKeys()) {
                return keys.next() ? keys.getInt(1) : -1;
            }
        }
    }

    /** Returns every booking, ordered by appointment date and time. */
    public List<ServiceBooking> getAllBookings() throws SQLException {
        List<ServiceBooking> list = new ArrayList<>();
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(SELECT_SQL);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Date date = rs.getDate("appointment_date");
                list.add(new ServiceBooking(
                        rs.getInt("booking_id"),
                        rs.getString("customer_id"),
                        rs.getString("customer_name"),
                        rs.getString("phone_number"),
                        rs.getString("vehicle_registration"),
                        rs.getString("vehicle_model"),
                        rs.getString("service_type"),
                        date == null ? null : date.toLocalDate(),
                        rs.getString("appointment_time")));
            }
        }
        return list;
    }

    /** Turns a SQLException into a message the service advisor can understand. */
    public static String describe(SQLException e) {
        String state = e.getSQLState() == null ? "" : e.getSQLState();
        String msg = e.getMessage() == null ? "" : e.getMessage();

        if (CONFIG_ERROR_STATE.equals(state)) return msg;
        if (msg.contains("No suitable driver")) {
            return "MySQL JDBC driver not found. Add the MySQL Connector/J JAR to the project libraries.";
        }
        if (state.startsWith("08")) {
            return "Cannot connect to the database. Check that MySQL is running and DB_URL is correct.";
        }
        if ("28000".equals(state) || e.getErrorCode() == 1045) {
            return "Database login failed. Check DB_USER and DB_PASSWORD.";
        }
        if (e.getErrorCode() == 1049) {
            return "Database vehicle_service_db does not exist. Run sql/vehicle_service_db.sql first.";
        }
        if (e.getErrorCode() == 1146) {
            return "Table service_booking does not exist. Run sql/vehicle_service_db.sql first.";
        }
        if (state.startsWith("22")) {
            return "Some booking data is too long or in the wrong format for the database.";
        }
        return "Database error: " + msg;
    }

    private static String environmentOrDefault(String name, String defaultValue) {
        String value = System.getenv(name);
        return value == null || value.isBlank() ? defaultValue : value.trim();
    }
}
