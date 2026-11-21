package model;

/** Sends the confirmation by e-mail (Assignment 3: EmailNotification). */
public class EmailNotification extends Notification {
    private String emailAddress;
    private String subject;
    private boolean isHtml;
    private String smtpServer;

    public EmailNotification(String notificationId, String emailAddress, String smtpServer, boolean isHtml) {
        super(notificationId);
        this.emailAddress = emailAddress;
        this.smtpServer = smtpServer;
        this.isHtml = isHtml;
        this.subject = "Hospital appointment";
    }

    public EmailNotification(String notificationId, String emailAddress) {
        this(notificationId, emailAddress, "smtp.hospital.local", false);
    }

    public String formatMessage(Appointment app, String event) {
        setSubject("Appointment " + event);
        String text = "Dear " + app.getPatient().getName() + ",\n"
                    + "Your appointment " + app.getAppointmentId() + " with " + app.getDoctor().getName()
                    + " on " + app.getSlot().getStartDateTime() + " is " + event + ".\n"
                    + "Reference number: " + app.getAppointmentId();
        setMessage(text);
        return text;
    }

    public boolean send() {
        if (emailAddress != null && emailAddress.contains("@")) {
            System.out.println("[EMAIL via " + smtpServer + " to " + emailAddress + "] Subject: " + subject);
            System.out.println(getMessage());
            setStatus("SENT");
            setSentAt("2026-11-22 08:00");
            return true;
        }
        return false;
    }

    public void setSubject(String s) { this.subject = s; }
    public String getSubject() { return subject; }
    public String getEmailAddress() { return emailAddress; }
    public void setEmailAddress(String emailAddress) { this.emailAddress = emailAddress; }
    public boolean isHtml() { return isHtml; }
    public void setHtml(boolean isHtml) { this.isHtml = isHtml; }
    public String getSmtpServer() { return smtpServer; }
}
