package Calender.bll;

import Calender.dal.IAppointmentRepository;
import Calender.model.Appointment;
import Calender.model.GroupMeeting;
import Calender.model.Reminder;
import Calender.model.User;

import java.time.LocalDateTime;
import java.util.List;

public class AddAppointmentService {

    private final IAppointmentRepository repo;

    public AddAppointmentService(IAppointmentRepository repo) {
        this.repo = repo;
    }

    public String validateInput(String name, LocalDateTime start, LocalDateTime end) {
        if (name == null || name.isBlank())
            return "Appointment name cannot be empty.";
        if (start == null)
            return "Start time is required.";
        if (end   == null)
            return "End time is required.";
        if (!end.isAfter(start))
            return "End time must be after start time (negative duration not allowed).";
        return null;
    }


    public Appointment createAppointment(String name, String location, LocalDateTime start, LocalDateTime end, Reminder reminder) {
        return new Appointment(name, location, start, end, reminder);
    }

    public GroupMeeting findMatchingGroupMeeting(Appointment appt) {
        for (GroupMeeting gm : repo.findAllGroupMeetings()) {
            if (gm.matchesNameAndDuration(appt)) return gm;
        }
        return null;
    }

    public void joinGroupMeeting(User username, GroupMeeting gm) {
        gm.addParticipant(username.getUsername());
    }

    public Appointment findConflict(Appointment appt) {
        for (Appointment existing : repo.findAll()) {
            if (existing != appt && existing.overlaps(appt)) return existing;
        }
        return null;
    }

    public void updateAppointmentTime(Appointment appt,
                                      LocalDateTime newStart, LocalDateTime newEnd) {
        appt.setStartTime(newStart);
        appt.setEndTime(newEnd);
    }

    public void removeAppointment(Appointment appt) {
        repo.delete(appt);
    }

    public boolean saveAppointment(Appointment appt) {
        repo.save(appt);
        if (appt.getReminder() != null) {
            repo.saveReminder(appt.getReminder());
        }
        return true;
    }


    public List<Appointment> getAllAppointments() {
        return repo.findAll();
    }
}
