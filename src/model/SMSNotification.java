package model;

public class SMSNotification extends Notification {
    private String phoneNumber;
    private String senderId;
    private int maxLength;
    private String smsProvider;

    public SMSNotification(String notificationId, String phoneNumber, String senderId, int maxLength) {
        super(notificationId);
        this.phoneNumber = phoneNumber;
        this.senderId = senderId;
        this.maxLength = maxLength;
        this.smsProvider = "SMS-Gateway";
    }

    // Constructor 2 (overloaded)
    public SMSNotification(String notificationId, String phoneNumber) {
        this(notificationId, phoneNumber, "HOSPITAL", 160);
    }

    // Constructor 3 (overloaded): prototype object kept by the NotificationService
    public SMSNotification() {
        this("PROTOTYPE", "");
    }

    @Override
    public String getChannelName() { return "SMS"; }

    @Override
    public Notification createFor(String notificationId, Patient patient) {
        return new SMSNotification(notificationId, patient.getPhone());
    }

    public String truncate(String text) {
        if (text.length() <= maxLength) {
            return text;
        }
        return text.substring(0, maxLength - 3) + "...";
    }

    @Override
    public String formatMessage(Appointment app, String event) {
        String text = "Appt " + app.getAppointmentId() + " " + event + ": "
                + app.getSlot().getStartDateTime() + ", " + app.getDoctor().getTitleName();
        String shortText = truncate(text);
        setMessage(shortText);
        return shortText;
    }

    @Override
    public boolean send() {
        boolean phoneOk = phoneNumber != null && phoneNumber.length() >= 10;
        if (phoneOk) {
            setDeliveryLog("[SMS via " + smsProvider + " from " + senderId + " to " + phoneNumber + "]\n"
                    + getMessage());
            setStatus("SENT");
            return true;
        }
        return false;
    }

    public String getPhoneNumber() { return phoneNumber; }
    public void setPhoneNumber(String phoneNumber) { this.phoneNumber = phoneNumber; }
    public String getSenderId() { return senderId; }
    public void setSenderId(String senderId) { this.senderId = senderId; }
    public int getMaxLength() { return maxLength; }
    public void setMaxLength(int maxLength) { this.maxLength = maxLength; }
    public String getSmsProvider() { return smsProvider; }
    public void setSmsProvider(String smsProvider) { this.smsProvider = smsProvider; }
}
