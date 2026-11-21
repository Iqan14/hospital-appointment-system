package model;

/** Appointment report for a period; implements the Exportable interface (Assignment 3: Report). */
public class Report implements Exportable {
    private String reportId;
    private String fromDate;
    private String toDate;
    private String generatedOn;
    private Appointment[] appointments;     // aggregation: the report only collects appointments
    private int count;

    public Report(String reportId, String fromDate, String toDate) {
        this.reportId = reportId;
        this.fromDate = fromDate;
        this.toDate = toDate;
        this.generatedOn = "2026-11-22";
        this.appointments = new Appointment[0];
        this.count = 0;
    }

    // overloaded: report for all dates
    public Report(String reportId) {
        this(reportId, "0000-00-00", "9999-99-99");
    }

    // an array is passed to this method; only appointments inside the period are kept
    public void generate(Appointment[] list, int n) {
        appointments = new Appointment[n];
        count = 0;
        for (int i = 0; i < n; i++) {
            String d = list[i].getSlot().getDate();
            if (d.compareTo(fromDate) >= 0 && d.compareTo(toDate) <= 0) {
                appointments[count] = list[i];
                count++;
            }
        }
    }

    public int countByStatus(String s) {
        int total = 0;
        for (int i = 0; i < count; i++) {
            if (appointments[i].getStatus().equals(s)) {
                total++;
            }
        }
        return total;
    }

    public String export() {
        String text = "===== APPOINTMENT REPORT " + reportId + " =====\n"
                    + "Period: " + fromDate + " to " + toDate + " (generated " + generatedOn + ")\n"
                    + "Total appointments: " + count + "\n";
        String[] states = { Appointment.CONFIRMED, Appointment.CANCELLED,
                            Appointment.COMPLETED, Appointment.NO_SHOW };
        for (int i = 0; i < states.length; i++) {
            int c = countByStatus(states[i]);
            double percent = 0;
            if (count > 0) {
                percent = (double) c * 100 / count;
            }
            text = text + states[i] + ": " + c + " (" + (int) percent + "%)\n";
        }
        return text + "==============================================";
    }

    public String getTitle() {
        return "Report " + reportId;
    }

    public String getReportId() { return reportId; }
    public String getFromDate() { return fromDate; }
    public void setFromDate(String fromDate) { this.fromDate = fromDate; }
    public String getToDate() { return toDate; }
    public void setToDate(String toDate) { this.toDate = toDate; }
    public String getGeneratedOn() { return generatedOn; }
    public int getCount() { return count; }
}
