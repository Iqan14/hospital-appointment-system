package ui;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import javax.swing.JButton;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;

import model.Exportable;
import model.User;
import service.AuthService;
import service.OperationResult;
import service.ReportService;

/** Screen 5: appointment reports and user accounts (Use Cases: Generate Reports, Manage Users). */
public class AdminPanel extends JPanel implements ActionListener {
    private static final long serialVersionUID = 1L;

    private AuthService authService;
    private ReportService reportService;
    private User currentUser;

    private JTextField fromField = UiHelper.textField(10);
    private JTextField toField = UiHelper.textField(10);
    private JTextArea reportArea = UiHelper.textArea(10, 40, true);
    private JButton reportButton;
    private JButton activateButton;
    private JButton deactivateButton;

    private DefaultTableModel model = UiHelper.tableModel(new String[] { "ID", "Name", "Role", "E-mail", "Active" });
    private JTable table = UiHelper.table(model);
    private User[] shown = new User[0];

    public AdminPanel(AuthService authService, ReportService reportService) {
        this.authService = authService;
        this.reportService = reportService;
        fromField.setText("2026-11-22");
        toField.setText("2026-11-28");
        buildScreen();
    }

    private void buildScreen() {
        setLayout(new BorderLayout());
        JPanel screen = UiHelper.screen();
        add(screen, BorderLayout.CENTER);
        screen.add(UiHelper.title("Administration"), BorderLayout.NORTH);

        // left: report
        reportButton = UiHelper.button("Generate report", this);
        JPanel period = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        period.setOpaque(false);
        period.add(UiHelper.label("From:"));
        period.add(fromField);
        period.add(UiHelper.label("To:"));
        period.add(toField);
        period.add(reportButton);
        reportArea.setEditable(false);
        JPanel left = new JPanel(new BorderLayout(0, 6));
        left.setOpaque(false);
        left.add(UiHelper.sectionHeader("Appointment report"), BorderLayout.NORTH);
        JPanel leftBody = new JPanel(new BorderLayout());
        leftBody.setOpaque(false);
        leftBody.add(period, BorderLayout.NORTH);
        leftBody.add(new JScrollPane(reportArea), BorderLayout.CENTER);
        left.add(leftBody, BorderLayout.CENTER);

        // right: users
        activateButton = UiHelper.button("Activate", this);
        deactivateButton = UiHelper.dangerButton("Deactivate", this);
        JPanel right = new JPanel(new BorderLayout(0, 6));
        right.setOpaque(false);
        right.add(UiHelper.sectionHeader("User accounts"), BorderLayout.NORTH);
        right.add(new JScrollPane(table), BorderLayout.CENTER);
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 4));
        buttons.setOpaque(false);
        buttons.add(deactivateButton);
        buttons.add(activateButton);
        right.add(buttons, BorderLayout.SOUTH);

        JPanel center = new JPanel(new GridLayout(1, 2, 16, 0));
        center.setOpaque(false);
        center.add(left);
        center.add(right);
        screen.add(center, BorderLayout.CENTER);
    }

    public void setCurrentUser(User user) {
        this.currentUser = user;
        reportArea.setText("");
        if (user == null) {
            UiHelper.clear(model);
            shown = new User[0];
        } else {
            refreshUsers();
        }
    }

    public void refreshUsers() {
        shown = authService.getAllUsers();
        UiHelper.clear(model);
        for (int i = 0; i < shown.length; i++) {
            model.addRow(new Object[] { shown[i].getUserId(), shown[i].getName(), shown[i].getRole(),
                                        shown[i].getEmail(), shown[i].isActive() ? "yes" : "no" });
        }
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        Object source = e.getSource();
        if (source == reportButton) {
            doReport();
        } else if (source == activateButton) {
            doSetActive(true);
        } else if (source == deactivateButton) {
            doSetActive(false);
        }
    }

    private void doReport() {
        String error = reportService.checkPeriod(fromField.getText(), toField.getText());
        if (error != null) {
            UiHelper.showError(this, error);
            return;
        }
        Exportable report = reportService.generateReport(fromField.getText().trim(), toField.getText().trim());
        reportArea.setText(report.getTitle() + "\n\n" + report.export());
        reportArea.setCaretPosition(0);
    }

    private void doSetActive(boolean active) {
        int row = table.getSelectedRow();
        if (row < 0) {
            UiHelper.showError(this, "Please select a user account in the table first.");
            return;
        }
        OperationResult r = authService.setUserActive(currentUser.getUserId(), shown[row].getUserId(), active);
        if (r.isSuccess()) {
            UiHelper.showInfo(this, r.getMessage());
        } else {
            UiHelper.showError(this, r.getMessage());
        }
        refreshUsers();
    }
}
