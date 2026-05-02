package Calender.model;

import java.time.LocalDateTime;
import java.time.Duration;
import java.time.format.DateTimeFormatter;

public class Appointment {
    private String name;
    private String location;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private Reminder reminder;

    public Appointment(String name, String location, LocalDateTime startTime, LocalDateTime endTime, Reminder reminder) {
        this.name = name;
        this.location = location;
        this.startTime = startTime;
        this.endTime = endTime;
        this.reminder = reminder;
    }

    public String getName() {
        return name;
    }
    public String getLocation() {
        return location;
    }
    public LocalDateTime getStartTime() {
        return startTime;
    }
    public LocalDateTime getEndTime() {
        return endTime;
    }
    public Reminder getReminder() {
        return reminder;
    }

    public void setStartTime(LocalDateTime t) {
        startTime = t;
    }
    public void setEndTime(LocalDateTime t) {
        endTime   = t;
    }

    public long getDurationMinutes() {
        return Duration.between(startTime, endTime).toMinutes();
    }

    public boolean overlaps(Appointment other) {
        return startTime.isBefore(other.endTime)
            && other.startTime.isBefore(endTime);
    }

    @Override
    public String toString() {
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("HH:mm");
        return name + "  " + startTime.format(fmt) + "–" + endTime.format(fmt)
               + (location.isBlank() ? "" : "  @ " + location);
    }
}
