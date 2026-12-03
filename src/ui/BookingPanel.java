package ui;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;

import model.Doctor;
import model.Patient;
import model.TimeSlot;
import model.User;
import service.AppointmentService;
import service.AuthService;
import service.DoctorService;
import service.InputValidator;
import service.OperationResult;

/** Screen 2: search doctors, see free slots and book (Use Cases: Search Doctor, Book Appointment). */
public class BookingPanel extends JPanel implements ActionListener {
    private static final long serialVersionUID = 1L;
    private static final String ALL_DEPARTMENTS = "All departments";
    private static final String PAY_AT_HOSPITAL = "Pay at hospital";

    private DoctorService doctorService;
    private AppointmentService appointmentService;
    private AuthService authService;
    private User currentUser;

    private JTextField searchField = UiHelper.textField(14);
    private JComboBox<String> departmentCombo = new JComboBox<String>();
    private JTextField dateField = UiHelper.textField(10);
    private JTextField reasonField = UiHelper.textField(16);
    private JComboBox<String> payCombo = new JComboBox<String>();
    private JComboBox<String> channelCombo = new JComboBox<String>();
    private JComboBox<String> patientCombo = new JComboBox<String>();
    private JLabel totalLabel = UiHelper.label("Total: -");
    private JButton searchButton;
    private JButton slotsButton;
    private JButton bookButton;

    private DefaultTableModel doctorModel = UiHelper.tableModel(
            new String[] { "ID", "Doctor", "Specialization", "Fee (Rs.)" });
    private DefaultTableModel slotModel = UiHelper.tableModel(
            new String[] { "Slot ID", "Date", "Time" });
    private JTable doctorTable = UiHelper.table(doctorModel);
    private JTable slotTable = UiHelper.table(slotModel);

    private Doctor[] shownDoctors = new Doctor[0];
    private TimeSlot[] shownSlots = new TimeSlot[0];
    private Doctor slotsDoctor;
    private Patient[] patientList = new Patient[0];

    public BookingPanel(DoctorService doctorService, AppointmentService appointmentService, AuthService authService) {
        this.doctorService = doctorService;
        this.appointmentService = appointmentService;
        this.authService = authService;
        fillCombos();
        buildScreen();
        loadDoctors(doctorService.searchDoctors(""));
    }

    private void fillCombos() {
        departmentCombo.addItem(ALL_DEPARTMENTS);
        String[] deps = doctorService.getDepartmentNames();
        for (int i = 0; i < deps.length; i++) {
            departmentCombo.addItem(deps[i]);
        }
        payCombo.addItem(PAY_AT_HOSPITAL);
        String[] methods = appointmentService.getPaymentMethods();
        for (int i = 0; i < methods.length; i++) {
            payCombo.addItem(methods[i]);
        }
        String[] channels = appointmentService.getChannelNames();
        for (int i = 0; i < channels.length; i++) {
            channelCombo.addItem(channels[i]);
        }
        payCombo.addActionListener(this);
        dateField.setText("2026-11-23");
    }

