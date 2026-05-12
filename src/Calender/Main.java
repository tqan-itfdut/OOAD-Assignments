package Calender;

import Calender.bll.*;
import Calender.dal.InMemoryAppointmentRepository;
import Calender.model.*;
import Calender.view.CalendarUI;

import javax.swing.*;
import java.time.*;

public class Main {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ignored) {}

            InMemoryAppointmentRepository repo = new InMemoryAppointmentRepository();
            seedDemoData(repo);

            AddAppointmentService service = new AddAppointmentService(repo);
            new CalendarUI(service);
        });
    }

    private static void seedDemoData(InMemoryAppointmentRepository repo) {
        LocalDate today = LocalDate.now();

        repo.save(new Appointment(
                "Lunch with team", "Cafeeteria",
                today.atTime(12, 0), today.atTime(13, 0),
                new Reminder(today.atTime(11, 45), "15 min before")
        ));

        repo.save(new Appointment(
                "Code Review", "Room 3B",
                today.atTime(14, 0), today.atTime(15, 0),
                null
        ));

        GroupMeeting gm = new GroupMeeting(
                "Daily Standup", "Zoom",
                today.atTime(9, 0), today.atTime(9, 15),
                null
        );

        gm.addParticipant(new User("alice"));
        gm.addParticipant(new User("bob"));

        repo.addGroupMeeting(gm);

        repo.save(gm);
    }
}