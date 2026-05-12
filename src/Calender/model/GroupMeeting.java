package Calender.model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class GroupMeeting extends Appointment {

    private List<User> participants = new ArrayList<>();

    public GroupMeeting(String name, String location, LocalDateTime startTime, LocalDateTime endTime, Reminder reminder) {
        super(name, location, startTime, endTime, reminder);
    }

    public List<User> getParticipants() {
        return participants;
    }

    public void addParticipant(User user) {
        boolean exists = false;

        for (User u : participants) {
            if (u.getUsername().equalsIgnoreCase(user.getUsername())) {
                exists = true;
                break;
            }
        }

        if (!exists) {
            participants.add(user);
        }
    }

    public boolean matchesNameAndDuration(Appointment appt) {
        return getName().equalsIgnoreCase(appt.getName()) && getDurationMinutes() == appt.getDurationMinutes();
    }
}
