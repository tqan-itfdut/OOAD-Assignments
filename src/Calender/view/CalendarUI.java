package Calender.view;

import Calender.bll.AddAppointmentService;
import Calender.model.Appointment;
import Calender.model.GroupMeeting;
import Calender.model.User;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;
import java.time.*;
import java.time.format.*;
import java.util.*;
import java.util.List;

public class CalendarUI extends JFrame {

    private final AddAppointmentService service;
    private final User currentUser = new User("ann");

    private LocalDate displayMonth = LocalDate.now().withDayOfMonth(1);
    private LocalDate activeDate = LocalDate.now();

    private static final Color ACCENT = new Color(88, 86, 214);
    private static final Color ACCENT_L = new Color(230, 228, 255);
    private static final Color BG = new Color(245, 245, 250);
    private static final Color CELL = Color.WHITE;
    private static final Color CELL_HOV = new Color(242, 241, 255);
    private static final Color TEXT = new Color(30, 30, 50);
    private static final Color MUTED = new Color(150, 150, 170);

    private JPanel calGrid;
    private JLabel lblMonth, lblSideDate;
    private JPanel apptListPanel;

    public CalendarUI(AddAppointmentService service) {
        super("My Calendar");
        this.service = service;
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(920, 640);
        setMinimumSize(new Dimension(780, 500));
        setLocationRelativeTo(null);
        buildLayout();
        refresh();
        setVisible(true);
    }

    private void buildLayout() {
        setBackground(BG);
        setLayout(new BorderLayout());
        add(buildTopBar(), BorderLayout.NORTH);
        add(buildCalPanel(), BorderLayout.CENTER);
        add(buildSideBar(), BorderLayout.EAST);
    }

    private JPanel buildTopBar() {
        JPanel bar = new JPanel(new BorderLayout());
        bar.setBackground(ACCENT);
        bar.setBorder(new EmptyBorder(12, 20, 12, 20));

        JLabel title = new JLabel("My Calendar");
        title.setFont(new Font("Segoe UI", Font.BOLD, 18));
        title.setForeground(Color.WHITE);

        JPanel nav = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        nav.setOpaque(false);
        JButton prev = navBtn("‹");
        JButton next = navBtn("›");
        lblMonth = new JLabel();
        lblMonth.setFont(new Font("Segoe UI", Font.BOLD, 14));
        lblMonth.setForeground(Color.WHITE);
        prev.addActionListener(e -> { displayMonth = displayMonth.minusMonths(1); refresh(); });
        next.addActionListener(e -> { displayMonth = displayMonth.plusMonths(1); refresh(); });
        nav.add(prev); nav.add(lblMonth); nav.add(next);

        bar.add(title, BorderLayout.WEST);
        bar.add(nav,   BorderLayout.EAST);
        return bar;
    }

    private JPanel buildCalPanel() {
        JPanel wrap = new JPanel(new BorderLayout(0, 0));
        wrap.setBackground(BG);
        wrap.setBorder(new EmptyBorder(12, 12, 12, 0));

        JPanel header = new JPanel(new GridLayout(1, 7));
        header.setBackground(BG);
        for (String d : new String[]{"Mon","Tue","Wed","Thu","Fri","Sat","Sun"}) {
            JLabel l = new JLabel(d, SwingConstants.CENTER);
            l.setFont(new Font("Segoe UI", Font.BOLD, 12));
            l.setForeground(MUTED);
            l.setBorder(new EmptyBorder(0, 0, 6, 0));
            header.add(l);
        }

        calGrid = new JPanel(new GridLayout(6, 7, 4, 4));
        calGrid.setBackground(BG);

        wrap.add(header,  BorderLayout.NORTH);
        wrap.add(calGrid, BorderLayout.CENTER);
        return wrap;
    }

