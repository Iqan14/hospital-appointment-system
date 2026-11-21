package model;

/**
 * Controller class (Assignment 3: AppointmentController).
 * Holds the booking rules once, so Patient and Receptionist do not repeat them.
 */
public class AppointmentController {
    private int minRescheduleHours;
    private String defaultChannel;
    private double onlineChargeRate;

    private Appointment[] appointments = new Appointment[200];
    private int appointmentCount = 0;
    private Doctor[] doctors = new Doctor[30];
    private int doctorCount = 0;
    private Patient[] patients = new Patient[100];
    private int patientCount = 0;
    private Department[] departments = new Department[10];
    private int departmentCount = 0;

    private PaymentGateway gateway = new PaymentGateway();
    private int paymentCount = 0;
    private String lastMessage = "";
    private Receipt lastReceipt = null;

    public AppointmentController(int minRescheduleHours, String defaultChannel, double onlineChargeRate) {
        this.minRescheduleHours = minRescheduleHours;
        this.defaultChannel = defaultChannel;
        this.onlineChargeRate = onlineChargeRate;
    }

    public AppointmentController() {
        this(24, "EMAIL", 0.02);
    }

    // ----- registration of objects the controller works with -----
    public void addDepartment(Department d) {
        if (departmentCount < departments.length) {
            departments[departmentCount] = d;
            departmentCount++;
        }
    }

    public void addDoctor(Doctor d) {
        if (doctorCount < doctors.length) {
            doctors[doctorCount] = d;
            doctorCount++;
        }
    }

    public void addPatient(Patient p) {
        if (patientCount < patients.length) {
            patients[patientCount] = p;
            patientCount++;
        }
    }

    // ----- helper lookups -----
    public Patient findPatient(String id) {
        for (int i = 0; i < patientCount; i++) {
            if (patients[i].getUserId().equalsIgnoreCase(id)) {
                return patients[i];
            }
        }
        return null;
    }

    public Doctor findDoctor(String id) {
        for (int i = 0; i < doctorCount; i++) {
            if (doctors[i].getDoctorId().equalsIgnoreCase(id)) {
                return doctors[i];
            }
        }
        return null;
    }

    public Appointment findAppointment(String id) {
        for (int i = 0; i < appointmentCount; i++) {
            if (appointments[i].getAppointmentId().equalsIgnoreCase(id)) {
                return appointments[i];
            }
        }
        return null;
    }

    private Department findDepartment(String name) {
        for (int i = 0; i < departmentCount; i++) {
            if (departments[i].getName().equalsIgnoreCase(name)) {
                return departments[i];
            }
        }
        return null;
    }

    // ----- FR-02: searchDoctors is overloaded (compile-time / static binding) -----
    public Doctor[] searchDoctors(String keyword) {
        String key = keyword.toLowerCase();
        int matches = 0;
        for (int i = 0; i < doctorCount; i++) {
            boolean byName = doctors[i].getName().toLowerCase().contains(key);
            boolean bySpec = doctors[i].getSpecialization().toLowerCase().contains(key);
            if (byName || bySpec) {
                matches++;
            }
        }
        Doctor[] result = new Doctor[matches];
        int k = 0;
        for (int i = 0; i < doctorCount; i++) {
            boolean byName = doctors[i].getName().toLowerCase().contains(key);
            boolean bySpec = doctors[i].getSpecialization().toLowerCase().contains(key);
            if (byName || bySpec) {
                result[k] = doctors[i];
                k++;
            }
        }
        return result;
    }

    public Doctor[] searchDoctors(String keyword, String departmentName) {
        Department d = findDepartment(departmentName);
        if (d == null) {
            return new Doctor[0];
        }
        return d.findBySpecialization(keyword);
    }

    // ----- FR-03 -----
    public TimeSlot[] checkAvailability(String docId, String date) {
        Doctor doctor = findDoctor(docId);
        if (doctor == null) {
            return new TimeSlot[0];
        }
        return doctor.getAvailableSlots(date);
    }

    // ----- FR-09: arithmetic for the online fee -----
    public double calculateTotal(double fee) {
        double serviceCharge = fee * onlineChargeRate;
        return fee + serviceCharge;
    }

    // ----- FR-04, FR-05, FR-09, FR-08: bookAppointment is overloaded -----
    public Appointment bookAppointment(String patientId, String docId, String slotId, String reason,
                                       boolean payOnline, String method) {
        return bookAppointment(patientId, docId, slotId, reason, payOnline, method, "PATIENT");
    }

