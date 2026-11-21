package model;

/** Abstract parent of all confirmation messages (Assignment 3: Notification). */
public abstract class Notification {
    private String notificationId;
    private String message;
    private String sentAt;
    private String status;

    public Notification(String notificationId) {
        this.notificationId = notificationId;
        this.message = "";
        this.sentAt = "not sent";
        this.status = "CREATED";
    }

    // concrete method: the same for every channel
    public void logFailure(String reason) {
        status = "FAILED";
        System.out.println("[LOG] Notification " + notificationId + " failed: " + reason);
    }

    // abstract methods: every channel does these in its own way
    public abstract boolean send();

    public abstract String formatMessage(Appointment app, String event);

    public String getNotificationId() { return notificationId; }
    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
    public String getSentAt() { return sentAt; }
    public void setSentAt(String sentAt) { this.sentAt = sentAt; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}
