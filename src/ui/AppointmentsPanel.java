package ui;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;

import model.Appointment;
import model.Patient;
import model.TimeSlot;
import model.User;
import service.AppointmentService;
import service.AuthService;
import service.InputValidator;
import service.OperationResult;

/** Screen 3: view, cancel and reschedule appointments (Use Cases: View Appointments, Cancel, Reschedule). */
public class AppointmentsPanel extends JPanel implements ActionListener {
    private static final long serialVersionUID = 1L;

    private AppointmentService appointmentService;
    private AuthService authService;
    private User currentUser;

    private JComboBox<String> patientCombo = new JComboBox<String>();
    private JComboBox<String> channelCombo = new JComboBox<String>();
    private JComboBox<String> slotCombo = new JComboBox<String>();
    private JTextField newDateField = UiHelper.textField(10);
    private JButton refreshButton;
    private JButton cancelButton;
    private JButton loadSlotsButton;
    private JButton rescheduleButton;

    private DefaultTableModel model = UiHelper.tableModel(
            new String[] { "Ref", "Doctor", "Date", "Time", "Status", "Reason" });
    private JTable table = UiHelper.table(model);
    private Appointment[] shown = new Appointment[0];
    private TimeSlot[] comboSlots = new TimeSlot[0];
    private Patient[] patientList = new Patient[0];

    public AppointmentsPanel(AppointmentService appointmentService, AuthService authService) {
        this.appointmentService = appointmentService;
        this.authService = authService;
        String[] channels = appointmentService.getChannelNames();
        for (int i = 0; i < channels.length; i++) {
            channelCombo.addItem(channels[i]);
        }
        newDateField.setText("2026-11-25");
        buildScreen();
    }

