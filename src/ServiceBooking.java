import java.time.LocalDate;

/**
 * One service booking, as entered on the form or read from the service_booking table.
 */
public class ServiceBooking {

    private final int bookingId;
    private final String customerId;
    private final String customerName;
    private final String phoneNumber;
    private final String vehicleRegistration;
    private final String vehicleModel;
    private final String serviceType;
    private final LocalDate appointmentDate;
    private final String appointmentTime;

    public ServiceBooking(int bookingId, String customerId, String customerName, String phoneNumber,
                          String vehicleRegistration, String vehicleModel, String serviceType,
                          LocalDate appointmentDate, String appointmentTime) {
        this.bookingId = bookingId;
        this.customerId = customerId;
        this.customerName = customerName;
        this.phoneNumber = phoneNumber;
        this.vehicleRegistration = vehicleRegistration;
        this.vehicleModel = vehicleModel;
        this.serviceType = serviceType;
        this.appointmentDate = appointmentDate;
        this.appointmentTime = appointmentTime;
    }

    public int getBookingId() { return bookingId; }
    public String getCustomerId() { return customerId; }
    public String getCustomerName() { return customerName; }
    public String getPhoneNumber() { return phoneNumber; }
    public String getVehicleRegistration() { return vehicleRegistration; }
    public String getVehicleModel() { return vehicleModel; }
    public String getServiceType() { return serviceType; }
    public LocalDate getAppointmentDate() { return appointmentDate; }
    public String getAppointmentTime() { return appointmentTime; }
}