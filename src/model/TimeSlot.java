package model;

/** One bookable period of a doctor (Assignment 3: TimeSlot). */
public class TimeSlot {
    public static final String FREE = "FREE";
    public static final String BOOKED = "BOOKED";

    private String slotId;
    private String date;
    private String startTime;
    private String endTime;
    private String status;
    private int hoursFromNow;     // simulated clock: hours between "now" (08:00 today) and the slot

    // Constructor 1: status given
    public TimeSlot(String slotId, String date, String startTime, String endTime,
                    int hoursFromNow, String status) {
        this.slotId = slotId;
        this.date = date;
        this.startTime = startTime;
        this.endTime = endTime;
        this.hoursFromNow = hoursFromNow;
        this.status = status;
    }

    // Constructor 2 (overloaded): a new slot is FREE
    public TimeSlot(String slotId, String date, String startTime, String endTime, int hoursFromNow) {
        this(slotId, date, startTime, endTime, hoursFromNow, FREE);
    }

    public boolean isFree() {
        return status.equals(FREE);
    }

    // check and mark in one step, so a slot can never be booked twice
    public boolean book() {
        if (isFree()) {
            status = BOOKED;
            return true;
        }
        return false;
    }

    public void release() {
        status = FREE;
    }

    public String getStartDateTime() {
        return date + " " + startTime;
    }

    public String getSlotId() { return slotId; }
    public String getDate() { return date; }
    public void setDate(String date) { this.date = date; }
    public String getStartTime() { return startTime; }
    public void setStartTime(String startTime) { this.startTime = startTime; }
    public String getEndTime() { return endTime; }
    public void setEndTime(String endTime) { this.endTime = endTime; }
    public String getStatus() { return status; }
    public int getHoursFromNow() { return hoursFromNow; }
    public void setHoursFromNow(int hoursFromNow) { this.hoursFromNow = hoursFromNow; }
}
