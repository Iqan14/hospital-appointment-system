package main;

import java.util.Scanner;
import model.*;

/** Console demo of the Hospital Appointment System (text menu). */
public class Main {
    private static Scanner in = new Scanner(System.in);
    private static AppointmentController controller = new AppointmentController();
    private static User[] users = new User[30];          // parent-type array holds all child objects
    private static int userCount = 0;
    private static User currentUser = null;
    private static int nextPatientNo = 1003;

    public static void main(String[] args) {
        seedData();
        System.out.println("=== HOSPITAL APPOINTMENT SYSTEM (console) ===");
        int choice = -1;
        while (choice != 0) {
            printMenu();
            choice = readInt("Enter your choice: ");
            switch (choice) {
                case 1: registerPatient(); break;
                case 2: login(); break;
                case 3: searchDoctors(); break;
                case 4: viewSlots(); break;
                case 5: bookAppointment(); break;
                case 6: cancelAppointment(); break;
                case 7: rescheduleAppointment(); break;
                case 8: viewAppointments(); break;
                case 9: recordNotes(); break;
                case 10: generateReport(); break;
                case 11: polymorphismDemo(); break;
                case 0: System.out.println("Goodbye."); break;
                default: System.out.println("Invalid choice, please try again.");
            }
        }
    }

    // ---------------------------------------------------------------- menu and input helpers
    private static void printMenu() {
        System.out.println();
        if (currentUser == null) {
            System.out.println("Not logged in");
        } else {
            System.out.println("Logged in: " + currentUser.getName() + " (" + currentUser.getRole() + ")");
        }
        System.out.println("---------------- MAIN MENU ----------------");
        System.out.println(" 1. Register as a new patient");
        System.out.println(" 2. Login");
        System.out.println(" 3. Search doctors");
        System.out.println(" 4. View a doctor's free time slots");
        System.out.println(" 5. Book appointment");
        System.out.println(" 6. Cancel appointment");
        System.out.println(" 7. Reschedule appointment");
        System.out.println(" 8. View appointments");
        System.out.println(" 9. Record consultation notes (doctor)");
        System.out.println("10. Generate appointment report (administrator)");
        System.out.println("11. Polymorphism demo");
        System.out.println(" 0. Exit");
    }

    private static String readLine(String prompt) {
        System.out.print(prompt);
        return in.nextLine().trim();
    }

    // returns -1 when the text is not a whole number of one or two digits
    private static int readInt(String prompt) {
        String line = readLine(prompt);
        boolean ok = line.length() > 0 && line.length() <= 2 && Character.isDigit(line.charAt(0));
        if (ok && line.length() == 2 && !Character.isDigit(line.charAt(1))) {
            ok = false;
        }
        if (ok) {
            return Integer.parseInt(line);
        }
        return -1;
    }

    private static boolean hasRole(String role) {
        return currentUser != null && currentUser.getRole().equals(role);
    }

    // ---------------------------------------------------------------- use cases
    // Use case: Register Patient
    private static void registerPatient() {
        String name = readLine("Full name: ");
        String email = readLine("E-mail: ");
        String phone = readLine("Phone (03xxxxxxxxx): ");
        String pwd = readLine("Password: ");
        if (name.length() == 0 || email.indexOf('@') < 0 || pwd.length() < 4) {
            System.out.println("Registration failed: name is required, e-mail needs '@', password needs 4+ characters.");
            return;
        }
        Patient p = new Patient("P" + (userCount + 1), name, email, phone, pwd,
                                "PT-" + nextPatientNo, "unknown", 'U', "not given");
        nextPatientNo++;
        users[userCount] = p;
        userCount++;
        controller.addPatient(p);
        System.out.println("Registered: " + p.describe());
    }

    // Use case: Login (runtime polymorphism: getRole(), getMenuOptions() and describe() of the real child run)
    private static void login() {
        String email = readLine("E-mail: ");
        String pwd = readLine("Password: ");
        for (int i = 0; i < userCount; i++) {
            if (users[i].login(email, pwd)) {
                currentUser = users[i];
                System.out.println("Login successful. " + currentUser.describe());
                String[] options = currentUser.getMenuOptions();
                System.out.println("Your role menu (" + currentUser.getRole() + "):");
                for (int k = 0; k < options.length; k++) {
                    System.out.println("   - " + options[k]);
                }
                return;
            }
        }
        System.out.println("Login failed: wrong e-mail or password.");
    }

