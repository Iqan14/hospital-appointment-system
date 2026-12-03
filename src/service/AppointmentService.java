package service;

import model.Appointment;
import model.Doctor;
import model.Patient;
import model.Payment;
import model.PaymentProcessor;
import model.Receipt;
import model.TimeSlot;

/**
 * Booking rules (Use Cases: Book, Cancel, Reschedule, View Appointments, Record Notes).
 * DIP: every collaborator is passed through the constructor and is used through its abstraction.
 * The rules exist only here, as in the Assignment 3 design.
 */
public class AppointmentService {
    private HospitalRepository repo;
    private FeeCalculator fees;
    private PaymentProcessor gateway;
    private NotificationService notifier;
    private int minRescheduleHours = 24;
    private int paymentCount = 0;

    public AppointmentService(HospitalRepository repo, FeeCalculator fees,
                              PaymentProcessor gateway, NotificationService notifier) {
        this.repo = repo;
        this.fees = fees;
        this.gateway = gateway;
        this.notifier = notifier;
    }

    // ---------- Book Appointment (overloaded: with and without createdBy) ----------
    public OperationResult bookAppointment(String patientId, String docId, String slotId, String reason,
                                           boolean payOnline, String method, String channel) {
        return bookAppointment(patientId, docId, slotId, reason, payOnline, method, channel, "PATIENT");
    }

    public OperationResult bookAppointment(String patientId, String docId, String slotId, String reason,
                                           boolean payOnline, String method, String channel, String createdBy) {
        Patient patient = repo.findPatientById(patientId);
        Doctor doctor = repo.findDoctorById(docId);
        if (patient == null || !patient.isActive() || doctor == null) {
            return OperationResult.fail("Invalid booking request: patient or doctor not found.");
        }
        if (InputValidator.isBlank(reason)) {
            return OperationResult.fail("Please enter the reason for the visit.");
        }
        TimeSlot slot = doctor.getSchedule().findSlot(slotId);
        if (slot == null) {
            return OperationResult.fail("Time slot not found.");
        }
        if (!slot.isFree()) {
            return OperationResult.fail("Slot not available. Please choose another slot.");
        }
        Payment payment = null;
        if (payOnline) {
            paymentCount++;
            double total = fees.calculateTotal(doctor.getConsultationFee(), true);
            payment = new Payment("PAY" + paymentCount, total, method, patient.getName());
            if (!payment.process(gateway)) {
                return OperationResult.fail("Payment failed (method " + method
                        + "). Retry or choose pay at hospital.");
            }
        }
        if (!slot.book()) {                        // atomic check-and-mark
            if (payment != null) {
                payment.refund(gateway);
            }
            return OperationResult.fail("The slot was taken in the meantime. Any payment was refunded.");
        }
        Appointment app = new Appointment(repo.nextAppointmentId(), patient, doctor, slot, reason.trim(), createdBy);
        app.confirm();
        repo.addAppointment(app);

        String details = "";
        if (payment != null) {
            Receipt receipt = payment.generateReceipt();
            details = details + receipt.export() + "\n\n";
        }
        OperationResult note = notifier.send(app, "BOOKED", channel);
        details = details + (note.isSuccess() ? note.getDetails() : note.getMessage());

        OperationResult r = OperationResult.ok("Appointment booked. Reference number: " + app.getAppointmentId());
        r.setAppointment(app);
        r.setDetails(details);
        return r;
    }

    /** Amount to pay for a doctor, used by the GUI to show the fee before booking. */
    public double quoteFee(String docId, boolean payOnline) {
        Doctor d = repo.findDoctorById(docId);
        return d == null ? 0 : fees.calculateTotal(d.getConsultationFee(), payOnline);
    }

    public String[] getChannelNames() {
        return notifier.getChannelNames();
    }

    public String[] getPaymentMethods() {
        return gateway.getSupportedMethods();
    }

