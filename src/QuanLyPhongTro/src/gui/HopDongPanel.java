package QuanLyPhongTro.src.gui;

import QuanLyPhongTro.src.bll.HopDongBLL;
import QuanLyPhongTro.src.bll.KhachThueBLL;
import QuanLyPhongTro.src.bll.PhongTroBLL;
import QuanLyPhongTro.src.model.HopDong;
import QuanLyPhongTro.src.model.KhachThue;
import QuanLyPhongTro.src.model.PhongTro;

import javax.swing.*;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.text.NumberFormat;
import java.text.SimpleDateFormat;
import java.util.List;
import java.util.Locale;

public class HopDongPanel extends JPanel {

    private MainFrame    mainFrame;
    private HopDongBLL   bll       = new HopDongBLL();
    private PhongTroBLL  phongBLL  = new PhongTroBLL();
    private KhachThueBLL khachBLL  = new KhachThueBLL();

    private JTable table;
    private DefaultTableModel tableModel;
    private final String[] COLUMNS = {"ID", "Phong", "Khach Thue", "Ngay Bat Dau", "Ngay KT", "Tien Coc", "Trang Thai"};

    private JComboBox<PhongTro>  cboPhong;
    private JComboBox<KhachThue> cboKhach;
    private JTextField txtNgayBatDau, txtTienCoc;
    private JCheckBox  chkDangThue;
    private JButton    btnTao, btnKetThuc, btnXoa, btnLamMoi;

    private int selectedId      = -1;
    private int selectedPhongId = -1;
    private SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy");
    private NumberFormat fmt     = NumberFormat.getNumberInstance(new Locale("vi", "VN"));

    public HopDongPanel(MainFrame mainFrame) {
        this.mainFrame = mainFrame;
        setLayout(new BorderLayout(5, 5));
        initComponents();
        loadData();
    }

