package model;

/** NEW in Assignment 5: a third channel added as one new subclass (OCP). */
public class PushNotification extends Notification {
    private String deviceToken;
    private String appName;

    public PushNotification(String notificationId, String deviceToken, String appName) {
        super(notificationId);
        this.deviceToken = deviceToken;
        this.appName = appName;
    }

    // Constructor 2 (overloaded)
    public PushNotification(String notificationId, String deviceToken) {
        this(notificationId, deviceToken, "HospitalApp");
    }

    // Constructor 3 (overloaded): prototype object kept by the NotificationService
    public PushNotification() {
        this("PROTOTYPE", "");
    }

    @Override
    public String getChannelName() { return "PUSH"; }

    @Override
    public Notification createFor(String notificationId, Patient patient) {
        return new PushNotification(notificationId, "device-" + patient.getUserId());
    }

    @Override
    public String formatMessage(Appointment app, String event) {
        String text = app.getAppointmentId() + " " + event + " - " + app.getSlot().getStartDateTime();
        setMessage(text);
        return text;
    }

    @Override
    public boolean send() {
        if (deviceToken != null && deviceToken.length() > 0) {
            setDeliveryLog("[PUSH via " + appName + " to " + deviceToken + "]\n" + getMessage());
            setStatus("SENT");
            return true;
        }
        return false;
    }

    public String getDeviceToken() { return deviceToken; }
    public void setDeviceToken(String deviceToken) { this.deviceToken = deviceToken; }
    public String getAppName() { return appName; }
    public void setAppName(String appName) { this.appName = appName; }
}
