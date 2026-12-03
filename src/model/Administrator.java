package model;

public class Administrator extends User {
    private String adminId;
    private String designation;
    private int accessLevel;
    private String lastLogin;

    public Administrator(String userId, String name, String email, String phone, String password,
                         String adminId, String designation, int accessLevel) {
        super(userId, name, email, phone, password);
        this.adminId = adminId;
        this.designation = designation;
        this.accessLevel = accessLevel;
        this.lastLogin = "never";
    }

    // Constructor 2 (overloaded)
    public Administrator(String userId, String name, String email, String password, String adminId) {
        this(userId, name, email, "not given", password, adminId, "Administrator", 1);
    }

    @Override
    public String getRole() { return "ADMINISTRATOR"; }

    @Override
    public String[] getMenuOptions() {
        return new String[] { "Manage users and doctors", "Generate reports" };
    }

    @Override
    public String[] getAllowedScreens() {
        return new String[] { SCREEN_LOGIN, SCREEN_ADMIN };
    }

    @Override
    public String describe() { return super.describe() + " | " + designation; }

    public String getAdminId() { return adminId; }
    public void setAdminId(String adminId) { this.adminId = adminId; }
    public String getDesignation() { return designation; }
    public void setDesignation(String designation) { this.designation = designation; }
    public int getAccessLevel() { return accessLevel; }
    public void setAccessLevel(int accessLevel) { this.accessLevel = accessLevel; }
    public String getLastLogin() { return lastLogin; }
    public void setLastLogin(String lastLogin) { this.lastLogin = lastLogin; }
}
