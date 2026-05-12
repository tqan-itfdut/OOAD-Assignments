package Calender.dal;

import Calender.model.Appointment;
import Calender.model.GroupMeeting;
import Calender.model.Reminder;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class InMemoryAppointmentRepository implements IAppointmentRepository {

    private final List<Appointment> appointments = new ArrayList<>();
    private final List<GroupMeeting> groupMeetings = new ArrayList<>();
    private final List<Reminder> reminders = new ArrayList<>();

    @Override
    public void save(Appointment appointment) {
        appointments.add(appointment);
    }

    @Override
    public void delete(Appointment appointment) {
        appointments.remove(appointment);
    }

    @Override
    public List<Appointment> findAll() {
        return Collections.unmodifiableList(appointments);
    }

    @Override
    public List<GroupMeeting> findAllGroupMeetings() {
        return Collections.unmodifiableList(groupMeetings);
    }

    @Override
    public void addGroupMeeting(GroupMeeting gm) {
        groupMeetings.add(gm);
    }

    @Override
    public void saveReminder(Reminder reminder) {
        reminders.add(reminder);
        reminder.set();
    }

    @Override
    public List<Reminder> findAllReminders() {
        return Collections.unmodifiableList(reminders);
    }
}
