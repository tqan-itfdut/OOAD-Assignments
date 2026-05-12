package QuanLyPhongTro.src.model;

public class PhongTro {
    private int id;
    private String soPhong;
    private String loaiPhong;
    private double giaThueTrongThang;
    private double dienTich;
    private String trangThai;
    private String moTa;

    public PhongTro() {}

    public PhongTro(int id, String soPhong, String loaiPhong,
                    double giaThueTrongThang, double dienTich,
                    String trangThai, String moTa) {
        this.id = id;
        this.soPhong = soPhong;
        this.loaiPhong = loaiPhong;
        this.giaThueTrongThang = giaThueTrongThang;
        this.dienTich = dienTich;
        this.trangThai = trangThai;
        this.moTa = moTa;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getSoPhong() { return soPhong; }
    public void setSoPhong(String soPhong) { this.soPhong = soPhong; }

    public String getLoaiPhong() { return loaiPhong; }
    public void setLoaiPhong(String loaiPhong) { this.loaiPhong = loaiPhong; }

    public double getGiaThueTrongThang() { return giaThueTrongThang; }
    public void setGiaThueTrongThang(double giaThueTrongThang) {
        this.giaThueTrongThang = giaThueTrongThang;
    }

    public double getDienTich() { return dienTich; }
    public void setDienTich(double dienTich) { this.dienTich = dienTich; }

    public String getTrangThai() { return trangThai; }
    public void setTrangThai(String trangThai) { this.trangThai = trangThai; }

    public String getMoTa() { return moTa; }
    public void setMoTa(String moTa) { this.moTa = moTa; }

    @Override
    public String toString() { return soPhong + " - " + loaiPhong; }
}
