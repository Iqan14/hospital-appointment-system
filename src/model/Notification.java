package model;

/**
 * Abstract parent of all confirmation channels.
 * createFor() and getChannelName() make the class open for extension (OCP):
 * a new channel is a new subclass, no existing class is edited.
 */
public abstract class Notification {
    private String notificationId;
    private String message;
    private String sentAt;
    private String status;
    private String deliveryLog;      // text that shows how the channel delivered the message

    public Notification(String notificationId) {
        this.notificationId = notificationId;
        this.message = "";
        this.sentAt = "2026-11-22 08:00";
        this.status = "NEW";
        this.deliveryLog = "";
    }

    // concrete method: the same for every channel
    public void logFailure(String reason) {
        status = "FAILED: " + reason;
    }

    // abstract methods: every channel does these in its own way
    public abstract boolean send();

    public abstract String formatMessage(Appointment app, String event);

    /** Name shown to the user, e.g. "EMAIL". */
    public abstract String getChannelName();

    /** Creates a ready-to-use notification of this channel for one patient (factory method). */
    public abstract Notification createFor(String notificationId, Patient patient);

    public String getNotificationId() { return notificationId; }
    public void setNotificationId(String notificationId) { this.notificationId = notificationId; }
    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
    public String getSentAt() { return sentAt; }
    public void setSentAt(String sentAt) { this.sentAt = sentAt; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getDeliveryLog() { return deliveryLog; }
    public void setDeliveryLog(String deliveryLog) { this.deliveryLog = deliveryLog; }
}
