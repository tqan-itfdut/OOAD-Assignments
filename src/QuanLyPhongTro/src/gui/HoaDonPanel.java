package QuanLyPhongTro.src.gui;

import QuanLyPhongTro.src.bll.HoaDonBLL;
import QuanLyPhongTro.src.bll.HopDongBLL;
import QuanLyPhongTro.src.model.HoaDon;
import QuanLyPhongTro.src.model.HopDong;

import javax.swing.*;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.text.NumberFormat;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

public class HoaDonPanel extends JPanel {

    private MainFrame  mainFrame;
    private HoaDonBLL  bll    = new HoaDonBLL();
    private HopDongBLL hdBLL  = new HopDongBLL();

    private JTable table;
    private DefaultTableModel tableModel;
    private final String[] COLUMNS = {"ID", "Phong", "Khach", "Thang/Nam", "Tien Phong", "Tien Dien", "Tien Nuoc", "Tong Tien", "Trang Thai"};

    private JComboBox<HopDong> cboHopDong;
    private JTextField txtThang, txtNam, txtDienCu, txtDienMoi, txtNuocCu, txtNuocMoi;
    private JTextField txtDonGiaDien, txtDonGiaNuoc, txtTienPhong;
    private JLabel lblTongTien;
    private JButton btnTaoHoaDon, btnThanhToan, btnXoa, btnLamMoi, btnTinhTien;

    private int selectedId = -1;
    private NumberFormat fmt = NumberFormat.getNumberInstance(new Locale("vi", "VN"));

    public HoaDonPanel(MainFrame mainFrame) {
        this.mainFrame = mainFrame;
        setLayout(new BorderLayout(5, 5));
        initComponents();
        loadData();
    }

