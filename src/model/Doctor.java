package model;

/** Doctor: child of User; has a Schedule (composition) (Assignment 3: Doctor). */
public class Doctor extends User {
    private String doctorId;
    private String specialization;
    private String qualification;
    private double consultationFee;
    private Schedule schedule;          // composition: the schedule belongs to this doctor only

    // Constructor 1: full details
    public Doctor(String userId, String name, String email, String phone, String password,
                  String doctorId, String specialization, String qualification, double consultationFee) {
        super(userId, name, email, phone, password);
        this.doctorId = doctorId;
        this.specialization = specialization;
        this.qualification = qualification;
        this.consultationFee = consultationFee;
        this.schedule = new Schedule(doctorId, 9, 13, 60);   // created together with the doctor
    }

    // Constructor 2 (overloaded): default qualification
    public Doctor(String userId, String name, String email, String password,
                  String doctorId, String specialization, double consultationFee) {
        this(userId, name, email, "not given", password, doctorId, specialization, "MBBS", consultationFee);
    }

    // ----- operations from Assignment 3 -----
    public TimeSlot[] getAvailableSlots(String date) {
        return schedule.getFreeSlots(date);
    }

    public boolean updateSchedule(int startHour, int endHour, int slotMin) {
        boolean changed = schedule.updateHours(startHour, endHour);
        if (changed && slotMin > 0) {
            schedule.setSlotMinutes(slotMin);
        }
        return changed;
    }

    public Appointment[] viewDailyAppointments(AppointmentController c, String date) {
        return c.getDailyAppointments(doctorId, date);
    }

    public ConsultationNote recordNotes(Appointment app, String text) {
        if (app == null || text == null || text.length() == 0) {
            return null;
        }
        boolean mine = app.getDoctor().getDoctorId().equals(doctorId);
        boolean allowed = app.getStatus().equals(Appointment.CONFIRMED)
                          || app.getStatus().equals(Appointment.COMPLETED);
        if (mine && allowed) {
            ConsultationNote note = new ConsultationNote("N-" + app.getAppointmentId(), text);
            note.save(text);
            app.setNote(note);
            app.markCompleted();
            return note;
        }
        return null;
    }

    public String getRole() {
        return "DOCTOR";
    }

    public String[] getMenuOptions() {
        return new String[] { "My schedule", "Daily appointments", "Record consultation notes" };
    }

    public String describe() {
        return super.describe() + " | " + specialization + ", fee Rs. " + consultationFee;
    }

    public String getDoctorId() { return doctorId; }
    public void setDoctorId(String doctorId) { this.doctorId = doctorId; }
    public String getSpecialization() { return specialization; }
    public void setSpecialization(String specialization) { this.specialization = specialization; }
    public String getQualification() { return qualification; }
    public void setQualification(String qualification) { this.qualification = qualification; }
    public double getConsultationFee() { return consultationFee; }
    public void setConsultationFee(double consultationFee) { this.consultationFee = consultationFee; }
    public Schedule getSchedule() { return schedule; }
}