    // Use case: Search Doctor
    private static void searchDoctors() {
        String key = readLine("Search by doctor name or specialization: ");
        Doctor[] found = controller.searchDoctors(key);
        if (found.length == 0) {
            System.out.println("No doctor found for '" + key + "'.");
        } else {
            System.out.println(found.length + " doctor(s) found:");
            for (int i = 0; i < found.length; i++) {
                System.out.println("  " + found[i].getDoctorId() + " - " + found[i].describe());
            }
        }
    }

    private static void viewSlots() {
        String docId = readLine("Doctor id (e.g. D1): ");
        String date = readLine("Date (yyyy-MM-dd): ");
        TimeSlot[] free = controller.checkAvailability(docId, date);
        printSlots(free);
    }

    // an array of TimeSlot is passed to this method
    private static void printSlots(TimeSlot[] slots) {
        if (slots.length == 0) {
            System.out.println("No free slots on this date.");
            return;
        }
        System.out.println(slots.length + " free slot(s):");
        for (int i = 0; i < slots.length; i++) {
            System.out.println("  " + slots[i].getSlotId() + "  " + slots[i].getDate() + " "
                               + slots[i].getStartTime() + "-" + slots[i].getEndTime());
        }
    }

    // Use case: Book Appointment (patient, or receptionist for a patient)
    private static void bookAppointment() {
        boolean isPatient = hasRole("PATIENT");
        boolean isReceptionist = hasRole("RECEPTIONIST");
        if (!isPatient && !isReceptionist) {
            System.out.println("Please login as a patient or receptionist first (option 2).");
            return;
        }
        String patientId = currentUser.getUserId();
        if (isReceptionist) {
            patientId = readLine("Patient id (e.g. P1): ");
        }
        String docId = readLine("Doctor id (e.g. D1): ");
        String date = readLine("Date (yyyy-MM-dd): ");
        TimeSlot[] free = controller.checkAvailability(docId, date);
        if (free.length == 0) {                                      // alternative flow 4a
            System.out.println("No free slots for this doctor on " + date + ". Choose another date or doctor.");
            return;
        }
        printSlots(free);
        String slotId = readLine("Slot id: ");
        String reason = readLine("Reason for visit: ");
        String pay = readLine("Pay online now? (y/n): ");
        boolean payOnline = pay.equalsIgnoreCase("y");
        String method = "NONE";
        if (payOnline) {
            method = readLine("Payment method (CARD / WALLET): ").toUpperCase();
            Doctor d = controller.findDoctor(docId);
            if (d != null) {
                double total = controller.calculateTotal(d.getConsultationFee());
                System.out.println("Fee Rs. " + d.getConsultationFee() + " + online charge = Rs. " + total);
            }
        }
        int ch = readInt("Confirmation channel (1 = Email, 2 = SMS): ");
        if (ch == 2) {
            controller.setDefaultChannel("SMS");
        } else if (ch == 1) {
            controller.setDefaultChannel("EMAIL");
        }
        String ok = readLine("Confirm booking? (y/n): ");
        if (!ok.equalsIgnoreCase("y")) {
            System.out.println("Booking cancelled by user. No appointment was created.");
            return;
        }
        Appointment a;
        if (isReceptionist) {
            a = ((Receptionist) currentUser).bookForPatient(controller, patientId, docId, slotId, reason, payOnline, method);
        } else {
            a = ((Patient) currentUser).bookAppointment(controller, docId, slotId, reason, payOnline, method);
        }
        System.out.println(controller.getLastMessage());
        if (a != null) {
            System.out.println("Saved: " + a.summary());
            if (controller.getLastReceipt() != null) {
                System.out.println(controller.getLastReceipt().export());
            }
        }
    }