    // ---------- Cancel Appointment ----------
    public OperationResult cancelAppointment(String appId, String channel) {
        Appointment app = repo.findAppointmentById(appId);
        if (app == null) {
            return OperationResult.fail("Appointment not found.");
        }
        if (!app.cancel()) {
            return OperationResult.fail("Only a CONFIRMED appointment can be cancelled (this one is "
                    + app.getStatus() + ").");
        }
        OperationResult note = notifier.send(app, "CANCELLED", channel);
        OperationResult r = OperationResult.ok("Appointment " + app.getAppointmentId() + " was cancelled.");
        r.setAppointment(app);
        r.setDetails(note.isSuccess() ? note.getDetails() : note.getMessage());
        return r;
    }

    // ---------- Reschedule Appointment (24-hour rule) ----------
    public OperationResult rescheduleAppointment(String appId, String newSlotId, String channel) {
        Appointment app = repo.findAppointmentById(appId);
        if (app == null) {
            return OperationResult.fail("Appointment not found.");
        }
        if (!app.getStatus().equals(Appointment.CONFIRMED)) {
            return OperationResult.fail("Only a CONFIRMED appointment can be rescheduled.");
        }
        if (!app.isAtLeastHoursAway(minRescheduleHours)) {
            return OperationResult.fail("Rescheduling not allowed: the appointment is less than "
                    + minRescheduleHours + " hours away (" + app.getSlot().getHoursFromNow() + " h).");
        }
        TimeSlot newSlot = app.getDoctor().getSchedule().findSlot(newSlotId);
        if (newSlot == null) {
            return OperationResult.fail("The new time slot was not found.");
        }
        if (!newSlot.book()) {
            return OperationResult.fail("The new slot is already taken. Please choose another one.");
        }
        app.reschedule(newSlot);                   // releases the old slot
        OperationResult note = notifier.send(app, "RESCHEDULED", channel);
        OperationResult r = OperationResult.ok("Appointment " + app.getAppointmentId() + " moved to "
                + newSlot.getStartDateTime() + ".");
        r.setAppointment(app);
        r.setDetails(note.isSuccess() ? note.getDetails() : note.getMessage());
        return r;
    }

    /** Free slots of the doctor of one appointment (for the reschedule screen). */
    public TimeSlot[] getFreeSlotsForAppointment(String appId, String date) {
        Appointment app = repo.findAppointmentById(appId);
        if (app == null) {
            return new TimeSlot[0];
        }
        return app.getDoctor().getAvailableSlots(date);
    }

    // ---------- View Appointments ----------
    public Appointment[] getAppointmentsOfPatient(String patientId) {
        return repo.getAppointmentsOfPatient(patientId);
    }

    public Appointment[] getDailyAppointments(String docId, String date) {
        Appointment[] all = repo.getAppointments();
        int n = 0;
        for (int i = 0; i < all.length; i++) {
            if (isOfDoctorOnDate(all[i], docId, date)) { n++; }
        }
        Appointment[] result = new Appointment[n];
        int k = 0;
        for (int i = 0; i < all.length; i++) {
            if (isOfDoctorOnDate(all[i], docId, date)) { result[k++] = all[i]; }
        }
        return result;
    }

    private boolean isOfDoctorOnDate(Appointment a, String docId, String date) {
        return a.getDoctor().getDoctorId().equalsIgnoreCase(docId) && a.getSlot().getDate().equals(date);
    }

    // ---------- Record Consultation Notes ----------
    public OperationResult recordNotes(String appId, String text) {
        Appointment app = repo.findAppointmentById(appId);
        if (app == null) {
            return OperationResult.fail("Appointment not found.");
        }
        if (InputValidator.isBlank(text)) {
            return OperationResult.fail("The consultation note must not be empty.");
        }
        if (app.getStatus().equals(Appointment.CANCELLED) || app.getStatus().equals(Appointment.NO_SHOW)) {
            return OperationResult.fail("Notes cannot be recorded for a " + app.getStatus() + " appointment.");
        }
        app.recordNote("N" + app.getAppointmentId(), text);
        return OperationResult.ok("Notes saved. Appointment " + app.getAppointmentId() + " is now COMPLETED.");
    }

    public int getMinRescheduleHours() { return minRescheduleHours; }
    public void setMinRescheduleHours(int minRescheduleHours) { this.minRescheduleHours = minRescheduleHours; }
}
