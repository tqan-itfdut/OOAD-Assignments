package QuanLyPhongTro.src.bll;

import QuanLyPhongTro.src.dal.PhongTroDAL;
import QuanLyPhongTro.src.model.PhongTro;

import java.util.List;

public class PhongTroBLL {

    private PhongTroDAL dal = new PhongTroDAL();

    public List<PhongTro> getAllPhong() {
        return dal.getAll();
    }

    public List<PhongTro> searchPhong(String keyword) {
        return dal.search(keyword);
    }

    public List<PhongTro> getPhongTrong() {
        return dal.getByTrangThai("Trống");
    }

    public PhongTro getPhongById(int id) {
        return dal.getById(id);
    }

    public boolean themPhong(PhongTro p) {
        if (!validate(p)) return false;
        return dal.insert(p);
    }

    public boolean suaPhong(PhongTro p) {
        if (!validate(p)) return false;
        return dal.update(p);
    }

    public boolean xoaPhong(int id) {
        return dal.delete(id);
    }

    public int soPhongTrong() {
        return dal.countByTrangThai("Trống");
    }

    public int soPhongDaThue() {
        return dal.countByTrangThai("Đã thuê");
    }

    private boolean validate(PhongTro p) {
        if (p.getSoPhong() == null || p.getSoPhong().trim().isEmpty())
            throw new IllegalArgumentException("Số phòng không được để trống!");
        if (p.getGiaThueTrongThang() <= 0)
            throw new IllegalArgumentException("Giá thuê phải lớn hơn 0!");
        return true;
    }
}
