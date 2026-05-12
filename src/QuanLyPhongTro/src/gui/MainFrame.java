package QuanLyPhongTro.src.gui;

import QuanLyPhongTro.src.bll.PhongTroBLL;

import javax.swing.*;
import java.awt.*;

public class MainFrame extends JFrame {

    private JTabbedPane tabbedPane;
    private PhongTroPanel   phongTroPanel;
    private KhachThuePanel  khachThuePanel;
    private HopDongPanel    hopDongPanel;
    private HoaDonPanel     hoaDonPanel;

    private JLabel lblPhongTrong;
    private JLabel lblPhongDaThue;
    private PhongTroBLL phongBLL = new PhongTroBLL();

    public MainFrame() {
        setTitle("He Thong Quan Ly Phong Tro");
        setSize(1100, 700);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        initComponents();
        updateStats();
    }

    private void initComponents() {
        JPanel header = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));

        JLabel title = new JLabel("QUAN LY PHONG TRO!");
        lblPhongTrong  = new JLabel("Phong trong: --");
        lblPhongDaThue = new JLabel("Da thue: --");

        header.add(title);
        header.add(new JSeparator(SwingConstants.VERTICAL));
        header.add(lblPhongTrong);
        header.add(lblPhongDaThue);

        tabbedPane = new JTabbedPane(JTabbedPane.TOP);

        phongTroPanel  = new PhongTroPanel(this);
        khachThuePanel = new KhachThuePanel();
        hopDongPanel   = new HopDongPanel(this);
        hoaDonPanel    = new HoaDonPanel(this);

        tabbedPane.addTab("Phong Tro",   phongTroPanel);
        tabbedPane.addTab("Khach Thue",  khachThuePanel);
        tabbedPane.addTab("Hop Dong",    hopDongPanel);
        tabbedPane.addTab("Hoa Don",     hoaDonPanel);

        JPanel statusBar = new JPanel(new FlowLayout(FlowLayout.LEFT));

        setLayout(new BorderLayout());
        add(header,     BorderLayout.NORTH);
        add(tabbedPane, BorderLayout.CENTER);
        add(statusBar,  BorderLayout.SOUTH);
    }

    public void updateStats() {
        try {
            int trong  = phongBLL.soPhongTrong();
            int daThue = phongBLL.soPhongDaThue();
            lblPhongTrong.setText("Phong trong: " + trong);
            lblPhongDaThue.setText("Da thue: " + daThue);
        } catch (Exception ignored) {}
    }

    public void refreshPhongTro() { phongTroPanel.loadData(); }
    public void refreshHopDong()  { hopDongPanel.loadData(); }
    public void refreshHoaDon()   { hoaDonPanel.loadData(); }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            MainFrame frame = new MainFrame();
            frame.setVisible(true);
        });
    }
}