package ui;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;

import model.Appointment;
import model.Doctor;
import model.User;
import service.AppointmentService;
import service.DoctorService;
import service.InputValidator;
import service.OperationResult;

/** Screen 4: daily appointment list and consultation notes (Use Cases: View Appointments, Record Notes). */
public class DoctorPanel extends JPanel implements ActionListener {
    private static final long serialVersionUID = 1L;

    private DoctorService doctorService;
    private AppointmentService appointmentService;
    private User currentUser;

    private JComboBox<String> doctorCombo = new JComboBox<String>();
    private JTextField dateField = UiHelper.textField(10);
    private JTextArea notesArea = UiHelper.textArea(4, 40, false);
    private JButton showButton;
    private JButton saveNotesButton;

    private DefaultTableModel model = UiHelper.tableModel(
            new String[] { "Ref", "Patient", "Time", "Status", "Reason", "Consultation notes" });
    private JTable table = UiHelper.table(model);
    private Appointment[] shown = new Appointment[0];
    private Doctor[] doctors = new Doctor[0];

    public DoctorPanel(DoctorService doctorService, AppointmentService appointmentService) {
        this.doctorService = doctorService;
        this.appointmentService = appointmentService;
        dateField.setText("2026-11-22");
        buildScreen();
    }

    private void buildScreen() {
        setLayout(new BorderLayout());
        JPanel screen = UiHelper.screen();
        add(screen, BorderLayout.CENTER);

        showButton = UiHelper.button("Show appointments", this);
        JPanel north = new JPanel(new BorderLayout());
        north.setOpaque(false);
        north.add(UiHelper.title("Doctor desk"), BorderLayout.WEST);
        JPanel tools = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 4));
        tools.setOpaque(false);
        tools.add(UiHelper.label("Doctor:"));
        tools.add(doctorCombo);
        tools.add(UiHelper.label("Date (yyyy-MM-dd):"));
        tools.add(dateField);
        tools.add(showButton);
        north.add(tools, BorderLayout.EAST);
        screen.add(north, BorderLayout.NORTH);

        screen.add(UiHelper.tableBlock("Appointments of the day", table), BorderLayout.CENTER);

        saveNotesButton = UiHelper.button("Save notes and complete", this);
        JPanel south = new JPanel(new BorderLayout(0, 6));
        south.setOpaque(false);
        south.add(UiHelper.sectionHeader("Consultation notes for the selected appointment"), BorderLayout.NORTH);
        south.add(new JScrollPane(notesArea), BorderLayout.CENTER);
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 4));
        buttons.setOpaque(false);
        buttons.add(saveNotesButton);
        south.add(buttons, BorderLayout.SOUTH);
        screen.add(south, BorderLayout.SOUTH);
    }

    public void setCurrentUser(User user) {
        this.currentUser = user;
        doctorCombo.removeAllItems();
        UiHelper.clear(model);
        shown = new Appointment[0];
        notesArea.setText("");
        if (user == null) {
            doctors = new Doctor[0];
            saveNotesButton.setEnabled(false);
            notesArea.setEditable(false);
            return;
        }
        if (user.canRecordNotes()) {                       // the doctor sees only his or her own list
            Doctor me = doctorService.findDoctorByUserId(user.getUserId());
            doctors = new Doctor[] { me };
            doctorCombo.setEnabled(false);
        } else {                                            // the receptionist chooses a doctor
            doctors = doctorService.getAllDoctors();
            doctorCombo.setEnabled(true);
        }
        for (int i = 0; i < doctors.length; i++) {
            doctorCombo.addItem(doctors[i].getDoctorId() + " - " + doctors[i].getTitleName());
        }
        saveNotesButton.setEnabled(user.canRecordNotes());
        notesArea.setEditable(user.canRecordNotes());
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        Object source = e.getSource();
        if (source == showButton) {
            doShow();
        } else if (source == saveNotesButton) {
            doSaveNotes();
        }
    }

    private void doShow() {
        String error = InputValidator.checkDate("The date", dateField.getText());
        if (error != null) {
            UiHelper.showError(this, error);
            return;
        }
        int d = doctorCombo.getSelectedIndex();
        if (d < 0) {
            UiHelper.showError(this, "Please choose a doctor.");
            return;
        }
        reload(doctors[d].getDoctorId());
        if (shown.length == 0) {
            UiHelper.showInfo(this, "No appointments on " + dateField.getText().trim() + ".");
        }
    }

    private void reload(String doctorId) {
        shown = appointmentService.getDailyAppointments(doctorId, dateField.getText().trim());
        UiHelper.clear(model);
        for (int i = 0; i < shown.length; i++) {
            Appointment a = shown[i];
            String note = a.getNote() == null ? "" : a.getNote().getText();
            model.addRow(new Object[] { a.getAppointmentId(), a.getPatient().getName(), a.getSlot().getStartTime(),
                                        a.getStatus(), a.getReason(), note });
        }
    }

    private void doSaveNotes() {
        int row = table.getSelectedRow();
        if (row < 0) {
            UiHelper.showError(this, "Please select an appointment in the table first.");
            return;
        }
        OperationResult r = appointmentService.recordNotes(shown[row].getAppointmentId(), notesArea.getText());
        if (r.isSuccess()) {
            UiHelper.showInfo(this, r.getMessage());
            notesArea.setText("");
            reload(doctors[doctorCombo.getSelectedIndex()].getDoctorId());
        } else {
            UiHelper.showError(this, r.getMessage());
        }
    }
}
