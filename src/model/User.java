package model;

/** Abstract parent class of all system users (Assignment 3: User). */
public abstract class User {
    private String userId;
    private String name;
    private String email;
    private String phone;
    private String passwordHash;
    private boolean isActive;

    // Constructor 1: all details
    public User(String userId, String name, String email, String phone, String password) {
        this.userId = userId;
        this.name = name;
        this.email = email;
        this.phone = phone;
        this.passwordHash = hash(password);
        this.isActive = true;
    }

    // Constructor 2 (overloaded): phone not given
    public User(String userId, String name, String email, String password) {
        this(userId, name, email, "not given", password);
    }

    private String hash(String text) {
        return "H" + text.hashCode();
    }

    // ----- concrete methods (shared by all roles) -----
    public boolean login(String email, String pwd) {
        boolean emailOk = this.email.equals(email);
        boolean passwordOk = passwordHash.equals(hash(pwd));
        if (isActive && emailOk && passwordOk) {
            return true;
        }
        return false;
    }

    public void logout() {
        System.out.println(name + " has been logged out.");
    }

    public boolean updateProfile(String newName, String newPhone) {
        if (newName != null && newName.length() > 0) {
            this.name = newName;
            this.phone = newPhone;
            return true;
        }
        return false;
    }

    public String describe() {
        return getRole() + " " + userId + ": " + name + " <" + email + ">";
    }

    // ----- abstract methods (every role must override them) -----
    public abstract String getRole();

    public abstract String[] getMenuOptions();

    // ----- getters and setters -----
    public String getUserId() { return userId; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    public String getPasswordHash() { return passwordHash; }
    public void changePassword(String newPassword) { this.passwordHash = hash(newPassword); }
    public boolean isActive() { return isActive; }
    public void setActive(boolean isActive) { this.isActive = isActive; }
}
