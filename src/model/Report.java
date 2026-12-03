package model;

public class Report implements Exportable {
    private String reportId;
    private String fromDate;
    private String toDate;
    private String generatedOn;
    private Appointment[] appointments = new Appointment[0];
    private int count = 0;

    public Report(String reportId, String fromDate, String toDate, String generatedOn) {
        this.reportId = reportId;
        this.fromDate = fromDate;
        this.toDate = toDate;
        this.generatedOn = generatedOn;
    }

    // Constructor 2 (overloaded)
    public Report(String fromDate, String toDate) {
        this("RPT-" + fromDate, fromDate, toDate, "2026-11-22");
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

    public int countByStatus(String status) {
        int c = 0;
        for (int i = 0; i < count; i++) {
            if (appointments[i].getStatus().equals(status)) {
                c++;
            }
        }
        return c;
    }

    private String line(String status) {
        int c = countByStatus(status);
        int percent = count == 0 ? 0 : c * 100 / count;
        return status + ": " + c + " (" + percent + "%)\n";
    }

    @Override
    public String export() {
        return "===== APPOINTMENT REPORT " + reportId + " =====\n"
                + "Period: " + fromDate + " to " + toDate + " (generated " + generatedOn + ")\n"
                + "Total appointments: " + count + "\n"
                + line(Appointment.CONFIRMED) + line(Appointment.CANCELLED)
                + line(Appointment.COMPLETED) + line(Appointment.NO_SHOW)
                + "==============================================";
    }

    @Override
    public String getTitle() { return "Report " + reportId; }

    public String getReportId() { return reportId; }
    public void setReportId(String reportId) { this.reportId = reportId; }
    public String getFromDate() { return fromDate; }
    public void setFromDate(String fromDate) { this.fromDate = fromDate; }
    public String getToDate() { return toDate; }
    public void setToDate(String toDate) { this.toDate = toDate; }
    public String getGeneratedOn() { return generatedOn; }
    public void setGeneratedOn(String generatedOn) { this.generatedOn = generatedOn; }
    public int getCount() { return count; }
}
