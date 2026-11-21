package model;

/** Working hours of one doctor; creates the doctor's time slots (Assignment 3: Schedule). */
public class Schedule {
    private static final int NOW_HOUR = 8;    // the demo clock starts at 08:00 on the first day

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

    private String formatTime(int totalMinutes) {
        int h = totalMinutes / 60;
        int m = totalMinutes % 60;
        String hh = "" + h;
        String mm = "" + m;
        if (h < 10) {
            hh = "0" + h;
        }
        if (m < 10) {
            mm = "0" + m;
        }
        return hh + ":" + mm;
    }

    // creates the slots of one day; daysAhead = 0 means today
    public TimeSlot[] generateSlots(String date, int daysAhead) {
        int n = ((endHour - startHour) * 60) / slotMinutes;
        TimeSlot[] created = new TimeSlot[n];
        for (int i = 0; i < n; i++) {
            int startMin = startHour * 60 + i * slotMinutes;
            int hours = daysAhead * 24 + startMin / 60 - NOW_HOUR;
            String id = scheduleId + "-S" + (slotCount + 1);
            TimeSlot t = new TimeSlot(id, date, formatTime(startMin), formatTime(startMin + slotMinutes), hours);
            created[i] = t;
            if (slotCount < slots.length) {
                slots[slotCount] = t;
                slotCount++;
            }
        }
        return created;
    }

    public TimeSlot[] getFreeSlots(String date) {
        int matches = 0;
        for (int i = 0; i < slotCount; i++) {
            if (slots[i].getDate().equals(date) && slots[i].isFree()) {
                matches++;
            }
        }
        TimeSlot[] result = new TimeSlot[matches];
        int k = 0;
        for (int i = 0; i < slotCount; i++) {
            if (slots[i].getDate().equals(date) && slots[i].isFree()) {
                result[k] = slots[i];
                k++;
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

    public boolean updateHours(int start, int end) {
        if (start >= 0 && end <= 24 && start < end) {
            startHour = start;
            endHour = end;
            return true;
        }
        return false;
    }

    public String getScheduleId() { return scheduleId; }
    public int getStartHour() { return startHour; }
    public int getEndHour() { return endHour; }
    public int getSlotMinutes() { return slotMinutes; }
    public void setSlotMinutes(int slotMinutes) { this.slotMinutes = slotMinutes; }
    public int getSlotCount() { return slotCount; }
}
