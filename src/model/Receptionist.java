package model;

/** Receptionist: child of User (Assignment 3: Receptionist). */
public class Receptionist extends User {
    private String employeeId;
    private String deskNo;
    private String shift;
    private int bookingsMade;

    public Receptionist(String userId, String name, String email, String phone, String password,
                        String employeeId, String deskNo, String shift) {
        super(userId, name, email, phone, password);
        this.employeeId = employeeId;
        this.deskNo = deskNo;
        this.shift = shift;
        this.bookingsMade = 0;
    }

    // ----- operations from Assignment 3 -----
    public Appointment bookForPatient(AppointmentController c, String patientId, String docId,
                                      String slotId, String reason, boolean payOnline, String method) {
        Appointment a = c.bookAppointment(patientId, docId, slotId, reason, payOnline, method, "RECEPTIONIST");
        if (a != null) {
            bookingsMade++;
        }
        return a;
    }

    public boolean cancelForPatient(AppointmentController c, String appId) {
        return c.cancelAppointment(appId);
    }

    public boolean rescheduleForPatient(AppointmentController c, String appId, String newSlotId) {
        return c.rescheduleAppointment(appId, newSlotId);
    }

    public Appointment[] viewDailyAppointments(AppointmentController c, String docId, String date) {
        return c.getDailyAppointments(docId, date);
    }

    public String getRole() {
        return "RECEPTIONIST";
    }

    public String[] getMenuOptions() {
        return new String[] { "Book for a patient", "Cancel for a patient",
                              "Reschedule for a patient", "Daily appointments" };
    }

    public String describe() {
        return super.describe() + " | desk " + deskNo + ", " + shift + " shift";
    }

    public String getEmployeeId() { return employeeId; }
    public void setEmployeeId(String employeeId) { this.employeeId = employeeId; }
    public String getDeskNo() { return deskNo; }
    public void setDeskNo(String deskNo) { this.deskNo = deskNo; }
    public String getShift() { return shift; }
    public void setShift(String shift) { this.shift = shift; }
    public int getBookingsMade() { return bookingsMade; }
}