    public Appointment bookAppointment(String patientId, String docId, String slotId, String reason,
                                       boolean payOnline, String method, String createdBy) {
        lastReceipt = null;
        // Step 1: validate and check that the slot is free
        Patient patient = findPatient(patientId);
        Doctor doctor = findDoctor(docId);
        if (patient == null || doctor == null || !patient.isActive() || !doctor.isActive()) {
            lastMessage = "Invalid booking request (unknown or inactive patient/doctor).";
            return null;
        }
        TimeSlot slot = doctor.getSchedule().findSlot(slotId);
        if (slot == null) {
            lastMessage = "Invalid slot id " + slotId + " for " + doctor.getName() + ".";
            return null;
        }
        if (!slot.isFree()) {
            lastMessage = "Slot not available. Please choose another slot.";
            return null;
        }
        // Step 2: optional online payment
        Payment payment = null;
        if (payOnline) {
            paymentCount++;
            payment = new Payment("PAY" + paymentCount, calculateTotal(doctor.getConsultationFee()),
                                  method, patient.getName());
            if (!payment.process(gateway)) {
                lastMessage = "Payment failed (method " + method + "). Retry or choose pay at hospital.";
                return null;
            }
        }
        // Step 3: reserve the slot (atomic check-and-mark) and save the appointment
        if (!slot.book()) {
            if (payment != null && payment.getStatus().equals(Payment.PAID)) {
                payment.refund(gateway);
            }
            lastMessage = "Slot was taken in the meantime. Any online payment was refunded.";
            return null;
        }
        Appointment app = new Appointment("A" + (appointmentCount + 1), patient, doctor, slot, reason, createdBy);
        app.confirm();
        appointments[appointmentCount] = app;
        appointmentCount++;
        if (payment != null) {
            lastReceipt = payment.generateReceipt();
        }
        // Step 4: notify (a failed notification does not cancel the appointment)
        sendNotification(app, "BOOKED");
        lastMessage = "Appointment booked. Reference number: " + app.getAppointmentId();
        return app;
    }

    // ----- FR-06, FR-08 -----
    public boolean cancelAppointment(String appId) {
        Appointment app = findAppointment(appId);
        if (app == null) {
            lastMessage = "Appointment " + appId + " not found.";
            return false;
        }
        if (!app.cancel()) {
            lastMessage = "Only a CONFIRMED appointment can be cancelled (status is " + app.getStatus() + ").";
            return false;
        }
        sendNotification(app, "CANCELLED");
        lastMessage = "Appointment " + appId + " cancelled and its slot released.";
        return true;
    }

    // ----- FR-07, FR-08: the 24-hour rule -----
    public boolean rescheduleAppointment(String appId, String newSlotId) {
        Appointment app = findAppointment(appId);
        if (app == null) {
            lastMessage = "Appointment " + appId + " not found.";
            return false;
        }
        if (!app.isAtLeastHoursAway(minRescheduleHours)) {
            lastMessage = "Rescheduling not allowed: the appointment is less than "
                          + minRescheduleHours + " hours away (" + app.getSlot().getHoursFromNow() + " h).";
            return false;
        }
        TimeSlot newSlot = app.getDoctor().getSchedule().findSlot(newSlotId);
        if (newSlot == null) {
            lastMessage = "Invalid slot id " + newSlotId + ".";
            return false;
        }
        if (!newSlot.book()) {
            lastMessage = "The new slot was taken. Please choose another slot.";
            return false;
        }
        if (!app.reschedule(newSlot)) {
            newSlot.release();
            lastMessage = "Only a CONFIRMED appointment can be rescheduled.";
            return false;
        }
        sendNotification(app, "RESCHEDULED");
        lastMessage = "Appointment " + appId + " moved to " + newSlot.getStartDateTime() + ".";
        return true;
    }

    // ----- FR-08: runtime polymorphism, the controller only knows the abstract Notification -----
    public boolean sendNotification(Appointment app, String event) {
        Notification n;
        if (defaultChannel.equals("SMS")) {
            n = new SMSNotification("N" + appointmentCount, app.getPatient().getPhone());
        } else {
            n = new EmailNotification("N" + appointmentCount, app.getPatient().getEmail());
        }
        n.formatMessage(app, event);       // each subclass formats in its own way
        boolean sent = n.send();           // each subclass sends in its own way
        if (!sent) {
            n.logFailure("Confirmation could not be sent");
        }
        return sent;
    }

    // ----- FR-11 -----
    public Appointment[] getDailyAppointments(String docId, String date) {
        int matches = 0;
        for (int i = 0; i < appointmentCount; i++) {
            if (appointments[i].getDoctor().getDoctorId().equalsIgnoreCase(docId)
                && appointments[i].getSlot().getDate().equals(date)) {
                matches++;
            }
        }
        Appointment[] result = new Appointment[matches];
        int k = 0;
        for (int i = 0; i < appointmentCount; i++) {
            if (appointments[i].getDoctor().getDoctorId().equalsIgnoreCase(docId)
                && appointments[i].getSlot().getDate().equals(date)) {
                result[k] = appointments[i];
                k++;
            }
        }
        return result;
    }

    public Appointment[] getAppointmentsOfPatient(String patientId) {
        int matches = 0;
        for (int i = 0; i < appointmentCount; i++) {
            if (appointments[i].getPatient().getUserId().equalsIgnoreCase(patientId)) {
                matches++;
            }
        }
        Appointment[] result = new Appointment[matches];
        int k = 0;
        for (int i = 0; i < appointmentCount; i++) {
            if (appointments[i].getPatient().getUserId().equalsIgnoreCase(patientId)) {
                result[k] = appointments[i];
                k++;
            }
        }
        return result;
    }

    public Appointment[] getAppointments() { return appointments; }
    public int getAppointmentCount() { return appointmentCount; }
    public int getMinRescheduleHours() { return minRescheduleHours; }
    public void setMinRescheduleHours(int minRescheduleHours) { this.minRescheduleHours = minRescheduleHours; }
    public String getDefaultChannel() { return defaultChannel; }
    public void setDefaultChannel(String defaultChannel) { this.defaultChannel = defaultChannel; }
    public double getOnlineChargeRate() { return onlineChargeRate; }
    public void setOnlineChargeRate(double onlineChargeRate) { this.onlineChargeRate = onlineChargeRate; }
    public String getLastMessage() { return lastMessage; }
    public Receipt getLastReceipt() { return lastReceipt; }
}
