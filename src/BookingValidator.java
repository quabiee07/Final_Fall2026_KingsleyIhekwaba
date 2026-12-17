

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.util.regex.Pattern;

/**
 * Checks a booking before it is sent to the database.
 * validate() returns null when the booking is valid, otherwise a message for the user.
 */
public final class BookingValidator {

    private static final Pattern CUSTOMER_ID = Pattern.compile("^[A-Za-z0-9-]{1,20}$");
    private static final Pattern NAME = Pattern.compile("^[\\p{L} .'-]{2,100}$");
    private static final Pattern PHONE_CHARS = Pattern.compile("^\\+?[0-9 ().-]+$");
    // 2-10 characters: letters, digits, spaces or dashes, starting and ending with a letter or digit
    private static final Pattern REGISTRATION = Pattern.compile("^[A-Z0-9][A-Z0-9 -]{0,8}[A-Z0-9]$");

    private BookingValidator() { }

    public static String validate(ServiceBooking booking, LocalDateTime now) {
        // Required fields
        if (isBlank(booking.getCustomerId())) return "Customer ID is required.";
        if (isBlank(booking.getCustomerName())) return "Customer Name is required.";
        if (isBlank(booking.getPhoneNumber())) return "Phone Number is required.";
        if (isBlank(booking.getVehicleRegistration())) return "Vehicle Registration Number is required.";
        if (isBlank(booking.getVehicleModel())) return "Vehicle Make and Model is required.";
        if (isBlank(booking.getServiceType())) return "Please select a Service Type.";
        if (booking.getAppointmentDate() == null) return "Please select an Appointment Date.";
        if (isBlank(booking.getAppointmentTime())) return "Please select an Appointment Time.";

        // Format checks
        if (!CUSTOMER_ID.matcher(booking.getCustomerId()).matches()) {
            return "Customer ID can only contain letters, digits and dashes (max 20 characters).";
        }
        if (!NAME.matcher(booking.getCustomerName()).matches()) {
            return "Customer Name must be 2-100 characters and contain only letters, spaces, . ' or -.";
        }
        if (!isValidPhone(booking.getPhoneNumber())) {
            return "Phone Number is not valid. Enter 10-15 digits, e.g. 416-555-0123.";
        }
        if (!REGISTRATION.matcher(booking.getVehicleRegistration()).matches()) {
            return "Vehicle Registration must be 2-10 letters or digits (spaces and dashes allowed), e.g. ABCD 123.";
        }
        if (booking.getVehicleModel().length() < 2 || booking.getVehicleModel().length() > 100) {
            return "Vehicle Make and Model must be 2-100 characters.";
        }

        // Date and time checks
        LocalTime time;
        try {
            time = LocalTime.parse(booking.getAppointmentTime());
        } catch (DateTimeParseException e) {
            return "Appointment Time is not valid. Use the HH:mm format, e.g. 09:30.";
        }
        LocalDate today = now.toLocalDate();
        if (booking.getAppointmentDate().isBefore(today)) {
            return "Appointment Date cannot be earlier than today.";
        }
        if (booking.getAppointmentDate().isEqual(today) && !time.isAfter(now.toLocalTime())) {
            return "That appointment time has already passed today. Pick a later time or date.";
        }
        return null;
    }

    private static boolean isValidPhone(String phone) {
        if (!PHONE_CHARS.matcher(phone).matches()) return false;
        long digits = phone.chars().filter(Character::isDigit).count();
        return digits >= 10 && digits <= 15 && phone.length() <= 20;
    }

    private static boolean isBlank(String s) {
        return s == null || s.isBlank();
    }
}