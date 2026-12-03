package service;

import model.Appointment;
import model.User;

/** Result of a service operation: the GUI only shows it (no exceptions, no console output). */
public class OperationResult {
    private boolean success;
    private String message;
    private String details;          // receipt text, notification text, ...
    private Appointment appointment;
    private User user;

    public OperationResult(boolean success, String message) {
        this.success = success;
        this.message = message;
        this.details = "";
    }

    public static OperationResult ok(String message) { return new OperationResult(true, message); }

    public static OperationResult fail(String message) { return new OperationResult(false, message); }

    public boolean isSuccess() { return success; }
    public String getMessage() { return message; }
    public String getDetails() { return details; }
    public void setDetails(String details) { this.details = details; }
    public Appointment getAppointment() { return appointment; }
    public void setAppointment(Appointment appointment) { this.appointment = appointment; }
    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }
}
