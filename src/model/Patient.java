package model;

public class Patient extends User {
    private String patientNo;
    private String dateOfBirth;
    private char gender;
    private String address;

    // Constructor 1: full details
    public Patient(String userId, String name, String email, String phone, String password,
                   String patientNo, String dateOfBirth, char gender, String address) {
        super(userId, name, email, phone, password);
        this.patientNo = patientNo;
        this.dateOfBirth = dateOfBirth;
        this.gender = gender;
        this.address = address;
    }

    // Constructor 2 (overloaded): used for quick registration
    public Patient(String userId, String name, String email, String password, String patientNo) {
        super(userId, name, email, password);
        this.patientNo = patientNo;
        this.dateOfBirth = "unknown";
        this.gender = 'U';
        this.address = "not given";
    }

    @Override
    public String getRole() { return "PATIENT"; }

    @Override
    public String[] getMenuOptions() {
        return new String[] { "Search doctors", "View free slots", "Book appointment",
                              "Cancel appointment", "Reschedule appointment", "My appointments" };
    }

    @Override
    public String[] getAllowedScreens() {
        return new String[] { SCREEN_LOGIN, SCREEN_BOOKING, SCREEN_APPOINTMENTS };
    }

    @Override
    public String describe() { return super.describe() + " | patientNo " + patientNo; }

    public String getPatientNo() { return patientNo; }
    public void setPatientNo(String patientNo) { this.patientNo = patientNo; }
    public String getDateOfBirth() { return dateOfBirth; }
    public void setDateOfBirth(String dateOfBirth) { this.dateOfBirth = dateOfBirth; }
    public char getGender() { return gender; }
    public void setGender(char gender) { this.gender = gender; }
    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }
}
