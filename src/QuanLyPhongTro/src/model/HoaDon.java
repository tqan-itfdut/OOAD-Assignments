package QuanLyPhongTro.src.model;

import java.util.Date;

public class HoaDon {
    private int id;
    private int idHopDong;
    private int thang;
    private int nam;
    private int chiSoDienCu;
    private int chiSoDienMoi;
    private int chiSoNuocCu;
    private int chiSoNuocMoi;
    private double donGiaDien;
    private double donGiaNuoc;
    private double tienPhong;
    private double tongTien;
    private Date ngayTao;
    private String trangThai;

    private String soPhong;
    private String tenKhach;

    public HoaDon() {
        this.donGiaDien  = 3500;
        this.donGiaNuoc  = 15000;
    }

    public void tinhTongTien() {
        double tienDien  = (chiSoDienMoi - chiSoDienCu) * donGiaDien;
        double tienNuoc  = (chiSoNuocMoi - chiSoNuocCu) * donGiaNuoc;
        this.tongTien    = tienPhong + tienDien + tienNuoc;
    }

    public double getTienDien()  { return (chiSoDienMoi - chiSoDienCu) * donGiaDien; }
    public double getTienNuoc()  { return (chiSoNuocMoi - chiSoNuocCu) * donGiaNuoc; }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getIdHopDong() { return idHopDong; }
    public void setIdHopDong(int idHopDong) { this.idHopDong = idHopDong; }

    public int getThang() { return thang; }
    public void setThang(int thang) { this.thang = thang; }

    public int getNam() { return nam; }
    public void setNam(int nam) { this.nam = nam; }

    public int getChiSoDienCu() { return chiSoDienCu; }
    public void setChiSoDienCu(int chiSoDienCu) { this.chiSoDienCu = chiSoDienCu; }

    public int getChiSoDienMoi() { return chiSoDienMoi; }
    public void setChiSoDienMoi(int chiSoDienMoi) { this.chiSoDienMoi = chiSoDienMoi; }

    public int getChiSoNuocCu() { return chiSoNuocCu; }
    public void setChiSoNuocCu(int chiSoNuocCu) { this.chiSoNuocCu = chiSoNuocCu; }

    public int getChiSoNuocMoi() { return chiSoNuocMoi; }
    public void setChiSoNuocMoi(int chiSoNuocMoi) { this.chiSoNuocMoi = chiSoNuocMoi; }

    public double getDonGiaDien() { return donGiaDien; }
    public void setDonGiaDien(double donGiaDien) { this.donGiaDien = donGiaDien; }

    public double getDonGiaNuoc() { return donGiaNuoc; }
    public void setDonGiaNuoc(double donGiaNuoc) { this.donGiaNuoc = donGiaNuoc; }

    public double getTienPhong() { return tienPhong; }
    public void setTienPhong(double tienPhong) { this.tienPhong = tienPhong; }

    public double getTongTien() { return tongTien; }
    public void setTongTien(double tongTien) { this.tongTien = tongTien; }

    public Date getNgayTao() { return ngayTao; }
    public void setNgayTao(Date ngayTao) { this.ngayTao = ngayTao; }

    public String getTrangThai() { return trangThai; }
    public void setTrangThai(String trangThai) { this.trangThai = trangThai; }

    public String getSoPhong() { return soPhong; }
    public void setSoPhong(String soPhong) { this.soPhong = soPhong; }

    public String getTenKhach() { return tenKhach; }
    public void setTenKhach(String tenKhach) { this.tenKhach = tenKhach; }
}
