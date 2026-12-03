package main;

import javax.swing.SwingUtilities;

import model.EmailNotification;
import model.Notification;
import model.PaymentGateway;
import model.PaymentProcessor;
import model.PushNotification;
import model.SMSNotification;
import service.AppointmentService;
import service.AuthService;
import service.DoctorService;
import service.FeeCalculator;
import service.HospitalRepository;
import service.NotificationService;
import service.ReportService;
import service.SampleData;
import ui.MainFrame;

/**
 * Composition root: the only place that chooses the concrete classes (DIP) and passes them
 * to the classes that need them through their constructors.
 * Run this class to start the GUI.
 */
public class Main {

    public static void main(String[] args) {
        HospitalRepository repo = new HospitalRepository();
        SampleData.load(repo);

        // concrete implementations are chosen here, once
        PaymentProcessor gateway = new PaymentGateway();
        Notification[] channels = { new EmailNotification(), new SMSNotification(), new PushNotification() };

        // dependency injection through constructors
        NotificationService notifier = new NotificationService(channels);
        final AuthService auth = new AuthService(repo);
        final DoctorService doctors = new DoctorService(repo);
        final AppointmentService appointments = new AppointmentService(repo, new FeeCalculator(), gateway, notifier);
        final ReportService reports = new ReportService(repo);

        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                new MainFrame(auth, doctors, appointments, reports).setVisible(true);
            }
        });
    }
}
