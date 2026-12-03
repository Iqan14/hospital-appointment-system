package ui;

import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import javax.swing.JButton;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;

import model.User;
import service.AuthService;
import service.OperationResult;

/** Screen 1: login and patient registration (Use Cases: Login, Register Patient). */
public class LoginPanel extends JPanel implements ActionListener {
    private static final long serialVersionUID = 1L;

    private AuthService auth;                 // DIP: given from outside
    private LoginListener listener;
    private User currentUser;

    private JTextField emailField = UiHelper.textField(18);
    private JTextField passwordField = UiHelper.textField(18);
    private JTextField regNameField = UiHelper.textField(18);
    private JTextField regEmailField = UiHelper.textField(18);
    private JTextField regPhoneField = UiHelper.textField(18);
    private JTextField regPasswordField = UiHelper.textField(18);
    private JButton loginButton;
    private JButton logoutButton;
    private JButton registerButton;
    private JTextArea infoArea = UiHelper.textArea(9, 60, true);

    public LoginPanel(AuthService auth, LoginListener listener) {
        this.auth = auth;
        this.listener = listener;
        buildScreen();
        showDemoHelp();
    }

    private void buildScreen() {
        setLayout(new BorderLayout());
        JPanel screen = UiHelper.screen();
        add(screen, BorderLayout.CENTER);

        JPanel north = new JPanel(new GridLayout(2, 1));
        north.setOpaque(false);
        north.add(UiHelper.title("Hospital Appointment System"));
        north.add(UiHelper.label("Sign in to book and manage appointments, or register as a new patient."));
        screen.add(north, BorderLayout.NORTH);

        loginButton = UiHelper.button("Login", this);
        logoutButton = UiHelper.dangerButton("Logout", this);
        logoutButton.setEnabled(false);
        JPanel signIn = UiHelper.card("Sign in",
                UiHelper.formGrid(new String[] { "E-mail", "Password" },
                                  new javax.swing.JComponent[] { emailField, passwordField }),
                new JButton[] { logoutButton, loginButton });

        registerButton = UiHelper.button("Register", this);
        JPanel register = UiHelper.card("New patient registration",
                UiHelper.formGrid(new String[] { "Full name", "E-mail", "Phone (digits)", "Password (min. 6)" },
                                  new javax.swing.JComponent[] { regNameField, regEmailField,
                                                                 regPhoneField, regPasswordField }),
                new JButton[] { registerButton });

        JPanel center = new JPanel(new GridLayout(1, 2, 16, 0));
        center.setOpaque(false);
        center.add(signIn);
        center.add(register);
        screen.add(center, BorderLayout.CENTER);

        infoArea.setEditable(false);
        screen.add(new JScrollPane(infoArea), BorderLayout.SOUTH);
    }

    private void showDemoHelp() {
        infoArea.setText("Not logged in. Demo accounts (e-mail / password):\n"
                + "  Patient       ali@mail.com / ali123      zainab@mail.com / zain123\n"
                + "  Doctor        hina@hospital.pk / doc123  (also omar@..., sara@...)\n"
                + "  Receptionist  bilal@hospital.pk / rec123\n"
                + "  Administrator nida@hospital.pk / admin123");
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        Object source = e.getSource();
        if (source == loginButton) {
            doLogin();
        } else if (source == logoutButton) {
            logout();
        } else if (source == registerButton) {
            doRegister();
        }
    }

    private void doLogin() {
        OperationResult r = auth.login(emailField.getText(), passwordField.getText());
        if (!r.isSuccess()) {
            UiHelper.showError(this, r.getMessage());
            return;
        }
        currentUser = r.getUser();
        passwordField.setText("");
        loginButton.setEnabled(false);
        logoutButton.setEnabled(true);
        String menu = "";
        String[] options = currentUser.getMenuOptions();      // overridden in every role
        for (int i = 0; i < options.length; i++) {
            menu = menu + "   - " + options[i] + "\n";
        }
        infoArea.setText(r.getMessage() + "\nYour role menu (" + currentUser.getRole() + "):\n" + menu);
        listener.userLoggedIn(currentUser);
    }

    /** Also called from the File menu of the main window. */
    public void logout() {
        if (currentUser == null) {
            return;
        }
        auth.logout(currentUser);
        currentUser = null;
        loginButton.setEnabled(true);
        logoutButton.setEnabled(false);
        emailField.setText("");
        showDemoHelp();
        listener.userLoggedOut();
    }

    private void doRegister() {
        OperationResult r = auth.registerPatient(regNameField.getText(), regEmailField.getText(),
                                                 regPhoneField.getText(), regPasswordField.getText());
        if (!r.isSuccess()) {
            UiHelper.showError(this, r.getMessage());
            return;
        }
        UiHelper.showInfo(this, r.getMessage());
        emailField.setText(regEmailField.getText().trim());
        regNameField.setText("");
        regEmailField.setText("");
        regPhoneField.setText("");
        regPasswordField.setText("");
    }
}
