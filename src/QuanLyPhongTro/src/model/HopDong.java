package QuanLyPhongTro.src.model;

import java.util.Date;

public class HopDong {
    private int id;
    private int idPhong;
    private int idKhach;
    private Date ngayBatDau;
    private Date ngayKetThuc;
    private double tienCoc;
    private String trangThai;

    private String soPhong;
    private String tenKhach;

    public HopDong() {}

    public HopDong(int id, int idPhong, int idKhach, Date ngayBatDau,
                   Date ngayKetThuc, double tienCoc, String trangThai) {
        this.id = id;
        this.idPhong = idPhong;
        this.idKhach = idKhach;
        this.ngayBatDau = ngayBatDau;
        this.ngayKetThuc = ngayKetThuc;
        this.tienCoc = tienCoc;
        this.trangThai = trangThai;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getIdPhong() { return idPhong; }
    public void setIdPhong(int idPhong) { this.idPhong = idPhong; }

    public int getIdKhach() { return idKhach; }
    public void setIdKhach(int idKhach) { this.idKhach = idKhach; }

    public Date getNgayBatDau() { return ngayBatDau; }
    public void setNgayBatDau(Date ngayBatDau) { this.ngayBatDau = ngayBatDau; }

    public Date getNgayKetThuc() { return ngayKetThuc; }
    public void setNgayKetThuc(Date ngayKetThuc) { this.ngayKetThuc = ngayKetThuc; }

    public double getTienCoc() { return tienCoc; }
    public void setTienCoc(double tienCoc) { this.tienCoc = tienCoc; }

    public String getTrangThai() { return trangThai; }
    public void setTrangThai(String trangThai) { this.trangThai = trangThai; }

    public String getSoPhong() { return soPhong; }
    public void setSoPhong(String soPhong) { this.soPhong = soPhong; }

    public String getTenKhach() { return tenKhach; }
    public void setTenKhach(String tenKhach) { this.tenKhach = tenKhach; }
}