    private void initComponents() {
        JPanel filterPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        filterPanel.setBorder(new TitledBorder("Loc"));
        chkDangThue = new JCheckBox("Chi hien thi dang thue", false);
        filterPanel.add(chkDangThue);

        tableModel = new DefaultTableModel(COLUMNS, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        table = new JTable(tableModel);
        table.setRowHeight(20);
        table.getColumnModel().getColumn(0).setMaxWidth(40);
        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(new TitledBorder("Danh Sach Hop Dong"));

        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(new TitledBorder("Tao Hop Dong Moi"));
        form.setPreferredSize(new Dimension(280, 0));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 6, 4, 6);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill   = GridBagConstraints.HORIZONTAL;

        cboPhong      = new JComboBox<>();
        cboKhach      = new JComboBox<>();
        txtNgayBatDau = new JTextField(sdf.format(new java.util.Date()), 15);
        txtTienCoc    = new JTextField("0", 15);

        loadCombos();

        int row = 0;
        addFormRow(form, gbc, row++, "Phong *:",        cboPhong);
        addFormRow(form, gbc, row++, "Khach Thue *:",   cboKhach);
        addFormRow(form, gbc, row++, "Ngay Bat Dau *:", txtNgayBatDau);
        addFormRow(form, gbc, row++, "Tien Coc (d):",   txtTienCoc);

        JPanel btnPanel = new JPanel(new GridLayout(2, 2, 4, 4));
        btnTao     = new JButton("Tao HD");
        btnKetThuc = new JButton("Ket Thuc");
        btnXoa     = new JButton("Xoa");
        btnLamMoi  = new JButton("Lam Moi");
        btnPanel.add(btnTao);    btnPanel.add(btnKetThuc);
        btnPanel.add(btnXoa);    btnPanel.add(btnLamMoi);

        gbc.gridx = 0; gbc.gridy = row; gbc.gridwidth = 2;
        form.add(btnPanel, gbc);

        gbc.gridy = ++row;
        form.add(new JLabel("<html><i>* Chon hang de ket thuc/xoa hop dong</i></html>"), gbc);

        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.add(filterPanel, BorderLayout.NORTH);
        topPanel.add(scroll, BorderLayout.CENTER);

        add(topPanel, BorderLayout.CENTER);
        add(form, BorderLayout.EAST);

        btnTao.addActionListener(e     -> taoHopDong());
        btnKetThuc.addActionListener(e -> ketThucHopDong());
        btnXoa.addActionListener(e     -> xoaHopDong());
        btnLamMoi.addActionListener(e  -> { clearForm(); loadData(); loadCombos(); });
        chkDangThue.addActionListener(e -> loadData());
        table.addMouseListener(new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent e) { selectRow(); }
        });
    }

    public void loadData() {
        tableModel.setRowCount(0);
        List<HopDong> list = chkDangThue.isSelected()
                ? bll.getHopDongDangThue()
                : bll.getAllHopDong();
        for (HopDong hd : list) {
            tableModel.addRow(new Object[]{
                    hd.getId(),
                    hd.getSoPhong(),
                    hd.getTenKhach(),
                    hd.getNgayBatDau() != null ? sdf.format(hd.getNgayBatDau()) : "",
                    hd.getNgayKetThuc() != null ? sdf.format(hd.getNgayKetThuc()) : "-",
                    fmt.format(hd.getTienCoc()) + " d",
                    hd.getTrangThai()
            });
        }
    }

    private void loadCombos() {
        cboPhong.removeAllItems();
        for (PhongTro p : phongBLL.getPhongTrong()) cboPhong.addItem(p);
        cboKhach.removeAllItems();
        for (KhachThue k : khachBLL.getAllKhach()) cboKhach.addItem(k);
    }

    private void selectRow() {
        int row = table.getSelectedRow();
        if (row < 0) return;
        selectedId = (int) tableModel.getValueAt(row, 0);
        HopDong hd = bll.getById(selectedId);
        if (hd != null) selectedPhongId = hd.getIdPhong();
    }

    private void taoHopDong() {
        try {
            if (cboPhong.getSelectedItem() == null)
                throw new IllegalArgumentException("Khong co phong trong nao!");
            if (cboKhach.getSelectedItem() == null)
                throw new IllegalArgumentException("Khong co khach thue nao!");

            PhongTro  p = (PhongTro)  cboPhong.getSelectedItem();
            KhachThue k = (KhachThue) cboKhach.getSelectedItem();

            HopDong hd = new HopDong();
            hd.setIdPhong(p.getId());
            hd.setIdKhach(k.getId());
            hd.setNgayBatDau(sdf.parse(txtNgayBatDau.getText().trim()));
            hd.setTienCoc(Double.parseDouble(txtTienCoc.getText().trim().replace(",", "")));

            if (bll.taoHopDong(hd)) {
                showMsg("Tao hop dong thanh cong!", "OK", JOptionPane.INFORMATION_MESSAGE);
                clearForm(); loadData(); loadCombos();
                if (mainFrame != null) { mainFrame.updateStats(); mainFrame.refreshPhongTro(); }
            } else showMsg("Tao hop dong that bai!", "Loi", JOptionPane.ERROR_MESSAGE);

        } catch (java.text.ParseException e) {
            showMsg("Ngay khong dung dinh dang dd/MM/yyyy!", "Loi", JOptionPane.WARNING_MESSAGE);
        } catch (NumberFormatException e) {
            showMsg("Tien coc phai la so!", "Loi", JOptionPane.WARNING_MESSAGE);
        } catch (IllegalArgumentException e) {
            showMsg(e.getMessage(), "Loi", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void ketThucHopDong() {
        if (selectedId < 0) { showMsg("Chon hop dong can ket thuc!", "Chu y", JOptionPane.WARNING_MESSAGE); return; }
        int c = JOptionPane.showConfirmDialog(this,
                "Xac nhan ket thuc hop dong #" + selectedId + "?\nPhong se ve trang thai Trong.",
                "Xac nhan", JOptionPane.YES_NO_OPTION);
        if (c == JOptionPane.YES_OPTION) {
            if (bll.ketThucHopDong(selectedId, selectedPhongId)) {
                showMsg("Ket thuc hop dong thanh cong!", "OK", JOptionPane.INFORMATION_MESSAGE);
                clearForm(); loadData(); loadCombos();
                if (mainFrame != null) { mainFrame.updateStats(); mainFrame.refreshPhongTro(); }
            } else showMsg("Thao tac that bai!", "Loi", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void xoaHopDong() {
        if (selectedId < 0) { showMsg("Chon hop dong can xoa!", "Chu y", JOptionPane.WARNING_MESSAGE); return; }
        int c = JOptionPane.showConfirmDialog(this, "Xoa hop dong #" + selectedId + "?", "Xac nhan", JOptionPane.YES_NO_OPTION);
        if (c == JOptionPane.YES_OPTION) {
            if (bll.xoaHopDong(selectedId)) {
                showMsg("Xoa thanh cong!", "OK", JOptionPane.INFORMATION_MESSAGE);
                clearForm(); loadData();
            } else showMsg("Xoa that bai! Co the co hoa don lien ket.", "Loi", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void clearForm() {
        selectedId = -1; selectedPhongId = -1;
        txtNgayBatDau.setText(sdf.format(new java.util.Date()));
        txtTienCoc.setText("0");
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