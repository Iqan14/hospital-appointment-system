package model;

/** One bookable period of a doctor. book() checks and marks in one step (no double booking). */
public class TimeSlot {
    public static final String FREE = "FREE";
    public static final String BOOKED = "BOOKED";

    private String slotId;
    private String date;
    private String startTime;
    private String endTime;
    private String status;
    private int hoursFromNow;     // distance from the simulated clock, used by the 24-hour rule

    public TimeSlot(String slotId, String date, String startTime, String endTime, int hoursFromNow) {
        this.slotId = slotId;
        this.date = date;
        this.startTime = startTime;
        this.endTime = endTime;
        this.hoursFromNow = hoursFromNow;
        this.status = FREE;
    }

    // Constructor 2 (overloaded)
    public TimeSlot(String slotId, String date, String startTime, String endTime) {
        this(slotId, date, startTime, endTime, 0);
    }

    public boolean isFree() { return status.equals(FREE); }

    public boolean book() {
        if (isFree()) {
            status = BOOKED;
            return true;
        }
        return false;
    }

    public void release() { status = FREE; }

    public String getStartDateTime() { return date + " " + startTime; }

    public String getSlotId() { return slotId; }
    public void setSlotId(String slotId) { this.slotId = slotId; }
    public String getDate() { return date; }
    public void setDate(String date) { this.date = date; }
    public String getStartTime() { return startTime; }
    public void setStartTime(String startTime) { this.startTime = startTime; }
    public String getEndTime() { return endTime; }
    public void setEndTime(String endTime) { this.endTime = endTime; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public int getHoursFromNow() { return hoursFromNow; }
    public void setHoursFromNow(int hoursFromNow) { this.hoursFromNow = hoursFromNow; }
}
