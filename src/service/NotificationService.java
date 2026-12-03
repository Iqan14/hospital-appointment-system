package service;

import model.Appointment;
import model.Notification;

/**
 * SRP: sends confirmation messages.
 * OCP: the channels are a list of Notification objects; a new channel is a new subclass of Notification.
 * DIP: the channels are passed in through the constructor; this class never uses "new EmailNotification()".
 */
public class NotificationService {
    private Notification[] channels;
    private int sentCount = 0;

    public NotificationService(Notification[] channels) {
        this.channels = channels;
    }

    public String[] getChannelNames() {
        String[] names = new String[channels.length];
        for (int i = 0; i < channels.length; i++) {
            names[i] = channels[i].getChannelName();
        }
        return names;
    }

    private Notification findChannel(String channelName) {
        for (int i = 0; i < channels.length; i++) {
            if (channels[i].getChannelName().equalsIgnoreCase(channelName)) {
                return channels[i];
            }
        }
        return null;
    }

    /** Builds, formats and sends the message; polymorphism chooses the channel code. */
    public OperationResult send(Appointment app, String event, String channelName) {
        Notification prototype = findChannel(channelName);
        if (prototype == null) {
            return OperationResult.fail("Unknown notification channel: " + channelName);
        }
        sentCount++;
        Notification n = prototype.createFor("N" + sentCount, app.getPatient());
        n.formatMessage(app, event);
        boolean sent = n.send();
        if (!sent) {
            n.logFailure("Confirmation could not be sent");
            return OperationResult.fail("The confirmation could not be sent (" + n.getChannelName()
                    + "), but the appointment stays valid.");
        }
        OperationResult r = OperationResult.ok("Confirmation sent by " + n.getChannelName() + ".");
        r.setDetails(n.getDeliveryLog());
        return r;
    }
}