    // a patient may change only his or her own appointments; a receptionist may change any
    private static boolean ownsAppointment(String appId) {
        Appointment app = controller.findAppointment(appId);
        if (app == null) {
            return true;                 // the controller reports "not found"
        }
        boolean isReceptionist = hasRole("RECEPTIONIST");
        boolean isOwner = app.getPatient().getUserId().equals(currentUser.getUserId());
        return isReceptionist || isOwner;
    }

    // Use case: Cancel Appointment
    private static void cancelAppointment() {
        if (!hasRole("PATIENT") && !hasRole("RECEPTIONIST")) {
            System.out.println("Please login as a patient or receptionist first (option 2).");
            return;
        }
        String appId = readLine("Appointment id to cancel (e.g. A1): ");
        if (!ownsAppointment(appId)) {
            System.out.println("You can only cancel your own appointments.");
            return;
        }
        controller.cancelAppointment(appId);
        System.out.println(controller.getLastMessage());
    }

    // Use case: Reschedule Appointment (24-hour rule)
    private static void rescheduleAppointment() {
        if (!hasRole("PATIENT") && !hasRole("RECEPTIONIST")) {
            System.out.println("Please login as a patient or receptionist first (option 2).");
            return;
        }
        String appId = readLine("Appointment id to reschedule (e.g. A1): ");
        Appointment app = controller.findAppointment(appId);
        if (app == null) {
            System.out.println("Appointment " + appId + " not found.");
            return;
        }
        if (!ownsAppointment(appId)) {
            System.out.println("You can only reschedule your own appointments.");
            return;
        }
        System.out.println("Current appointment: " + app.summary());
        if (!app.isAtLeastHoursAway(controller.getMinRescheduleHours())) {      // alternative flow 2a
            System.out.println("Rescheduling not allowed: the appointment is less than "
                               + controller.getMinRescheduleHours() + " hours away ("
                               + app.getSlot().getHoursFromNow() + " h).");
            return;
        }
        String date = readLine("New date (yyyy-MM-dd): ");
        TimeSlot[] free = controller.checkAvailability(app.getDoctor().getDoctorId(), date);
        printSlots(free);
        if (free.length == 0) {
            return;
        }
        String newSlot = readLine("New slot id: ");
        boolean done = controller.rescheduleAppointment(appId, newSlot);
        System.out.println(controller.getLastMessage());
        if (done) {
            System.out.println("Updated: " + app.summary());
        }
    }

    // Use case: View Appointments
    private static void viewAppointments() {
        if (hasRole("PATIENT")) {
            printAppointments(controller.getAppointmentsOfPatient(currentUser.getUserId()));
        } else if (hasRole("DOCTOR")) {
            String date = readLine("Date (yyyy-MM-dd): ");
            printAppointments(((Doctor) currentUser).viewDailyAppointments(controller, date));
        } else if (hasRole("RECEPTIONIST")) {
            String docId = readLine("Doctor id (e.g. D1): ");
            String date = readLine("Date (yyyy-MM-dd): ");
            printAppointments(((Receptionist) currentUser).viewDailyAppointments(controller, docId, date));
        } else {
            System.out.println("Please login as a patient, doctor or receptionist first (option 2).");
        }
    }

    private static void printAppointments(Appointment[] list) {
        if (list.length == 0) {
            System.out.println("No appointments found.");
            return;
        }
        for (int i = 0; i < list.length; i++) {
            System.out.println("  " + list[i].summary());
        }
    }

    // Use case: Record Consultation Notes
    private static void recordNotes() {
        if (!hasRole("DOCTOR")) {
            System.out.println("Please login as a doctor first (option 2).");
            return;
        }
        String appId = readLine("Appointment id: ");
        String text = readLine("Consultation notes: ");
        Doctor doc = (Doctor) currentUser;
        ConsultationNote note = doc.recordNotes(controller.findAppointment(appId), text);
        if (note != null) {
            System.out.println("Notes saved (" + note.getNoteId() + "). Appointment marked COMPLETED.");
        } else {
            System.out.println("Could not save notes (appointment not found, not yours, or not confirmed).");
        }
    }

