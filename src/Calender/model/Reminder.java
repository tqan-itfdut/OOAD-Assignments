package Calender.model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class Reminder {
    private LocalDateTime reminderTime;
    private String type;

    public Reminder(LocalDateTime reminderTime, String type) {
        this.reminderTime = reminderTime;
        this.type = type;
    }

    public LocalDateTime getReminderTime() {
        return reminderTime;
    }
    public String getType(){
        return type;
    }

    public void set() {
        System.out.println("[Reminder SET] " + this);
    }
    public void cancel() {
        System.out.println("[Reminder CANCELLED] " + this);
    }

    @Override
    public String toString() {
        return type + " @ " + reminderTime.format(DateTimeFormatter.ofPattern("HH:mm dd/MM/yyyy"));
    }
}
