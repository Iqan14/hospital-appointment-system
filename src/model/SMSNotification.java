package model;

/** Sends the confirmation as a short text message (Assignment 3: SMSNotification). */
public class SMSNotification extends Notification {
    private String phoneNumber;
    private String senderId;
    private int maxLength;
    private String smsProvider;

    public SMSNotification(String notificationId, String phoneNumber, String senderId,
                           int maxLength, String smsProvider) {
        super(notificationId);
        this.phoneNumber = phoneNumber;
        this.senderId = senderId;
        this.maxLength = maxLength;
        this.smsProvider = smsProvider;
    }

    public SMSNotification(String notificationId, String phoneNumber) {
        this(notificationId, phoneNumber, "HOSPITAL", 160, "SMS-Gateway");
    }

    public String truncate(String text) {
        if (text.length() > maxLength) {
            return text.substring(0, maxLength - 3) + "...";
        }
        return text;
    }

    public String formatMessage(Appointment app, String event) {
        String text = "Appt " + app.getAppointmentId() + " " + event + ": "
                    + app.getSlot().getStartDateTime() + ", " + app.getDoctor().getName();
        String shortText = truncate(text);
        setMessage(shortText);
        return shortText;
    }

    public boolean send() {
        boolean phoneOk = phoneNumber != null && phoneNumber.length() >= 10;
        if (phoneOk) {
            System.out.println("[SMS via " + smsProvider + " from " + senderId + " to " + phoneNumber + "]");
            System.out.println(getMessage());
            setStatus("SENT");
            setSentAt("2026-11-22 08:00");
            return true;
        }
        return false;
    }

    public String getPhoneNumber() { return phoneNumber; }
    public void setPhoneNumber(String phoneNumber) { this.phoneNumber = phoneNumber; }
    public String getSenderId() { return senderId; }
    public int getMaxLength() { return maxLength; }
    public void setMaxLength(int maxLength) { this.maxLength = maxLength; }
    public String getSmsProvider() { return smsProvider; }
}
