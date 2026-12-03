package service;

import model.Patient;
import model.User;

/** SRP: login, patient registration and account activation (Use Cases: Login, Register, Manage Users). */
public class AuthService {
    private HospitalRepository repo;

    public AuthService(HospitalRepository repo) {
        this.repo = repo;
    }

    public OperationResult login(String email, String password) {
        if (InputValidator.isBlank(email) || InputValidator.isBlank(password)) {
            return OperationResult.fail("Please enter your e-mail and password.");
        }
        User u = repo.findUserByEmail(email.trim());
        if (u == null || !u.login(email.trim(), password)) {
            if (u != null && !u.isActive()) {
                return OperationResult.fail("This account has been deactivated. Please contact the administrator.");
            }
            return OperationResult.fail("Wrong e-mail or password.");
        }
        OperationResult r = OperationResult.ok("Login successful. " + u.describe());
        r.setUser(u);
        return r;
    }

    public void logout(User u) {
        if (u != null) {
            u.logout();
        }
    }

    public OperationResult registerPatient(String name, String email, String phone, String password) {
        String error = InputValidator.checkRegistration(name, email, phone, password);
        if (error != null) {
            return OperationResult.fail(error);
        }
        if (repo.findUserByEmail(email.trim()) != null) {
            return OperationResult.fail("This e-mail address is already registered.");
        }
        Patient p = new Patient(repo.nextPatientId(), name.trim(), email.trim(), password, repo.nextPatientNo());
        p.setPhone(phone.trim());
        repo.addPatient(p);
        OperationResult r = OperationResult.ok("Registration successful. Your patient number is " + p.getPatientNo()
                + ". You can log in now.");
        r.setUser(p);
        return r;
    }

    public OperationResult setUserActive(String actingUserId, String targetUserId, boolean active) {
        User target = repo.findUserById(targetUserId);
        if (target == null) {
            return OperationResult.fail("User not found.");
        }
        if (target.getUserId().equalsIgnoreCase(actingUserId)) {
            return OperationResult.fail("You cannot change your own account.");
        }
        target.setActive(active);
        return OperationResult.ok("Account " + target.getUserId() + (active ? " activated." : " deactivated."));
    }

    public User[] getAllUsers() { return repo.getUsers(); }

    public Patient[] getPatients() { return repo.getPatients(); }
}
