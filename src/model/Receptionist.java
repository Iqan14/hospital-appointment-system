package model;

public class Receptionist extends User {
    private String employeeId;
    private String deskNo;
    private String shift;
    private String joinDate;

    public Receptionist(String userId, String name, String email, String phone, String password,
                        String employeeId, String deskNo, String shift, String joinDate) {
        super(userId, name, email, phone, password);
        this.employeeId = employeeId;
        this.deskNo = deskNo;
        this.shift = shift;
        this.joinDate = joinDate;
    }

    // Constructor 2 (overloaded)
    public Receptionist(String userId, String name, String email, String password, String employeeId) {
        super(userId, name, email, password);
        this.employeeId = employeeId;
        this.deskNo = "1";
        this.shift = "Morning";
        this.joinDate = "unknown";
    }

    @Override
    public String getRole() { return "RECEPTIONIST"; }

    @Override
    public String[] getMenuOptions() {
        return new String[] { "Book for a patient", "Cancel for a patient",
                              "Reschedule for a patient", "Daily appointments" };
    }

    @Override
    public String[] getAllowedScreens() {
        return new String[] { SCREEN_LOGIN, SCREEN_BOOKING, SCREEN_APPOINTMENTS, SCREEN_DOCTOR };
    }

    @Override
    public boolean canActForPatients() { return true; }

    @Override
    public String describe() { return super.describe() + " | desk " + deskNo; }

    public String getEmployeeId() { return employeeId; }
    public void setEmployeeId(String employeeId) { this.employeeId = employeeId; }
    public String getDeskNo() { return deskNo; }
    public void setDeskNo(String deskNo) { this.deskNo = deskNo; }
    public String getShift() { return shift; }
    public void setShift(String shift) { this.shift = shift; }
    public String getJoinDate() { return joinDate; }
    public void setJoinDate(String joinDate) { this.joinDate = joinDate; }
}
