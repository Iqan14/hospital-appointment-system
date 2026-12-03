import model.*;
import service.*;

/** Headless check of the service layer (no GUI). Run: java -cp out ServiceSmokeTest */
public class ServiceSmokeTest {
    static int failed = 0;
    static void check(String name, boolean ok) {
        System.out.println((ok ? "PASS  " : "FAIL  ") + name);
        if (!ok) failed++;
    }
    public static void main(String[] a) {
        HospitalRepository repo = new HospitalRepository();
        SampleData.load(repo);
        PaymentProcessor gw = new PaymentGateway();
        NotificationService ns = new NotificationService(new Notification[] { new EmailNotification(), new SMSNotification(), new PushNotification() });
        AppointmentService as = new AppointmentService(repo, new FeeCalculator(), gw, ns);
        AuthService auth = new AuthService(repo);
        DoctorService ds = new DoctorService(repo);

        check("login ok", auth.login("ali@mail.com", "ali123").isSuccess());
        check("login wrong pwd", !auth.login("ali@mail.com", "x").isSuccess());
        check("search cardio", ds.searchDoctors("cardio").length == 1);
        check("search dept overload", ds.searchDoctors("", "Dermatology").length == 1);
        check("4 free slots 11-23 for D1 (1 booked)", ds.checkAvailability("D1", "2026-11-23").length == 3);
        OperationResult r = as.bookAppointment("P1", "D1", "D1-S5", "Checkup", true, "CARD", "EMAIL");
        System.out.println(r.getMessage() + "\n" + r.getDetails());
        check("book online ok", r.isSuccess());
        check("receipt total 2040", r.getDetails().contains("Rs. 2040.0"));
        check("double booking refused", !as.bookAppointment("P2", "D1", "D1-S5", "x", false, "", "SMS").isSuccess());
        check("payment CASH fails", !as.bookAppointment("P1", "D1", "D1-S7", "x", true, "CASH", "EMAIL").isSuccess());
        check("slot still free after failed payment", repo.findDoctorById("D1").getSchedule().findSlot("D1-S7").isFree());
        check("empty reason refused", !as.bookAppointment("P1", "D1", "D1-S7", "  ", false, "", "EMAIL").isSuccess());
        r = as.rescheduleAppointment("A2", "D2-S3", "SMS");
        System.out.println(r.getMessage());
        check("24h rule blocks A2", !r.isSuccess());
        r = as.rescheduleAppointment("A1", "D1-S7", "PUSH");
        System.out.println(r.getMessage() + "\n" + r.getDetails());
        check("reschedule A1 ok", r.isSuccess());
        check("old slot released", repo.findDoctorById("D1").getSchedule().findSlot("D1-S6").isFree());
        r = as.cancelAppointment("A5", "SMS");
        System.out.println(r.getDetails());
        check("cancel A5", r.isSuccess());
        check("cancel again refused", !as.cancelAppointment("A5", "SMS").isSuccess());
        check("unknown channel", !ns.send(repo.findAppointmentById("A1"), "BOOKED", "FAX").isSuccess());
        check("notes", as.recordNotes("A1", "Fine").isSuccess() && repo.findAppointmentById("A1").getStatus().equals("COMPLETED"));
        check("notes empty refused", !as.recordNotes("A2", "").isSuccess());
        check("daily list", as.getDailyAppointments("D2", "2026-11-22").length == 1);
        Report rep = new ReportService(repo).generateReport("2026-11-22", "2026-11-28");
        System.out.println(rep.export());
        check("register ok", auth.registerPatient("New Pat", "new@mail.com", "03001112222", "secret1").isSuccess());
        check("register duplicate", !auth.registerPatient("New Pat", "new@mail.com", "03001112222", "secret1").isSuccess());
        check("register bad email", !auth.registerPatient("N", "bad", "03001112222", "secret1").isSuccess());
        check("deactivate", auth.setUserActive("U-A1", "P2", false).isSuccess() && !auth.login("zainab@mail.com", "zain123").isSuccess());
        check("self deactivate refused", !auth.setUserActive("U-A1", "U-A1", false).isSuccess());
        check("date validator", InputValidator.isValidDate("2026-11-23") && !InputValidator.isValidDate("23-11-2026") && !InputValidator.isValidDate("2026-13-01"));
        System.out.println(failed == 0 ? "ALL PASSED" : failed + " FAILED");
    }
}
