package ui;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import javax.swing.BorderFactory;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JOptionPane;
import javax.swing.JTabbedPane;
import javax.swing.event.ChangeEvent;
import javax.swing.event.ChangeListener;

import model.User;
import service.AppointmentService;
import service.AuthService;
import service.DoctorService;
import service.ReportService;

/**
 * The main window: one JTabbedPane with five screens.
 * DIP: all services are passed in through the constructor; this class never creates them.
 * Each role may open only the tabs returned by User.getAllowedScreens().
 */
public class MainFrame extends JFrame implements LoginListener, ChangeListener, ActionListener {
    private static final long serialVersionUID = 1L;

    private JTabbedPane tabs = new JTabbedPane();
    private LoginPanel loginPanel;
    private BookingPanel bookingPanel;
    private AppointmentsPanel appointmentsPanel;
    private DoctorPanel doctorPanel;
    private AdminPanel adminPanel;
    private JLabel statusLabel = new JLabel("  Not logged in");
    private JMenuItem logoutItem = new JMenuItem("Logout");
    private JMenuItem exitItem = new JMenuItem("Exit");
    private JMenuItem aboutItem = new JMenuItem("About");

    public MainFrame(AuthService authService, DoctorService doctorService,
                     AppointmentService appointmentService, ReportService reportService) {
        super("Hospital Appointment System");
        loginPanel = new LoginPanel(authService, this);
        bookingPanel = new BookingPanel(doctorService, appointmentService, authService);
        appointmentsPanel = new AppointmentsPanel(appointmentService, authService);
        doctorPanel = new DoctorPanel(doctorService, appointmentService);
        adminPanel = new AdminPanel(authService, reportService);

        tabs.setFont(UiHelper.HEADER_FONT);
        tabs.addTab(User.SCREEN_LOGIN, loginPanel);
        tabs.addTab(User.SCREEN_BOOKING, bookingPanel);
        tabs.addTab(User.SCREEN_APPOINTMENTS, appointmentsPanel);
        tabs.addTab(User.SCREEN_DOCTOR, doctorPanel);
        tabs.addTab(User.SCREEN_ADMIN, adminPanel);
        tabs.addChangeListener(this);

        statusLabel.setFont(UiHelper.BODY_FONT);
        statusLabel.setBorder(BorderFactory.createEmptyBorder(4, 8, 4, 8));
        setLayout(new BorderLayout());
        add(tabs, BorderLayout.CENTER);
        add(statusLabel, BorderLayout.SOUTH);
        setJMenuBar(buildMenuBar());
        applyAccess(null);

        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(new Dimension(1080, 740));
        setLocationRelativeTo(null);
    }

    private JMenuBar buildMenuBar() {
        JMenuBar bar = new JMenuBar();
        JMenu file = new JMenu("File");
        JMenu help = new JMenu("Help");
        logoutItem.addActionListener(this);
        exitItem.addActionListener(this);
        aboutItem.addActionListener(this);
        file.add(logoutItem);
        file.add(exitItem);
        help.add(aboutItem);
        bar.add(file);
        bar.add(help);
        return bar;
    }

    /** Enables only the tabs that the user may open; null means nobody is logged in. */
    private void applyAccess(User user) {
        for (int i = 0; i < tabs.getTabCount(); i++) {
            String title = tabs.getTitleAt(i);
            boolean allowed = title.equals(User.SCREEN_LOGIN) || (user != null && user.canAccess(title));
            tabs.setEnabledAt(i, allowed);
        }
        bookingPanel.setCurrentUser(user);
        appointmentsPanel.setCurrentUser(user);
        doctorPanel.setCurrentUser(user);
        adminPanel.setCurrentUser(user);
        logoutItem.setEnabled(user != null);
    }

    @Override
    public void userLoggedIn(User user) {
        applyAccess(user);
        statusLabel.setText("  Logged in as " + user.getName() + "  (" + user.getRole() + ")");
        String[] screens = user.getAllowedScreens();
        if (screens.length > 1) {                            // open the first working screen of the role
            tabs.setSelectedIndex(tabs.indexOfTab(screens[1]));
        }
    }

    @Override
    public void userLoggedOut() {
        applyAccess(null);
        statusLabel.setText("  Not logged in");
        tabs.setSelectedIndex(0);
    }

    @Override
    public void stateChanged(ChangeEvent e) {
        if (tabs.getSelectedComponent() == appointmentsPanel) {
            appointmentsPanel.refresh();                    // always show the current data
        } else if (tabs.getSelectedComponent() == adminPanel && statusLabel.getText().contains("ADMINISTRATOR")) {
            adminPanel.refreshUsers();
        }
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        Object source = e.getSource();
        if (source == logoutItem) {
            loginPanel.logout();
        } else if (source == exitItem) {
            System.exit(0);
        } else if (source == aboutItem) {
            JOptionPane.showMessageDialog(this,
                    "Hospital Appointment System\nSyed Muhammad Iqan Hashmi (24P-0503)\nSoftware Design and Analysis, Assignment 5",
                    "About", JOptionPane.INFORMATION_MESSAGE);
        }
    }
}
