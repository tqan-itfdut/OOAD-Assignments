package Calender.model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class GroupMeeting extends Appointment {

    private List<String> participants = new ArrayList<>();

    public GroupMeeting(String name, String location, LocalDateTime startTime, LocalDateTime endTime, Reminder reminder) {
        super(name, location, startTime, endTime, reminder);
    }

    public List<String> getParticipants() {
        return participants;
    }

    public void addParticipant(String username) {
        if (!participants.contains(username))
            participants.add(username);
    }

    public boolean matchesNameAndDuration(Appointment appt) {
        return getName().equalsIgnoreCase(appt.getName()) && getDurationMinutes() == appt.getDurationMinutes();
    }
}
