package model;

/** Working hours of one doctor; owns the TimeSlot array (composition). */
public class Schedule {
    private static final int NOW_HOUR = 8;   // the demo clock starts at 08:00 on the first day
    public static final String[] DATES = { "2026-11-22", "2026-11-23", "2026-11-24", "2026-11-25",
                                           "2026-11-26", "2026-11-27", "2026-11-28" };

    private String scheduleId;
    private int startHour;
    private int endHour;
    private int slotMinutes;
    private TimeSlot[] slots = new TimeSlot[200];   // composition: slots belong to this schedule
    private int slotCount = 0;

    public Schedule(String scheduleId, int startHour, int endHour, int slotMinutes) {
        this.scheduleId = scheduleId;
        this.startHour = startHour;
        this.endHour = endHour;
        this.slotMinutes = slotMinutes;
    }

    // Constructor 2 (overloaded): default working hours 09:00-13:00, one-hour slots
    public Schedule(String scheduleId) {
        this(scheduleId, 9, 13, 60);
    }

    private static String hourText(int hour) {
        return (hour < 10 ? "0" : "") + hour + ":00";
    }

    /** Creates the slots of the first daysAhead days (at most the number of demo dates). */
    public void generateSlots(int daysAhead) {
        int step = slotMinutes / 60;
        if (step < 1) {
            step = 1;
        }
        for (int d = 0; d < daysAhead && d < DATES.length; d++) {
            for (int h = startHour; h + step <= endHour; h += step) {
                slotCount++;
                String id = scheduleId + "-S" + slotCount;
                slots[slotCount - 1] = new TimeSlot(id, DATES[d], hourText(h), hourText(h + step),
                                                    d * 24 + (h - NOW_HOUR));
            }
        }
    }

    /** Changes the working hours and creates the slots again (only if nothing is booked yet). */
    public boolean updateHours(int newStart, int newEnd) {
        if (newStart >= newEnd) {
            return false;
        }
        for (int i = 0; i < slotCount; i++) {
            if (!slots[i].isFree()) {
                return false;
            }
        }
        this.startHour = newStart;
        this.endHour = newEnd;
        int days = slotCount == 0 ? 0 : 7;
        slotCount = 0;
        generateSlots(days);
        return true;
    }

    public TimeSlot[] getFreeSlots(String date) {
        int n = 0;
        for (int i = 0; i < slotCount; i++) {
            if (slots[i].isFree() && slots[i].getDate().equals(date)) {
                n++;
            }
        }
        TimeSlot[] result = new TimeSlot[n];
        int k = 0;
        for (int i = 0; i < slotCount; i++) {
            if (slots[i].isFree() && slots[i].getDate().equals(date)) {
                result[k++] = slots[i];
            }
        }
        return result;
    }

    public TimeSlot findSlot(String slotId) {
        for (int i = 0; i < slotCount; i++) {
            if (slots[i].getSlotId().equalsIgnoreCase(slotId)) {
                return slots[i];
            }
        }
        return null;
    }

    public String getScheduleId() { return scheduleId; }
    public void setScheduleId(String scheduleId) { this.scheduleId = scheduleId; }
    public int getStartHour() { return startHour; }
    public int getEndHour() { return endHour; }
    public int getSlotMinutes() { return slotMinutes; }
    public void setSlotMinutes(int slotMinutes) { this.slotMinutes = slotMinutes; }
    public int getSlotCount() { return slotCount; }
}