    private void buildScreen() {
        setLayout(new BorderLayout());
        JPanel screen = UiHelper.screen();
        add(screen, BorderLayout.CENTER);
        screen.add(UiHelper.title("Find a doctor and book an appointment"), BorderLayout.NORTH);

        // step 1: search
        searchButton = UiHelper.button("Search", this);
        JPanel searchBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        searchBar.setOpaque(false);
        searchBar.add(UiHelper.label("Name or specialization:"));
        searchBar.add(searchField);
        searchBar.add(UiHelper.label("Department:"));
        searchBar.add(departmentCombo);
        searchBar.add(searchButton);
        JPanel doctorBlock = new JPanel(new BorderLayout());
        doctorBlock.setOpaque(false);
        doctorBlock.add(searchBar, BorderLayout.NORTH);
        doctorBlock.add(UiHelper.tableBlock("1. Select a doctor", doctorTable), BorderLayout.CENTER);

        // step 2: free slots
        slotsButton = UiHelper.button("Show free slots", this);
        JPanel dateBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        dateBar.setOpaque(false);
        dateBar.add(UiHelper.label("Date (yyyy-MM-dd):"));
        dateBar.add(dateField);
        dateBar.add(slotsButton);
        JPanel slotBlock = new JPanel(new BorderLayout());
        slotBlock.setOpaque(false);
        slotBlock.add(dateBar, BorderLayout.NORTH);
        slotBlock.add(UiHelper.tableBlock("2. Select a free time slot", slotTable), BorderLayout.CENTER);

        JPanel center = new JPanel(new GridLayout(2, 1, 0, 8));
        center.setOpaque(false);
        center.add(doctorBlock);
        center.add(slotBlock);
        screen.add(center, BorderLayout.CENTER);

        // step 3: details and booking
        JPanel form = new JPanel(new GridLayout(2, 4, 10, 8));
        form.setOpaque(false);
        form.add(UiHelper.label("Reason for visit"));
        form.add(reasonField);
        form.add(UiHelper.label("Payment"));
        form.add(payCombo);
        form.add(UiHelper.label("Confirm by"));
        form.add(channelCombo);
        form.add(UiHelper.label("Patient"));
        form.add(patientCombo);
        bookButton = UiHelper.button("Book appointment", this);
        JPanel buttonRow = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 4));
        buttonRow.setOpaque(false);
        buttonRow.add(totalLabel);
        buttonRow.add(bookButton);
        JPanel south = new JPanel(new BorderLayout(0, 6));
        south.setOpaque(false);
        south.add(UiHelper.sectionHeader("3. Appointment details"), BorderLayout.NORTH);
        south.add(form, BorderLayout.CENTER);
        south.add(buttonRow, BorderLayout.SOUTH);
        screen.add(south, BorderLayout.SOUTH);
    }

    /** Called by the main window after login and logout. */
    public void setCurrentUser(User user) {
        this.currentUser = user;
        patientCombo.removeAllItems();
        patientList = new Patient[0];
        slotsDoctor = null;
        UiHelper.clear(slotModel);
        shownSlots = new TimeSlot[0];
        if (user == null) {
            patientCombo.setEnabled(false);
            return;
        }
        if (user.canActForPatients()) {                    // receptionist books for a patient
            patientList = authService.getPatients();
            for (int i = 0; i < patientList.length; i++) {
                patientCombo.addItem(patientList[i].getUserId() + " - " + patientList[i].getName());
            }
            patientCombo.setEnabled(true);
        } else {
            patientCombo.addItem(user.getUserId() + " - " + user.getName());
            patientCombo.setEnabled(false);
        }
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        Object source = e.getSource();
        if (source == searchButton) {
            doSearch();
        } else if (source == slotsButton) {
            doShowSlots();
        } else if (source == bookButton) {
            doBook();
        } else if (source == payCombo) {
            updateTotal();
        }
    }

    private void doSearch() {
        String keyword = searchField.getText();
        String dept = (String) departmentCombo.getSelectedItem();
        Doctor[] found;
        if (ALL_DEPARTMENTS.equals(dept)) {
            found = doctorService.searchDoctors(keyword);
        } else {
            found = doctorService.searchDoctors(keyword, dept);
        }
        loadDoctors(found);
        if (found.length == 0) {
            UiHelper.showInfo(this, "No doctor matches your search.");
        }
    }

    private void loadDoctors(Doctor[] doctors) {
        shownDoctors = doctors;
        UiHelper.clear(doctorModel);
        for (int i = 0; i < doctors.length; i++) {
            doctorModel.addRow(new Object[] { doctors[i].getDoctorId(), doctors[i].getTitleName(),
                                              doctors[i].getSpecialization(), (int) doctors[i].getConsultationFee() });
        }
    }

    private void doShowSlots() {
        int row = doctorTable.getSelectedRow();
        if (row < 0) {
            UiHelper.showError(this, "Please select a doctor in the first table.");
            return;
        }
        String error = InputValidator.checkDate("The date", dateField.getText());
        if (error != null) {
            UiHelper.showError(this, error);
            return;
        }
        slotsDoctor = shownDoctors[row];
        reloadSlots();
        updateTotal();
        if (shownSlots.length == 0) {
            UiHelper.showInfo(this, "No free slots on " + dateField.getText().trim() + ". Try another date or doctor.");
        }
    }

    private void reloadSlots() {
        shownSlots = doctorService.checkAvailability(slotsDoctor.getDoctorId(), dateField.getText().trim());
        UiHelper.clear(slotModel);
        for (int i = 0; i < shownSlots.length; i++) {
            slotModel.addRow(new Object[] { shownSlots[i].getSlotId(), shownSlots[i].getDate(),
                                            shownSlots[i].getStartTime() + " - " + shownSlots[i].getEndTime() });
        }
    }

    private boolean payOnline() {
        return payCombo.getSelectedIndex() > 0;
    }

    private void updateTotal() {
        if (slotsDoctor == null) {
            totalLabel.setText("Total: -");
            return;
        }
        double total = appointmentService.quoteFee(slotsDoctor.getDoctorId(), payOnline());
        totalLabel.setText("Total: Rs. " + total + (payOnline() ? " (incl. online charge)" : ""));
    }

    private void doBook() {
        if (currentUser == null) {
            UiHelper.showError(this, "Please log in first.");
            return;
        }
        if (slotsDoctor == null) {
            UiHelper.showError(this, "Select a doctor and press 'Show free slots' first.");
            return;
        }
        int slotRow = slotTable.getSelectedRow();
        if (slotRow < 0) {
            UiHelper.showError(this, "Please select a time slot in the second table.");
            return;
        }
        if (InputValidator.isBlank(reasonField.getText())) {
            UiHelper.showError(this, "Please enter the reason for the visit.");
            return;
        }
        String patientId = currentUser.getUserId();
        if (currentUser.canActForPatients()) {
            int p = patientCombo.getSelectedIndex();
            if (p < 0) {
                UiHelper.showError(this, "Please choose the patient.");
                return;
            }
            patientId = patientList[p].getUserId();
        }
        TimeSlot slot = shownSlots[slotRow];
        boolean online = payOnline();
        String method = online ? (String) payCombo.getSelectedItem() : "";
        double total = appointmentService.quoteFee(slotsDoctor.getDoctorId(), online);
        String summary = "Doctor:  " + slotsDoctor.getTitleName() + "\nWhen:    " + slot.getStartDateTime()
                + "\nReason:  " + reasonField.getText().trim() + "\nPayment: " + (online ? method : PAY_AT_HOSPITAL)
                + "\nTotal:   Rs. " + total + "\n\nConfirm this appointment?";
        if (!UiHelper.confirm(this, summary, "Confirm appointment")) {
            return;
        }
        OperationResult r = appointmentService.bookAppointment(patientId, slotsDoctor.getDoctorId(), slot.getSlotId(),
                reasonField.getText(), online, method, (String) channelCombo.getSelectedItem(),
                currentUser.getRole());
        if (!r.isSuccess()) {
            UiHelper.showError(this, r.getMessage());
            reloadSlots();
            return;
        }
        UiHelper.showText(this, "Appointment confirmed", r.getMessage() + "\n\n" + r.getDetails());
        reasonField.setText("");
        reloadSlots();
    }
}
