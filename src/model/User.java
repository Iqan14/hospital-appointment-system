package model;

/** Abstract parent of all system users (Patient, Receptionist, Doctor, Administrator). */
public abstract class User {
    // Names of the GUI screens; every role lists the screens it may open.
    public static final String SCREEN_LOGIN = "Login";
    public static final String SCREEN_BOOKING = "Find & Book";
    public static final String SCREEN_APPOINTMENTS = "Appointments";
    public static final String SCREEN_DOCTOR = "Doctor Desk";
    public static final String SCREEN_ADMIN = "Administration";

    private String userId;
    private String name;
    private String email;
    private String phone;
    private String passwordHash;
    private boolean isActive;
    private boolean loggedIn;

    // Constructor 1: full details
    public User(String userId, String name, String email, String phone, String password) {
        this.userId = userId;
        this.name = name;
        this.email = email;
        this.phone = phone;
        this.passwordHash = hash(password);
        this.isActive = true;
        this.loggedIn = false;
    }

    // Constructor 2 (overloaded): no phone number
    public User(String userId, String name, String email, String password) {
        this(userId, name, email, "not given", password);
    }

    private static String hash(String password) {
        return "H" + password.hashCode();
    }

    public boolean login(String email, String password) {
        boolean ok = isActive && this.email.equalsIgnoreCase(email) && passwordHash.equals(hash(password));
        if (ok) {
            loggedIn = true;
        }
        return ok;
    }

    public void logout() {
        loggedIn = false;
    }

    public String describe() {
        return getRole() + " " + userId + ": " + name + " <" + email + ">";
    }

    // ----- abstract methods: every role must override them -----
    public abstract String getRole();

    public abstract String[] getMenuOptions();

    /** Screens of the GUI that this role may open (runtime polymorphism instead of if/else on the role). */
    public abstract String[] getAllowedScreens();

    // ----- permission hooks with a safe default; roles override them -----
    public boolean canActForPatients() {
        return false;
    }

    public boolean canRecordNotes() {
        return false;
    }

    public boolean canAccess(String screen) {
        String[] allowed = getAllowedScreens();
        for (int i = 0; i < allowed.length; i++) {
            if (allowed[i].equals(screen)) {
                return true;
            }
        }
        return false;
    }

    // ----- getters and setters -----
    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    public boolean isActive() { return isActive; }
    public void setActive(boolean active) { this.isActive = active; }
    public boolean isLoggedIn() { return loggedIn; }
}
