package service;

import model.Appointment;
import model.Report;

/** SRP: appointment reports for the administrator (Use Case: Generate Reports). */
public class ReportService {
    private HospitalRepository repo;

    public ReportService(HospitalRepository repo) {
        this.repo = repo;
    }

    public Report generateReport(String fromDate, String toDate) {
        Appointment[] all = repo.getAppointments();
        Report r = new Report(fromDate, toDate);
        r.generate(all, all.length);
        return r;
    }

    /** Returns an error text, or null when the period is valid. */
    public String checkPeriod(String fromDate, String toDate) {
        String e = InputValidator.checkDate("The 'from' date", fromDate);
        if (e == null) {
            e = InputValidator.checkDate("The 'to' date", toDate);
        }
        if (e == null && fromDate.trim().compareTo(toDate.trim()) > 0) {
            e = "The 'from' date must not be after the 'to' date.";
        }
        return e;
    }
}