    private JPanel buildSideBar() {
        JPanel side = new JPanel(new BorderLayout(0, 10));
        side.setPreferredSize(new Dimension(245, 0));
        side.setBackground(Color.WHITE);
        side.setBorder(new CompoundBorder(
            new MatteBorder(0, 1, 0, 0, new Color(220, 220, 230)),
            new EmptyBorder(16, 14, 16, 14)));

        lblSideDate = new JLabel();
        lblSideDate.setFont(new Font("Segoe UI", Font.BOLD, 14));
        lblSideDate.setForeground(TEXT);

        apptListPanel = new JPanel();
        apptListPanel.setLayout(new BoxLayout(apptListPanel, BoxLayout.Y_AXIS));
        apptListPanel.setBackground(Color.WHITE);
        JScrollPane scroll = new JScrollPane(apptListPanel);
        scroll.setBorder(null);
        scroll.getViewport().setBackground(Color.WHITE);

        JButton addBtn = new JButton("Add Appointment");
        addBtn.setBackground(ACCENT);
        addBtn.setForeground(Color.WHITE);

        addBtn.setContentAreaFilled(false);
        addBtn.setOpaque(true);

        addBtn.setFont(new Font("Segoe UI", Font.BOLD, 13));
        addBtn.setBorder(new EmptyBorder(10, 14, 10, 14));
        addBtn.setFocusPainted(false);
        addBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        addBtn.addActionListener(e -> openAddDialog(LocalTime.now().getHour()));

        side.add(lblSideDate, BorderLayout.NORTH);
        side.add(scroll, BorderLayout.CENTER);
        side.add(addBtn, BorderLayout.SOUTH);
        return side;
    }

    private void refresh() {
        lblMonth.setText(displayMonth.format(DateTimeFormatter.ofPattern("MMMM yyyy")));
        rebuildGrid();
        rebuildSide();
    }

    private void rebuildGrid() {
        calGrid.removeAll();
        LocalDate today = LocalDate.now();
        LocalDate firstDay = displayMonth.withDayOfMonth(1);
        int startDow = firstDay.getDayOfWeek().getValue(); // Mon=1
        int daysInMon = displayMonth.lengthOfMonth();

        for (int i = 1; i < startDow; i++)
            calGrid.add(blankCell());
        for (int d = 1; d <= daysInMon; d++)
            calGrid.add(dayCell(displayMonth.withDayOfMonth(d), today));
        int filled = (startDow - 1) + daysInMon;
        for (int i = filled; i < 42; i++)
            calGrid.add(blankCell());

        calGrid.revalidate(); calGrid.repaint();
    }

