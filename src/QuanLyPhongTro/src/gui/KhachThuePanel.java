package QuanLyPhongTro.src.gui;

import QuanLyPhongTro.src.bll.KhachThueBLL;
import QuanLyPhongTro.src.model.KhachThue;

import javax.swing.*;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.List;

public class KhachThuePanel extends JPanel {

    private KhachThueBLL bll = new KhachThueBLL();

    private JTable table;
    private DefaultTableModel tableModel;
    private final String[] COLUMNS = {"ID", "Ho Ten", "CMND/CCCD", "Ngay Sinh", "Gioi Tinh", "SDT", "Dia Chi"};

    private JTextField txtHoTen, txtCmnd, txtNgaySinh, txtSdt, txtDiaChi, txtSearch;
    private JComboBox<String> cboGioiTinh;
    private JButton btnThem, btnSua, btnXoa, btnLamMoi, btnSearch;

    private int selectedId = -1;
    private SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy");

    public KhachThuePanel() {
        setLayout(new BorderLayout(5, 5));
        initComponents();
        loadData();
    }

    private void initComponents() {
        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        searchPanel.setBorder(new TitledBorder("Tim Kiem"));
        txtSearch = new JTextField(20);
        btnSearch = new JButton("Tim");
        JButton btnShowAll = new JButton("Tat Ca");
        searchPanel.add(new JLabel("Tu khoa (Ten/CMND/SDT):"));
        searchPanel.add(txtSearch);
        searchPanel.add(btnSearch);
        searchPanel.add(btnShowAll);

        tableModel = new DefaultTableModel(COLUMNS, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        table = new JTable(tableModel);
        table.setRowHeight(20);
        table.getColumnModel().getColumn(0).setMaxWidth(40);
        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(new TitledBorder("Danh Sach Khach Thue"));

        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(new TitledBorder("Thong Tin Khach Thue"));
        form.setPreferredSize(new Dimension(280, 0));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 6, 4, 6);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill   = GridBagConstraints.HORIZONTAL;

        txtHoTen    = new JTextField(15);
        txtCmnd     = new JTextField(15);
        txtNgaySinh = new JTextField(15);
        txtNgaySinh.setToolTipText("Dinh dang: dd/MM/yyyy");
        txtSdt      = new JTextField(15);
        txtDiaChi   = new JTextField(15);
        cboGioiTinh = new JComboBox<>(new String[]{"Nam", "Nu", "Khac"});

        int row = 0;
        addFormRow(form, gbc, row++, "Ho Ten *:",    txtHoTen);
        addFormRow(form, gbc, row++, "CMND/CCCD:",   txtCmnd);
        addFormRow(form, gbc, row++, "Ngay Sinh:",   txtNgaySinh);
        addFormRow(form, gbc, row++, "Gioi Tinh:",   cboGioiTinh);
        addFormRow(form, gbc, row++, "So DT:",       txtSdt);
        addFormRow(form, gbc, row++, "Dia Chi:",     txtDiaChi);

        JPanel btnPanel = new JPanel(new GridLayout(2, 2, 4, 4));
        btnThem   = new JButton("Them");
        btnSua    = new JButton("Sua");
        btnXoa    = new JButton("Xoa");
        btnLamMoi = new JButton("Lam Moi");
        btnPanel.add(btnThem); btnPanel.add(btnSua);
        btnPanel.add(btnXoa);  btnPanel.add(btnLamMoi);

        gbc.gridx = 0; gbc.gridy = row; gbc.gridwidth = 2;
        form.add(btnPanel, gbc);

        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.add(searchPanel, BorderLayout.NORTH);
        topPanel.add(scroll, BorderLayout.CENTER);

        add(topPanel, BorderLayout.CENTER);
        add(form, BorderLayout.EAST);

        btnThem.addActionListener(e   -> themKhach());
        btnSua.addActionListener(e    -> suaKhach());
        btnXoa.addActionListener(e    -> xoaKhach());
        btnLamMoi.addActionListener(e -> { clearForm(); loadData(); });
        btnSearch.addActionListener(e -> searchKhach());
        btnShowAll.addActionListener(e -> { txtSearch.setText(""); loadData(); });
        txtSearch.addKeyListener(new KeyAdapter() {
            @Override public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ENTER) searchKhach();
            }
        });
        table.addMouseListener(new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent e) { selectRow(); }
        });
    }

    public void loadData() {
        fillTable(bll.getAllKhach());
    }

    private void fillTable(List<KhachThue> list) {
        tableModel.setRowCount(0);
        for (KhachThue k : list) {
            tableModel.addRow(new Object[]{
                    k.getId(), k.getHoTen(), k.getCmnd(),
                    k.getNgaySinh() != null ? sdf.format(k.getNgaySinh()) : "",
                    k.getGioiTinh(), k.getSoDienThoai(), k.getDiaChi()
            });
        }
    }

    private void selectRow() {
        int row = table.getSelectedRow();
        if (row < 0) return;
        selectedId = (int) tableModel.getValueAt(row, 0);
        KhachThue k = bll.getKhachById(selectedId);
        if (k == null) return;
        txtHoTen.setText(k.getHoTen());
        txtCmnd.setText(k.getCmnd());
        txtNgaySinh.setText(k.getNgaySinh() != null ? sdf.format(k.getNgaySinh()) : "");
        cboGioiTinh.setSelectedItem(k.getGioiTinh());
        txtSdt.setText(k.getSoDienThoai());
        txtDiaChi.setText(k.getDiaChi());
    }

    private void themKhach() {
        try {
            KhachThue k = getFormData();
            if (bll.themKhach(k)) {
                showMsg("Them khach thanh cong!", "OK", JOptionPane.INFORMATION_MESSAGE);
                clearForm(); loadData();
            } else showMsg("Them that bai!", "Loi", JOptionPane.ERROR_MESSAGE);
        } catch (Exception ex) {
            showMsg(ex.getMessage(), "Loi", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void suaKhach() {
        if (selectedId < 0) { showMsg("Chon khach can sua!", "Chu y", JOptionPane.WARNING_MESSAGE); return; }
        try {
            KhachThue k = getFormData();
            k.setId(selectedId);
            if (bll.suaKhach(k)) {
                showMsg("Cap nhat thanh cong!", "OK", JOptionPane.INFORMATION_MESSAGE);
                clearForm(); loadData();
            } else showMsg("Cap nhat that bai!", "Loi", JOptionPane.ERROR_MESSAGE);
        } catch (Exception ex) {
            showMsg(ex.getMessage(), "Loi", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void xoaKhach() {
        if (selectedId < 0) { showMsg("Chon khach can xoa!", "Chu y", JOptionPane.WARNING_MESSAGE); return; }
        int c = JOptionPane.showConfirmDialog(this, "Xoa khach thue nay?", "Xac nhan", JOptionPane.YES_NO_OPTION);
        if (c == JOptionPane.YES_OPTION) {
            if (bll.xoaKhach(selectedId)) {
                showMsg("Xoa thanh cong!", "OK", JOptionPane.INFORMATION_MESSAGE);
                clearForm(); loadData();
            } else showMsg("Xoa that bai! Khach co the dang co hop dong.", "Loi", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void searchKhach() {
        String kw = txtSearch.getText().trim();
        fillTable(kw.isEmpty() ? bll.getAllKhach() : bll.searchKhach(kw));
    }

    private KhachThue getFormData() throws ParseException {
        KhachThue k = new KhachThue();
        k.setHoTen(txtHoTen.getText().trim());
        k.setCmnd(txtCmnd.getText().trim());
        String ns = txtNgaySinh.getText().trim();
        k.setNgaySinh(ns.isEmpty() ? null : sdf.parse(ns));
        k.setGioiTinh(cboGioiTinh.getSelectedItem().toString());
        k.setSoDienThoai(txtSdt.getText().trim());
        k.setDiaChi(txtDiaChi.getText().trim());
        return k;
    }

    private void clearForm() {
        selectedId = -1;
        txtHoTen.setText(""); txtCmnd.setText(""); txtNgaySinh.setText("");
        txtSdt.setText(""); txtDiaChi.setText("");
        cboGioiTinh.setSelectedIndex(0);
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