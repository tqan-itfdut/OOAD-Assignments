package QuanLyPhongTro.src.gui;

import QuanLyPhongTro.src.bll.PhongTroBLL;
import QuanLyPhongTro.src.model.PhongTro;

import javax.swing.*;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;

public class PhongTroPanel extends JPanel {

    private MainFrame mainFrame;
    private PhongTroBLL bll = new PhongTroBLL();

    private JTable table;
    private DefaultTableModel tableModel;
    private final String[] COLUMNS = {"ID", "So Phong", "Loai Phong", "Gia Thue (VND)", "Dien Tich (m2)", "Trang Thai", "Mo Ta"};

    private JTextField txtSoPhong, txtGiaThue, txtDienTich, txtMoTa;
    private JComboBox<String> cboLoaiPhong, cboTrangThai;
    private JTextField txtSearch;

    private JButton btnThem, btnSua, btnXoa, btnLamMoi, btnSearch;

    private int selectedId = -1;

    public PhongTroPanel(MainFrame mainFrame) {
        this.mainFrame = mainFrame;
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
        searchPanel.add(new JLabel("Tu khoa:"));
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
        scroll.setBorder(new TitledBorder("Danh Sach Phong"));

        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(new TitledBorder("Thong Tin Phong"));
        form.setPreferredSize(new Dimension(280, 0));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 6, 4, 6);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill   = GridBagConstraints.HORIZONTAL;

        txtSoPhong   = new JTextField(15);
        txtGiaThue   = new JTextField(15);
        txtDienTich  = new JTextField(15);
        txtMoTa      = new JTextField(15);
        cboLoaiPhong = new JComboBox<>(new String[]{"Phong thuong", "Phong cao cap", "Can ho mini", "Phong VIP"});
        cboTrangThai = new JComboBox<>(new String[]{"Trong", "Da thue"});

        int row = 0;
        addFormRow(form, gbc, row++, "So Phong *:", txtSoPhong);
        addFormRow(form, gbc, row++, "Loai Phong:", cboLoaiPhong);
        addFormRow(form, gbc, row++, "Gia Thue *:", txtGiaThue);
        addFormRow(form, gbc, row++, "Dien Tich:", txtDienTich);
        addFormRow(form, gbc, row++, "Trang Thai:", cboTrangThai);
        addFormRow(form, gbc, row++, "Mo Ta:", txtMoTa);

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

        btnThem.addActionListener(e -> themPhong());
        btnSua.addActionListener(e  -> suaPhong());
        btnXoa.addActionListener(e  -> xoaPhong());
        btnLamMoi.addActionListener(e -> { clearForm(); loadData(); });
        btnSearch.addActionListener(e -> searchPhong());
        txtSearch.addKeyListener(new KeyAdapter() {
            @Override public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ENTER) searchPhong();
            }
        });
        btnShowAll.addActionListener(e -> { txtSearch.setText(""); loadData(); });
        table.addMouseListener(new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent e) { selectRow(); }
        });
    }

    public void loadData() {
        fillTable(bll.getAllPhong());
        if (mainFrame != null) mainFrame.updateStats();
    }

    private void fillTable(List<PhongTro> list) {
        tableModel.setRowCount(0);
        NumberFormat fmt = NumberFormat.getNumberInstance(new Locale("vi", "VN"));
        for (PhongTro p : list) {
            tableModel.addRow(new Object[]{
                    p.getId(), p.getSoPhong(), p.getLoaiPhong(),
                    fmt.format(p.getGiaThueTrongThang()) + " d",
                    p.getDienTich() + " m2",
                    p.getTrangThai(), p.getMoTa()
            });
        }
    }

    private void selectRow() {
        int row = table.getSelectedRow();
        if (row < 0) return;
        selectedId = (int) tableModel.getValueAt(row, 0);
        PhongTro p = bll.getPhongById(selectedId);
        if (p == null) return;
        txtSoPhong.setText(p.getSoPhong());
        cboLoaiPhong.setSelectedItem(p.getLoaiPhong());
        txtGiaThue.setText(String.valueOf(p.getGiaThueTrongThang()));
        txtDienTich.setText(String.valueOf(p.getDienTich()));
        cboTrangThai.setSelectedItem(p.getTrangThai());
        txtMoTa.setText(p.getMoTa());
    }

    private void themPhong() {
        try {
            PhongTro p = getFormData();
            if (bll.themPhong(p)) {
                showMsg("Them phong thanh cong!", "OK", JOptionPane.INFORMATION_MESSAGE);
                clearForm(); loadData();
            } else showMsg("Them phong that bai!", "Loi", JOptionPane.ERROR_MESSAGE);
        } catch (Exception ex) {
            showMsg(ex.getMessage(), "Loi", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void suaPhong() {
        if (selectedId < 0) { showMsg("Chon phong can sua!", "Chu y", JOptionPane.WARNING_MESSAGE); return; }
        try {
            PhongTro p = getFormData();
            p.setId(selectedId);
            if (bll.suaPhong(p)) {
                showMsg("Cap nhat thanh cong!", "OK", JOptionPane.INFORMATION_MESSAGE);
                clearForm(); loadData();
            } else showMsg("Cap nhat that bai!", "Loi", JOptionPane.ERROR_MESSAGE);
        } catch (Exception ex) {
            showMsg(ex.getMessage(), "Loi", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void xoaPhong() {
        if (selectedId < 0) { showMsg("Chon phong can xoa!", "Chu y", JOptionPane.WARNING_MESSAGE); return; }
        int c = JOptionPane.showConfirmDialog(this, "Xoa phong nay?", "Xac nhan", JOptionPane.YES_NO_OPTION);
        if (c == JOptionPane.YES_OPTION) {
            if (bll.xoaPhong(selectedId)) {
                showMsg("Xoa thanh cong!", "OK", JOptionPane.INFORMATION_MESSAGE);
                clearForm(); loadData();
            } else showMsg("Xoa that bai! Phong co the dang lien ket hop dong.", "Loi", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void searchPhong() {
        String kw = txtSearch.getText().trim();
        fillTable(kw.isEmpty() ? bll.getAllPhong() : bll.searchPhong(kw));
    }

    private PhongTro getFormData() {
        PhongTro p = new PhongTro();
        p.setSoPhong(txtSoPhong.getText().trim());
        p.setLoaiPhong(cboLoaiPhong.getSelectedItem().toString());
        p.setGiaThueTrongThang(Double.parseDouble(txtGiaThue.getText().trim().replace(",", "")));
        p.setDienTich(txtDienTich.getText().trim().isEmpty() ? 0 : Double.parseDouble(txtDienTich.getText().trim()));
        p.setTrangThai(cboTrangThai.getSelectedItem().toString());
        p.setMoTa(txtMoTa.getText().trim());
        return p;
    }

    private void clearForm() {
        selectedId = -1;
        txtSoPhong.setText(""); txtGiaThue.setText("");
        txtDienTich.setText(""); txtMoTa.setText("");
        cboLoaiPhong.setSelectedIndex(0);
        cboTrangThai.setSelectedIndex(0);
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