    private void buildScreen() {
        setLayout(new BorderLayout());
        JPanel screen = UiHelper.screen();
        add(screen, BorderLayout.CENTER);

        refreshButton = UiHelper.button("Refresh", this);
        JPanel north = new JPanel(new BorderLayout());
        north.setOpaque(false);
        north.add(UiHelper.title("Appointments"), BorderLayout.WEST);
        JPanel tools = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 4));
        tools.setOpaque(false);
        tools.add(UiHelper.label("Patient:"));
        tools.add(patientCombo);
        tools.add(refreshButton);
        north.add(tools, BorderLayout.EAST);
        screen.add(north, BorderLayout.NORTH);

        screen.add(UiHelper.tableBlock("Select an appointment", table), BorderLayout.CENTER);

        cancelButton = UiHelper.dangerButton("Cancel selected appointment", this);
        loadSlotsButton = UiHelper.button("Load free slots", this);
        rescheduleButton = UiHelper.button("Reschedule selected appointment", this);
        JPanel rowCancel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        rowCancel.setOpaque(false);
        rowCancel.add(UiHelper.label("Send confirmation by:"));
        rowCancel.add(channelCombo);
        rowCancel.add(cancelButton);
        JPanel rowMove = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        rowMove.setOpaque(false);
        rowMove.add(UiHelper.label("New date (yyyy-MM-dd):"));
        rowMove.add(newDateField);
        rowMove.add(loadSlotsButton);
        rowMove.add(UiHelper.label("New slot:"));
        rowMove.add(slotCombo);
        rowMove.add(rescheduleButton);
        JPanel south = new JPanel(new BorderLayout(0, 4));
        south.setOpaque(false);
        south.add(UiHelper.sectionHeader("Change the selected appointment (rescheduling needs 24 hours notice)"),
                  BorderLayout.NORTH);
        JPanel rows = new JPanel(new GridLayout(2, 1));
        rows.setOpaque(false);
        rows.add(rowCancel);
        rows.add(rowMove);
        south.add(rows, BorderLayout.CENTER);
        screen.add(south, BorderLayout.SOUTH);
    }

    public void setCurrentUser(User user) {
        this.currentUser = user;
        patientCombo.removeAllItems();
        patientList = new Patient[0];
        UiHelper.clear(model);
        shown = new Appointment[0];
        slotCombo.removeAllItems();
        if (user == null) {
            patientCombo.setEnabled(false);
            return;
        }
        if (user.canActForPatients()) {
            patientList = authService.getPatients();
            for (int i = 0; i < patientList.length; i++) {
                patientCombo.addItem(patientList[i].getUserId() + " - " + patientList[i].getName());
            }
            patientCombo.setEnabled(true);
        } else {
            patientCombo.addItem(user.getUserId() + " - " + user.getName());
            patientCombo.setEnabled(false);
        }
        refresh();
    }

    private String selectedPatientId() {
        if (currentUser.canActForPatients()) {
            int i = patientCombo.getSelectedIndex();
            return i < 0 ? null : patientList[i].getUserId();
        }
        return currentUser.getUserId();
    }

    public void refresh() {
        UiHelper.clear(model);
        shown = new Appointment[0];
        if (currentUser == null || selectedPatientId() == null) {
            return;
        }
        shown = appointmentService.getAppointmentsOfPatient(selectedPatientId());
        for (int i = 0; i < shown.length; i++) {
            Appointment a = shown[i];
            model.addRow(new Object[] { a.getAppointmentId(), a.getDoctor().getTitleName(), a.getSlot().getDate(),
                                        a.getSlot().getStartTime() + " - " + a.getSlot().getEndTime(),
                                        a.getStatus(), a.getReason() });
        }
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        Object source = e.getSource();
        if (source == refreshButton) {
            refresh();
        } else if (source == cancelButton) {
            doCancel();
        } else if (source == loadSlotsButton) {
            doLoadSlots();
        } else if (source == rescheduleButton) {
            doReschedule();
        }
    }

    private Appointment selectedAppointment() {
        int row = table.getSelectedRow();
        if (row < 0) {
            UiHelper.showError(this, "Please select an appointment in the table first.");
            return null;
        }
        return shown[row];
    }

    private void doCancel() {
        Appointment a = selectedAppointment();
        if (a == null) {
            return;
        }
        if (!UiHelper.confirm(this, "Cancel appointment " + a.getAppointmentId() + " with "
                + a.getDoctor().getTitleName() + " on " + a.getSlot().getStartDateTime() + "?", "Confirm cancellation")) {
            return;
        }
        OperationResult r = appointmentService.cancelAppointment(a.getAppointmentId(),
                (String) channelCombo.getSelectedItem());
        if (r.isSuccess()) {
            UiHelper.showText(this, "Appointment cancelled", r.getMessage() + "\n\n" + r.getDetails());
        } else {
            UiHelper.showError(this, r.getMessage());
        }
        refresh();
    }

    private void doLoadSlots() {
        Appointment a = selectedAppointment();
        if (a == null) {
            return;
        }
        String error = InputValidator.checkDate("The new date", newDateField.getText());
        if (error != null) {
            UiHelper.showError(this, error);
            return;
        }
        comboSlots = appointmentService.getFreeSlotsForAppointment(a.getAppointmentId(), newDateField.getText().trim());
        slotCombo.removeAllItems();
        for (int i = 0; i < comboSlots.length; i++) {
            slotCombo.addItem(comboSlots[i].getSlotId() + "  " + comboSlots[i].getStartTime()
                    + "-" + comboSlots[i].getEndTime());
        }
        if (comboSlots.length == 0) {
            UiHelper.showInfo(this, "No free slots on that date. Please choose another date.");
        }
    }

    private void doReschedule() {
        Appointment a = selectedAppointment();
        if (a == null) {
            return;
        }
        int s = slotCombo.getSelectedIndex();
        if (s < 0) {
            UiHelper.showError(this, "Press 'Load free slots' and choose a new slot first.");
            return;
        }
        OperationResult r = appointmentService.rescheduleAppointment(a.getAppointmentId(),
                comboSlots[s].getSlotId(), (String) channelCombo.getSelectedItem());
        if (r.isSuccess()) {
            UiHelper.showText(this, "Appointment rescheduled", r.getMessage() + "\n\n" + r.getDetails());
        } else {
            UiHelper.showError(this, r.getMessage());
        }
        slotCombo.removeAllItems();
        comboSlots = new TimeSlot[0];
        refresh();
    }
}
