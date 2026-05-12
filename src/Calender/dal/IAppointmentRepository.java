package Calender.dal;

import Calender.model.Appointment;
import Calender.model.GroupMeeting;
import Calender.model.Reminder;

import java.util.List;

public interface IAppointmentRepository {

    void save(Appointment appointment);
    void delete(Appointment appointment);
    List<Appointment> findAll();

    List<GroupMeeting> findAllGroupMeetings();
    void addGroupMeeting(GroupMeeting gm);

    void saveReminder(Reminder reminder);
    List<Reminder> findAllReminders();
}