    // Use case: Generate Reports
    private static void generateReport() {
        if (!hasRole("ADMINISTRATOR")) {
            System.out.println("Please login as an administrator first (option 2).");
            return;
        }
        String from = readLine("From date (yyyy-MM-dd): ");
        String to = readLine("To date (yyyy-MM-dd): ");
        Administrator admin = (Administrator) currentUser;
        Report r = admin.generateReport(from, to, controller.getAppointments(), controller.getAppointmentCount());
        System.out.println(r.export());
    }

    // ---------------------------------------------------------------- polymorphism demo
    private static void polymorphismDemo() {
        System.out.println("--- 1. User[] holds Patient, Doctor, Receptionist, Administrator objects ---");
        for (int i = 0; i < userCount; i++) {
            User u = users[i];                                  // parent reference
            System.out.println(u.getRole() + " -> first menu option: " + u.getMenuOptions()[0]);
        }
        if (controller.getAppointmentCount() == 0) {
            System.out.println("Book an appointment first to see the Notification demo.");
            return;
        }
        System.out.println("--- 2. Notification[] holds Email and SMS objects ---");
        Appointment app = controller.getAppointments()[0];
        Notification[] channels = new Notification[2];
        channels[0] = new EmailNotification("D-1", app.getPatient().getEmail());
        channels[1] = new SMSNotification("D-2", app.getPatient().getPhone());
        for (int i = 0; i < channels.length; i++) {
            channels[i].formatMessage(app, "BOOKED");           // different text per class
            channels[i].send();                                 // different sending per class
        }
        if (controller.getLastReceipt() != null) {
            System.out.println("--- 3. Exportable interface: Receipt and Report ---");
            Exportable[] docs = new Exportable[2];
            docs[0] = controller.getLastReceipt();
            docs[1] = new Report("DEMO");
            for (int i = 0; i < docs.length; i++) {
                System.out.println(docs[i].getTitle());
            }
        }
    }

    // ---------------------------------------------------------------- sample data
    private static void addUser(User u) {
        users[userCount] = u;
        userCount++;
    }

    private static void seedData() {
        Department cardio = new Department("DEP1", "Cardiology", "Block A", "021-111-001");
        Department derma = new Department("DEP2", "Dermatology", "Block B", "021-111-002");
        Department paeds = new Department("DEP3", "Pediatrics");           // second constructor

        Doctor d1 = new Doctor("U-D1", "Dr. Hina Malik", "hina@hospital.pk", "03001110001", "doc123",
                               "D1", "Cardiology", "MBBS, FCPS", 2000.0);
        Doctor d2 = new Doctor("U-D2", "Dr. Omar Siddiqui", "omar@hospital.pk", "doc123",
                               "D2", "Dermatology", 1500.0);               // second constructor
        Doctor d3 = new Doctor("U-D3", "Dr. Zain Raza", "zain@hospital.pk", "doc123",
                               "D3", "Pediatrics", 1200.0);
        String[] dates = { "2026-11-22", "2026-11-23", "2026-11-24" };
        Doctor[] doctors = { d1, d2, d3 };
        for (int i = 0; i < doctors.length; i++) {
            for (int day = 0; day < dates.length; day++) {
                doctors[i].getSchedule().generateSlots(dates[day], day);
            }
            controller.addDoctor(doctors[i]);
            addUser(doctors[i]);
        }
        cardio.addDoctor(d1);
        derma.addDoctor(d2);
        paeds.addDoctor(d3);
        controller.addDepartment(cardio);
        controller.addDepartment(derma);
        controller.addDepartment(paeds);

        Patient p1 = new Patient("P1", "Ali Khan", "ali@mail.com", "03211234567", "ali123",
                                 "PT-1001", "2001-05-14", 'M', "Karachi");
        Patient p2 = new Patient("P2", "Sara Ahmed", "sara@mail.com", "sara123", "PT-1002");
        controller.addPatient(p1);
        controller.addPatient(p2);
        addUser(p1);
        addUser(p2);

        addUser(new Receptionist("R1", "Bilal Shah", "bilal@hospital.pk", "03005550001", "rec123",
                                 "EMP-31", "Desk 2", "Morning"));
        addUser(new Administrator("AD1", "Nida Farooq", "nida@hospital.pk", "03005550002", "admin123",
                                  "ADM-01", "System Administrator", 2));
    }
}