    private void initComponents() {
        tableModel = new DefaultTableModel(COLUMNS, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        table = new JTable(tableModel);
        table.setRowHeight(20);
        table.getColumnModel().getColumn(0).setMaxWidth(40);
        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(new TitledBorder("Danh Sach Hoa Don"));

        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(new TitledBorder("Tao Hoa Don"));
        form.setPreferredSize(new Dimension(300, 0));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 6, 4, 6);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill   = GridBagConstraints.HORIZONTAL;

        cboHopDong = new JComboBox<>();
        Calendar cal = Calendar.getInstance();
        txtThang      = new JTextField(String.valueOf(cal.get(Calendar.MONTH) + 1), 10);
        txtNam        = new JTextField(String.valueOf(cal.get(Calendar.YEAR)), 10);
        txtDienCu     = new JTextField("0", 10);
        txtDienMoi    = new JTextField("0", 10);
        txtNuocCu     = new JTextField("0", 10);
        txtNuocMoi    = new JTextField("0", 10);
        txtDonGiaDien = new JTextField("3500", 10);
        txtDonGiaNuoc = new JTextField("15000", 10);
        txtTienPhong  = new JTextField("0", 10);
        lblTongTien   = new JLabel("0 d", JLabel.RIGHT);

        loadHopDongCombo();

        int row = 0;
        addFormRow(form, gbc, row++, "Hop Dong *:",    cboHopDong);
        addFormRow(form, gbc, row++, "Thang *:",       txtThang);
        addFormRow(form, gbc, row++, "Nam *:",         txtNam);

        gbc.gridx = 0; gbc.gridy = row++; gbc.gridwidth = 2;
        form.add(new JSeparator(), gbc);

        gbc.gridwidth = 1;
        addFormRow(form, gbc, row++, "Dien cu:",       txtDienCu);
        addFormRow(form, gbc, row++, "Dien moi:",      txtDienMoi);
        addFormRow(form, gbc, row++, "Don gia dien:",  txtDonGiaDien);
        addFormRow(form, gbc, row++, "Nuoc cu:",       txtNuocCu);
        addFormRow(form, gbc, row++, "Nuoc moi:",      txtNuocMoi);
        addFormRow(form, gbc, row++, "Don gia nuoc:",  txtDonGiaNuoc);
        addFormRow(form, gbc, row++, "Tien phong:",    txtTienPhong);

        gbc.gridx = 0; gbc.gridy = row++; gbc.gridwidth = 2;
        form.add(new JSeparator(), gbc);

        btnTinhTien = new JButton("Tinh Tong");
        gbc.gridx = 0; gbc.gridy = row++; gbc.gridwidth = 2;
        form.add(btnTinhTien, gbc);

        gbc.gridy = row++;
        JPanel tongPanel = new JPanel(new BorderLayout());
        tongPanel.add(new JLabel("TONG TIEN:"), BorderLayout.WEST);
        tongPanel.add(lblTongTien, BorderLayout.EAST);
        form.add(tongPanel, gbc);

        JPanel btnPanel = new JPanel(new GridLayout(2, 2, 4, 4));
        btnTaoHoaDon = new JButton("Luu HD");
        btnThanhToan = new JButton("Thanh Toan");
        btnXoa       = new JButton("Xoa");
        btnLamMoi    = new JButton("Lam Moi");
        btnPanel.add(btnTaoHoaDon); btnPanel.add(btnThanhToan);
        btnPanel.add(btnXoa);       btnPanel.add(btnLamMoi);

        gbc.gridy = row;
        form.add(btnPanel, gbc);

        add(scroll, BorderLayout.CENTER);
        add(form,   BorderLayout.EAST);

        btnTinhTien.addActionListener(e  -> tinhTongTien());
        btnTaoHoaDon.addActionListener(e -> taoHoaDon());
        btnThanhToan.addActionListener(e -> thanhToan());
        btnXoa.addActionListener(e       -> xoaHoaDon());
        btnLamMoi.addActionListener(e    -> { clearForm(); loadData(); loadHopDongCombo(); });
        table.addMouseListener(new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent e) {
                int r = table.getSelectedRow();
                if (r >= 0) selectedId = (int) tableModel.getValueAt(r, 0);
            }
        });
    }

    public void loadData() {
        tableModel.setRowCount(0);
        List<HoaDon> list = bll.getAllHoaDon();
        for (HoaDon h : list) {
            tableModel.addRow(new Object[]{
                    h.getId(), h.getSoPhong(), h.getTenKhach(),
                    h.getThang() + "/" + h.getNam(),
                    fmt.format(h.getTienPhong()) + " d",
                    fmt.format(h.getTienDien())  + " d",
                    fmt.format(h.getTienNuoc())  + " d",
                    fmt.format(h.getTongTien())  + " d",
                    h.getTrangThai()
            });
        }
    }

    private void loadHopDongCombo() {
        cboHopDong.removeAllItems();
        List<HopDong> list = hdBLL.getHopDongDangThue();
        for (HopDong hd : list) cboHopDong.addItem(hd);
        cboHopDong.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean isSelected, boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                if (value instanceof HopDong) {
                    HopDong hd = (HopDong) value;
                    setText("HD#" + hd.getId() + " - " + hd.getSoPhong() + " - " + hd.getTenKhach());
                }
                return this;
            }
        });
    }

    private void tinhTongTien() {
        try {
            double dienCu     = Double.parseDouble(txtDienCu.getText().trim());
            double dienMoi    = Double.parseDouble(txtDienMoi.getText().trim());
            double donGiaDien = Double.parseDouble(txtDonGiaDien.getText().trim());
            double nuocCu     = Double.parseDouble(txtNuocCu.getText().trim());
            double nuocMoi    = Double.parseDouble(txtNuocMoi.getText().trim());
            double donGiaNuoc = Double.parseDouble(txtDonGiaNuoc.getText().trim());
            double tienPhong  = Double.parseDouble(txtTienPhong.getText().trim().replace(",", ""));

            double tienDien  = (dienMoi - dienCu) * donGiaDien;
            double tienNuoc  = (nuocMoi - nuocCu) * donGiaNuoc;
            double tong      = tienPhong + tienDien + tienNuoc;
            lblTongTien.setText(fmt.format(tong) + " d");
        } catch (NumberFormatException ex) {
            showMsg("Vui long nhap dung so!", "Loi", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void taoHoaDon() {
        try {
            if (cboHopDong.getSelectedItem() == null)
                throw new IllegalArgumentException("Khong co hop dong nao dang hoat dong!");
            HopDong hd = (HopDong) cboHopDong.getSelectedItem();

            HoaDon h = new HoaDon();
            h.setIdHopDong(hd.getId());
            h.setThang(Integer.parseInt(txtThang.getText().trim()));
            h.setNam(Integer.parseInt(txtNam.getText().trim()));
            h.setChiSoDienCu(Integer.parseInt(txtDienCu.getText().trim()));
            h.setChiSoDienMoi(Integer.parseInt(txtDienMoi.getText().trim()));
            h.setDonGiaDien(Double.parseDouble(txtDonGiaDien.getText().trim()));
            h.setChiSoNuocCu(Integer.parseInt(txtNuocCu.getText().trim()));
            h.setChiSoNuocMoi(Integer.parseInt(txtNuocMoi.getText().trim()));
            h.setDonGiaNuoc(Double.parseDouble(txtDonGiaNuoc.getText().trim()));
            h.setTienPhong(Double.parseDouble(txtTienPhong.getText().trim().replace(",", "")));

            if (bll.taoHoaDon(h)) {
                showMsg("Tao hoa don thanh cong!\nTong tien: " + fmt.format(h.getTongTien()) + " d",
                        "OK", JOptionPane.INFORMATION_MESSAGE);
                clearForm(); loadData();
            } else showMsg("Tao hoa don that bai!", "Loi", JOptionPane.ERROR_MESSAGE);

        } catch (NumberFormatException ex) {
            showMsg("Vui long nhap dung dinh dang so!", "Loi", JOptionPane.WARNING_MESSAGE);
        } catch (IllegalArgumentException ex) {
            showMsg(ex.getMessage(), "Loi", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void thanhToan() {
        if (selectedId < 0) { showMsg("Chon hoa don can thanh toan!", "Chu y", JOptionPane.WARNING_MESSAGE); return; }
        int c = JOptionPane.showConfirmDialog(this, "Xac nhan thanh toan hoa don #" + selectedId + "?", "Xac nhan", JOptionPane.YES_NO_OPTION);
        if (c == JOptionPane.YES_OPTION) {
            if (bll.thanhToanHoaDon(selectedId)) {
                showMsg("Thanh toan thanh cong!", "OK", JOptionPane.INFORMATION_MESSAGE);
                selectedId = -1; loadData();
            } else showMsg("Thao tac that bai!", "Loi", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void xoaHoaDon() {
        if (selectedId < 0) { showMsg("Chon hoa don can xoa!", "Chu y", JOptionPane.WARNING_MESSAGE); return; }
        int c = JOptionPane.showConfirmDialog(this, "Xoa hoa don #" + selectedId + "?", "Xac nhan", JOptionPane.YES_NO_OPTION);
        if (c == JOptionPane.YES_OPTION) {
            if (bll.xoaHoaDon(selectedId)) {
                showMsg("Xoa thanh cong!", "OK", JOptionPane.INFORMATION_MESSAGE);
                selectedId = -1; loadData();
            } else showMsg("Xoa that bai!", "Loi", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void clearForm() {
        selectedId = -1;
        Calendar cal = Calendar.getInstance();
        txtThang.setText(String.valueOf(cal.get(Calendar.MONTH) + 1));
        txtNam.setText(String.valueOf(cal.get(Calendar.YEAR)));
        txtDienCu.setText("0"); txtDienMoi.setText("0");
        txtNuocCu.setText("0"); txtNuocMoi.setText("0");
        txtDonGiaDien.setText("3500"); txtDonGiaNuoc.setText("15000");
        txtTienPhong.setText("0");
        lblTongTien.setText("0 d");
        table.clearSelection();
    }

    private void addFormRow(JPanel p, GridBagConstraints gbc, int row, String label, JComponent field) {
        gbc.gridx = 0; gbc.gridy = row; gbc.gridwidth = 1; gbc.weightx = 0;
        p.add(new JLabel(label), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0;
        p.add(field, gbc);
    }

    private void showMsg(String msg, String title, int type) {
        JOptionPane.showMessageDialog(this, msg, title, type);
    }
}