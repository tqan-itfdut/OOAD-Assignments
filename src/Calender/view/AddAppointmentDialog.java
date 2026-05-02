package Calender.view;

import Calender.bll.AddAppointmentService;
import Calender.model.Appointment;
import Calender.model.GroupMeeting;
import Calender.model.Reminder;
import Calender.model.User;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;
import java.time.*;
import java.time.format.*;

public class AddAppointmentDialog extends JDialog {

    private final AddAppointmentService service;
    private final User currentUser;
    private final LocalDate selectedDate;

    private JTextField tfName, tfLocation;
    private JSpinner spStartH, spStartM, spEndH, spEndM;
    private JComboBox<String> cbReminder;
    private JLabel  lblError;
    private boolean  saved = false;

    private static final Color ACCENT = new Color(88, 86, 214);

    public AddAppointmentDialog(Frame owner, AddAppointmentService service, User currentUser, LocalDate date, int presetHour) {
        super(owner, "Add Appointment", true);
        this.service = service;
        this.currentUser = currentUser;
        this.selectedDate = date;
        buildUI(presetHour);
        pack();
        setMinimumSize(new Dimension(460, 0));
        setLocationRelativeTo(owner);
    }

    private void buildUI(int presetHour) {
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(Color.WHITE);

        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(ACCENT);

        header.setOpaque(true);

        header.setBorder(new EmptyBorder(14, 20, 14, 20));
        JLabel t = new JLabel("New Appointment");
        t.setFont(new Font("Segoe UI", Font.BOLD, 16));
        t.setForeground(Color.WHITE);
        JLabel sub = new JLabel(selectedDate.format(DateTimeFormatter.ofPattern("EEEE, d MMMM yyyy")));
        sub.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        sub.setForeground(new Color(200, 198, 255));
        header.add(t,   BorderLayout.CENTER);
        header.add(sub, BorderLayout.SOUTH);

        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(Color.WHITE);
        form.setBorder(new EmptyBorder(18, 22, 6, 22));
        GridBagConstraints g = new GridBagConstraints();
        g.fill = GridBagConstraints.HORIZONTAL;
        g.insets = new Insets(6, 4, 6, 4);

        addRow(form, g, 0, "Name *",   tfName     = inputField("e.g. Team Standup"));
        addRow(form, g, 1, "Location", tfLocation = inputField("e.g. Room 204 / Zoom"));

        g.gridx=0; g.gridy=2; g.weightx=0; g.gridwidth=1;
        form.add(lbl("Start time"), g);
        spStartH = timeSpinner(presetHour);
        spStartM = timeSpinner(0);
        addTimeRow(form, g, 2, spStartH, spStartM);

        addTimeRow(form, g, 3, spEndH = timeSpinner(Math.min(presetHour+1,23)),
                                spEndM = timeSpinner(0));
        g.gridx=0; g.gridy=3; g.weightx=0; g.gridwidth=1;
        form.add(lbl("End time"), g);

        cbReminder = new JComboBox<>(new String[]{
            "None","5 min before","15 min before","30 min before","1 hour before","1 day before"});
        cbReminder.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        addRow(form, g, 4, "Reminder", cbReminder);

        lblError = new JLabel(" ");
        lblError.setForeground(new Color(200, 50, 50));
        lblError.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        g.gridx=0; g.gridy=5; g.gridwidth=4; g.weightx=1;
        form.add(lblError, g);

        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 10));
        btnRow.setBackground(Color.WHITE);
        btnRow.setBorder(new MatteBorder(1,0,0,0, new Color(230,230,235)));
        JButton cancel  = btn("Cancel", new Color(230,230,235), Color.DARK_GRAY);
        JButton confirm = btn("Add Appointment", ACCENT, Color.WHITE);
        cancel.addActionListener(e -> dispose());
        confirm.addActionListener(e -> onConfirm());
        btnRow.add(cancel);
        btnRow.add(confirm);

        root.add(header, BorderLayout.NORTH);
        root.add(form,   BorderLayout.CENTER);
        root.add(btnRow, BorderLayout.SOUTH);
        setContentPane(root);
    }

    private void onConfirm() {
        lblError.setText(" ");

        String name  = rawText(tfName);
        String location = rawText(tfLocation);
        LocalDateTime start = dateTime((int) spStartH.getValue(), (int) spStartM.getValue());
        LocalDateTime end   = dateTime((int) spEndH.getValue(),   (int) spEndM.getValue());

        String error = service.validateInput(name, start, end);
        if (error != null) { lblError.setText(error); return; }

        Reminder reminder = buildReminder(start);
        Appointment appt  = service.createAppointment(name, location, start, end, reminder);

        GroupMeeting gm = service.findMatchingGroupMeeting(appt);
        if (gm != null) {
            int ans = JOptionPane.showConfirmDialog(this,
                "<html>A group meeting <b>" + gm.getName()
                + "</b> with the same name and duration exists.<br>"
                + "Do you want to <b>join it</b> instead of creating a new one?</html>",
                "Join Group Meeting?",
                JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);

            if (ans == JOptionPane.YES_OPTION) {
                service.joinGroupMeeting(currentUser, gm);   // BLL call
                JOptionPane.showMessageDialog(this,
                    "You have joined: " + gm.getName(),
                    "Joined!", JOptionPane.INFORMATION_MESSAGE);
                saved = true;
                dispose();
                return;
            }
        }

        while (true) {
            Appointment conflict = service.findConflict(appt);
            if (conflict == null) break;

            Object[] opts = { "Choose new time", "Replace existing", "Cancel" };
            int choice = JOptionPane.showOptionDialog(this,
                "<html>Time conflict with: <b>" + conflict + "</b><br>What would you like to do?</html>",
                "Schedule Conflict", JOptionPane.DEFAULT_OPTION,
                JOptionPane.WARNING_MESSAGE, null, opts, opts[0]);

            if (choice == 0) {
                LocalDateTime[] times = promptNewTime(appt);
                if (times == null) return; // cancelled
                service.updateAppointmentTime(appt, times[0], times[1]);

                String v = service.validateInput(appt.getName(), times[0], times[1]);
                if (v != null) { lblError.setText(v); return; }

            } else if (choice == 1) {
                service.removeAppointment(conflict);
                break;
            } else {
                return;
            }
        }

        service.saveAppointment(appt);
        saved = true;
        dispose();
    }

    private LocalDateTime[] promptNewTime(Appointment appt) {
        JSpinner sh = timeSpinner(appt.getStartTime().getHour());
        JSpinner sm = timeSpinner(appt.getStartTime().getMinute());
        JSpinner eh = timeSpinner(appt.getEndTime().getHour());
        JSpinner em = timeSpinner(appt.getEndTime().getMinute());
        JPanel p = new JPanel(new GridLayout(2, 4, 6, 6));
        p.add(new JLabel("New start:"));p.add(sh);p.add(new JLabel(":"));p.add(sm);
        p.add(new JLabel("New end:"));  p.add(eh);p.add(new JLabel(":"));p.add(em);
        int r = JOptionPane.showConfirmDialog(this, p, "Enter new time", JOptionPane.OK_CANCEL_OPTION);
        if (r != JOptionPane.OK_OPTION) return null;
        return new LocalDateTime[]{ dateTime((int)sh.getValue(),(int)sm.getValue()),
                                     dateTime((int)eh.getValue(),(int)em.getValue()) };
    }

    private LocalDateTime dateTime(int h, int m) { return selectedDate.atTime(h, m); }

    private Reminder buildReminder(LocalDateTime start) {
        String sel = (String) cbReminder.getSelectedItem();
        long mins = switch (sel) {
            case "5 min before"  -> 5;
            case "15 min before" -> 15;
            case "30 min before" -> 30;
            case "1 hour before" -> 60;
            case "1 day before"  -> 1440;
            default -> -1;
        };
        return (mins < 0) ? null : new Reminder(start.minusMinutes(mins), sel);
    }

    private String rawText(JTextField f) {
        String t = f.getText().trim();
        return (t.startsWith("e.g.") || t.startsWith("E.g.")) ? "" : t;
    }

    private void addRow(JPanel p, GridBagConstraints g, int row, String labelText, JComponent comp) {
        g.gridx=0; g.gridy=row; g.weightx=0; g.gridwidth=1; p.add(lbl(labelText), g);
        g.gridx=1; g.weightx=1; g.gridwidth=3; p.add(comp, g);
    }

    private void addTimeRow(JPanel p, GridBagConstraints g, int row, JSpinner h, JSpinner m) {
        g.gridx=1; g.gridy=row; g.weightx=0; g.gridwidth=1; p.add(h, g);
        g.gridx=2; p.add(new JLabel(":"), g);
        g.gridx=3; p.add(m, g);
    }

    private JLabel lbl(String t) {
        JLabel l = new JLabel(t);
        l.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        l.setForeground(new Color(80,80,100));
        return l;
    }

    private JTextField inputField(String placeholder) {
        JTextField f = new JTextField(20);
        f.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        f.setBorder(new CompoundBorder(new LineBorder(new Color(200,200,210)),
                                        new EmptyBorder(5,8,5,8)));
        f.setForeground(Color.GRAY);
        f.setText(placeholder);
        f.addFocusListener(new FocusAdapter() {
            public void focusGained(FocusEvent e) {
                if (f.getText().startsWith("e.g.")) { f.setText(""); f.setForeground(Color.BLACK); }
            }
            public void focusLost(FocusEvent e) {
                if (f.getText().isBlank()) { f.setText(placeholder); f.setForeground(Color.GRAY); }
            }
        });
        return f;
    }

    private JSpinner timeSpinner(int val) {
        JSpinner s = new JSpinner(new SpinnerNumberModel(val, 0, 59, 1));
        s.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        s.setPreferredSize(new Dimension(58, 30));
        ((JSpinner.NumberEditor) s.getEditor()).getTextField()
            .setHorizontalAlignment(JTextField.CENTER);
        return s;
    }

    private JButton btn(String text, Color bg, Color fg) {
        JButton b = new JButton(text);
        b.setBackground(bg);
        b.setForeground(fg);

        b.setContentAreaFilled(false);
        b.setOpaque(true);

        b.setFont(new Font("Segoe UI", Font.BOLD, 13));
        b.setBorder(new EmptyBorder(8,18,8,18));
        b.setFocusPainted(false);
        return b;
    }

    public boolean isSaved() { return saved; }
}
