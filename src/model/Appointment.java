package model;

/** One booking of a slot for one patient and one doctor; keeps only its own state and rules. */
public class Appointment {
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
    private TimeSlot slot;                 // one-way association: the appointment knows its slot
    private ConsultationNote note;         // composition: 0..1 note

    public Appointment(String appointmentId, Patient patient, Doctor doctor, TimeSlot slot,
                       String reason, String createdBy) {
        this.appointmentId = appointmentId;
        this.patient = patient;
        this.doctor = doctor;
        this.slot = slot;
        this.reason = reason;
        this.createdBy = createdBy;
        this.status = CONFIRMED;
    }

    // Constructor 2 (overloaded): created by the patient
    public Appointment(String appointmentId, Patient patient, Doctor doctor, TimeSlot slot, String reason) {
        this(appointmentId, patient, doctor, slot, reason, "PATIENT");
    }

    public boolean confirm() {
        status = CONFIRMED;
        return true;
    }

    public boolean cancel() {
        if (!status.equals(CONFIRMED)) {
            return false;
        }
        status = CANCELLED;
        slot.release();
        return true;
    }

    /** The new slot must already be booked by the caller; the old slot is released here. */
    public boolean reschedule(TimeSlot newSlot) {
        if (!status.equals(CONFIRMED)) {
            return false;
        }
        slot.release();
        slot = newSlot;
        return true;
    }

    public boolean isAtLeastHoursAway(int hours) { return slot.getHoursFromNow() >= hours; }

    public boolean isAtLeast24HoursAway() { return isAtLeastHoursAway(24); }

    public void markCompleted() { status = COMPLETED; }

    public void markNoShow() { status = NO_SHOW; }

    public boolean recordNote(String noteId, String text) {
        if (note == null) {
            ConsultationNote n = new ConsultationNote(noteId, "x");
            if (!n.save(text)) {
                return false;
            }
            note = n;
        } else if (!note.update(text)) {
            return false;
        }
        markCompleted();
        return true;
    }

    public String getSummary() {
        return appointmentId + " | " + patient.getName() + " | " + doctor.getTitleName() + " | "
                + slot.getStartDateTime() + " | " + status + " | " + reason;
    }

    public String getAppointmentId() { return appointmentId; }
    public void setAppointmentId(String appointmentId) { this.appointmentId = appointmentId; }
    public String getReason() { return reason; }
    public void setReason(String reason) { this.reason = reason; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getCreatedBy() { return createdBy; }
    public void setCreatedBy(String createdBy) { this.createdBy = createdBy; }
    public Patient getPatient() { return patient; }
    public Doctor getDoctor() { return doctor; }
    public TimeSlot getSlot() { return slot; }
    public ConsultationNote getNote() { return note; }
    public void setNote(ConsultationNote note) { this.note = note; }
}
