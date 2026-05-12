package QuanLyPhongTro.src.bll;

import QuanLyPhongTro.src.dal.KhachThueDAL;
import QuanLyPhongTro.src.model.KhachThue;

import java.util.List;

public class KhachThueBLL {

    private KhachThueDAL dal = new KhachThueDAL();

    public List<KhachThue> getAllKhach() {
        return dal.getAll();
    }

    public List<KhachThue> searchKhach(String keyword) {
        return dal.search(keyword);
    }

    public KhachThue getKhachById(int id) {
        return dal.getById(id);
    }

    public boolean themKhach(KhachThue k) {
        validate(k);
        return dal.insert(k);
    }

    public boolean suaKhach(KhachThue k) {
        validate(k);
        return dal.update(k);
    }

    public boolean xoaKhach(int id) {
        return dal.delete(id);
    }

    private void validate(KhachThue k) {
        if (k.getHoTen() == null || k.getHoTen().trim().isEmpty())
            throw new IllegalArgumentException("Họ tên không được để trống!");
        if (k.getCmnd() != null && !k.getCmnd().trim().isEmpty()) {
            if (!k.getCmnd().matches("\\d{9}|\\d{12}"))
                throw new IllegalArgumentException("CMND/CCCD phải có 9 hoặc 12 chữ số!");
        }
        if (k.getSoDienThoai() != null && !k.getSoDienThoai().trim().isEmpty()) {
            if (!k.getSoDienThoai().matches("0\\d{9}"))
                throw new IllegalArgumentException("Số điện thoại không hợp lệ (VD: 0901234567)!");
        }
    }
}
