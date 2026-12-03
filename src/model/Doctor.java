package model;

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
        this.schedule.generateSlots(7);
    }

    // Constructor 2 (overloaded)
    public Doctor(String userId, String name, String email, String password,
                  String doctorId, String specialization, double consultationFee) {
        this(userId, name, email, "not given", password, doctorId, specialization, "MBBS", consultationFee);
    }

    public TimeSlot[] getAvailableSlots(String date) {
        return schedule.getFreeSlots(date);
    }

    public String getTitleName() { return "Dr. " + getName(); }

    @Override
    public String getRole() { return "DOCTOR"; }

    @Override
    public String[] getMenuOptions() {
        return new String[] { "My schedule", "Daily appointments", "Record consultation notes" };
    }

    @Override
    public String[] getAllowedScreens() {
        return new String[] { SCREEN_LOGIN, SCREEN_DOCTOR };
    }

    @Override
    public boolean canRecordNotes() { return true; }

    @Override
    public String describe() { return super.describe() + " | " + specialization; }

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
