package model;

/** A booking of one slot for one patient and one doctor (Assignment 3: Appointment). */
public class Appointment {
    public static final String NEW = "NEW";
    public static final String CONFIRMED = "CONFIRMED";
    public static final String CANCELLED = "CANCELLED";
    public static final String COMPLETED = "COMPLETED";
    public static final String NO_SHOW = "NO_SHOW";

    private String appointmentId;
    private String reason;
    private String status;
    private String createdBy;
    private Patient patient;
    private Doctor doctor;
    private TimeSlot slot;                 // one-way association: Appointment knows its slot
    private ConsultationNote note;         // composition: 0..1 note

    public Appointment(String appointmentId, Patient patient, Doctor doctor, TimeSlot slot,
                       String reason, String createdBy) {
        this.appointmentId = appointmentId;
        this.patient = patient;
        this.doctor = doctor;
        this.slot = slot;
        this.reason = reason;
        this.createdBy = createdBy;
        this.status = NEW;
        this.note = null;
    }

    public Appointment(String appointmentId, Patient patient, Doctor doctor, TimeSlot slot, String reason) {
        this(appointmentId, patient, doctor, slot, reason, "PATIENT");
    }

    public boolean confirm() {
        if (status.equals(NEW)) {
            status = CONFIRMED;
            return true;
        }
        return false;
    }

    public boolean cancel() {
        if (status.equals(CONFIRMED)) {
            status = CANCELLED;
            slot.release();
            return true;
        }
        return false;
    }

    public boolean reschedule(TimeSlot newSlot) {
        if (status.equals(CONFIRMED) && newSlot != null) {
            TimeSlot old = slot;
            slot = newSlot;
            old.release();
            return true;
        }
        return false;
    }

    public boolean isAtLeastHoursAway(int hours) {
        return slot.getHoursFromNow() >= hours;
    }

    public boolean isAtLeast24HoursAway() {
        return isAtLeastHoursAway(24);
    }

    public void markCompleted() {
        if (status.equals(CONFIRMED)) {
            status = COMPLETED;
        }
    }

    public void markNoShow() {
        if (status.equals(CONFIRMED)) {
            status = NO_SHOW;
        }
    }

    public String summary() {
        return appointmentId + " | " + patient.getName() + " | " + doctor.getName() + " | "
               + slot.getStartDateTime() + " | " + status + " | " + reason;
    }

    public String getAppointmentId() { return appointmentId; }
    public String getReason() { return reason; }
    public void setReason(String reason) { this.reason = reason; }
    public String getStatus() { return status; }
    public String getCreatedBy() { return createdBy; }
    public Patient getPatient() { return patient; }
    public Doctor getDoctor() { return doctor; }
    public TimeSlot getSlot() { return slot; }
    public ConsultationNote getNote() { return note; }
    public void setNote(ConsultationNote note) { this.note = note; }
}
