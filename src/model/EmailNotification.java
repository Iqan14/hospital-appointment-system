package model;

public class EmailNotification extends Notification {
    private String emailAddress;
    private String subject;
    private String smtpServer;
    private boolean isHtml;

    public EmailNotification(String notificationId, String emailAddress, String smtpServer, boolean isHtml) {
        super(notificationId);
        this.emailAddress = emailAddress;
        this.smtpServer = smtpServer;
        this.isHtml = isHtml;
        this.subject = "";
    }

    // Constructor 2 (overloaded)
    public EmailNotification(String notificationId, String emailAddress) {
        this(notificationId, emailAddress, "smtp.hospital.local", false);
    }

    // Constructor 3 (overloaded): prototype object kept by the NotificationService
    public EmailNotification() {
        this("PROTOTYPE", "");
    }

    @Override
    public String getChannelName() { return "EMAIL"; }

    @Override
    public Notification createFor(String notificationId, Patient patient) {
        return new EmailNotification(notificationId, patient.getEmail());
    }

    @Override
    public String formatMessage(Appointment app, String event) {
        setSubject("Appointment " + event);
        String text = "Dear " + app.getPatient().getName() + ",\n"
                + "Your appointment " + app.getAppointmentId() + " with " + app.getDoctor().getTitleName()
                + " on " + app.getSlot().getStartDateTime() + " is " + event + ".\n"
                + "Reference number: " + app.getAppointmentId();
        setMessage(text);
        return text;
    }

    @Override
    public boolean send() {
        if (emailAddress != null && emailAddress.contains("@")) {
            setDeliveryLog("[EMAIL via " + smtpServer + " to " + emailAddress + "] Subject: " + subject
                    + "\n" + getMessage());
            setStatus("SENT");
            return true;
        }
        return false;
    }

    public String getEmailAddress() { return emailAddress; }
    public void setEmailAddress(String emailAddress) { this.emailAddress = emailAddress; }
    public String getSubject() { return subject; }
    public void setSubject(String subject) { this.subject = subject; }
    public String getSmtpServer() { return smtpServer; }
    public void setSmtpServer(String smtpServer) { this.smtpServer = smtpServer; }
    public boolean isHtml() { return isHtml; }
    public void setHtml(boolean html) { this.isHtml = html; }
}