    private JPanel dayCell(LocalDate date, LocalDate today) {
        boolean active = date.equals(activeDate);
        boolean isToday = date.equals(today);

        JPanel cell = new JPanel(new BorderLayout());
        cell.setBackground(active ? ACCENT_L : CELL);
        cell.setBorder(new CompoundBorder(
            new LineBorder(active ? ACCENT : new Color(228,228,235), active ? 2 : 1),
            new EmptyBorder(4,6,4,6)));
        cell.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        JLabel num = new JLabel(String.valueOf(date.getDayOfMonth()));
        num.setFont(new Font("Segoe UI", isToday ? Font.BOLD : Font.PLAIN, 13));
        num.setForeground(isToday ? ACCENT : (active ? ACCENT : TEXT));

        long count = service.getAllAppointments().stream()
            .filter(a -> a.getStartTime().toLocalDate().equals(date)).count();
        JPanel dots = new JPanel(new FlowLayout(FlowLayout.LEFT, 2, 0));
        dots.setOpaque(false);
        for (int i = 0; i < Math.min(count, 3); i++) {
            JLabel dot = new JLabel("●");
            dot.setFont(new Font("Segoe UI", Font.PLAIN, 7));
            dot.setForeground(ACCENT);
            dots.add(dot);
        }

        cell.add(num,  BorderLayout.NORTH);
        cell.add(dots, BorderLayout.SOUTH);

        cell.addMouseListener(new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent e) {
                activeDate = date;
                if (e.getClickCount() == 2) openAddDialog(LocalTime.now().getHour());
                refresh();
            }
            @Override public void mouseEntered(MouseEvent e) {
                if (!date.equals(activeDate)) cell.setBackground(CELL_HOV);
            }
            @Override public void mouseExited(MouseEvent e) {
                cell.setBackground(date.equals(activeDate) ? ACCENT_L : CELL);
            }
        });
        return cell;
    }

    private JPanel blankCell() {
        JPanel p = new JPanel();
        p.setBackground(new Color(235,235,240));
        p.setBorder(new LineBorder(new Color(225,225,232)));
        return p;
    }

    private void rebuildSide() {
        lblSideDate.setText(activeDate.format(DateTimeFormatter.ofPattern("EEEE, d MMM")));
        apptListPanel.removeAll();

        List<Appointment> dayAppts = new ArrayList<>();
        for (Appointment a : service.getAllAppointments()) {
            if (a.getStartTime().toLocalDate().equals(activeDate)) dayAppts.add(a);
        }
        dayAppts.sort(Comparator.comparing(Appointment::getStartTime));

        if (dayAppts.isEmpty()) {
            JLabel none = new JLabel("No appointments today");
            none.setForeground(MUTED);
            none.setFont(new Font("Segoe UI", Font.ITALIC, 13));
            none.setBorder(new EmptyBorder(8,0,0,0));
            apptListPanel.add(none);
        } else {
            for (Appointment a : dayAppts) apptListPanel.add(apptCard(a));
        }
        apptListPanel.revalidate(); apptListPanel.repaint();
    }

    private JPanel apptCard(Appointment a) {
        JPanel card = new JPanel(new BorderLayout(4, 2));
        card.setBackground(ACCENT_L);
        card.setBorder(new CompoundBorder(
            new LineBorder(ACCENT, 1, true), new EmptyBorder(7,10,7,10)));
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 72));

        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("HH:mm");
        JLabel nameLbl = new JLabel(a.getName());
        nameLbl.setFont(new Font("Segoe UI", Font.BOLD, 12));
        nameLbl.setForeground(ACCENT);

        String info = a.getStartTime().format(fmt) + "–" + a.getEndTime().format(fmt)
                    + (a.getLocation().isBlank() ? "" : "  @ " + a.getLocation());
        JLabel sub = new JLabel(info);
        sub.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        sub.setForeground(new Color(100,100,140));

        card.add(nameLbl, BorderLayout.NORTH);
        card.add(sub,     BorderLayout.CENTER);
        if (a instanceof GroupMeeting gm) {
            JLabel g = new JLabel("👥 Group · " + gm.getParticipants().size() + " participants");
            g.setFont(new Font("Segoe UI", Font.PLAIN, 10));
            g.setForeground(MUTED);
            card.add(g, BorderLayout.SOUTH);
        }

        JPanel wrap = new JPanel(new BorderLayout());
        wrap.setBackground(Color.WHITE);
        wrap.setBorder(new EmptyBorder(0,0,6,0));
        wrap.add(card);
        wrap.setAlignmentX(Component.LEFT_ALIGNMENT);
        return wrap;
    }

    public void openAddDialog(int presetHour) {
        AddAppointmentDialog dlg = new AddAppointmentDialog(
            this, service, currentUser, activeDate, presetHour);
        dlg.setVisible(true);
        if (dlg.isSaved()) refresh();
    }

    private JButton navBtn(String t) {
        JButton b = new JButton(t);
        b.setForeground(Color.WHITE);
        b.setBackground(new Color(70, 68, 190));

        b.setOpaque(true);
        b.setBorderPainted(false);

        b.setBorder(new EmptyBorder(4,10,4,10));
        b.setFocusPainted(false);
        b.setFont(new Font("Segoe UI", Font.BOLD, 16));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }
}
