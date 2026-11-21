package model;

/** Administrator: child of User (Assignment 3: Administrator). */
public class Administrator extends User {
    private String adminId;
    private String designation;
    private int accessLevel;

    public Administrator(String userId, String name, String email, String phone, String password,
                         String adminId, String designation, int accessLevel) {
        super(userId, name, email, phone, password);
        this.adminId = adminId;
        this.designation = designation;
        this.accessLevel = accessLevel;
    }

    // ----- operations from Assignment 3 -----
    public boolean addUser(User[] users, int count, User u) {
        if (accessLevel >= 1 && count < users.length) {
            users[count] = u;
            return true;
        }
        return false;
    }

    public boolean updateUser(User[] users, int count, String userId, String newName, String newPhone) {
        for (int i = 0; i < count; i++) {
            if (users[i].getUserId().equals(userId)) {
                return users[i].updateProfile(newName, newPhone);
            }
        }
        return false;
    }

    public boolean deactivateUser(User[] users, int count, String userId) {
        for (int i = 0; i < count; i++) {
            if (users[i].getUserId().equals(userId) && accessLevel >= 1) {
                users[i].setActive(false);
                return true;
            }
        }
        return false;
    }

    public Report generateReport(String from, String to, Appointment[] list, int count) {
        Report r = new Report("RPT-" + from, from, to);
        r.generate(list, count);
        return r;
    }

    public String getRole() {
        return "ADMINISTRATOR";
    }

    public String[] getMenuOptions() {
        return new String[] { "Manage users and doctors", "Generate reports" };
    }

    public String describe() {
        return super.describe() + " | " + designation + ", access level " + accessLevel;
    }

    public String getAdminId() { return adminId; }
    public void setAdminId(String adminId) { this.adminId = adminId; }
    public String getDesignation() { return designation; }
    public void setDesignation(String designation) { this.designation = designation; }
    public int getAccessLevel() { return accessLevel; }
    public void setAccessLevel(int accessLevel) { this.accessLevel = accessLevel; }
}
