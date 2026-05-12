package QuanLyPhongTro.src.bll;

import QuanLyPhongTro.src.dal.HopDongDAL;
import QuanLyPhongTro.src.dal.PhongTroDAL;
import QuanLyPhongTro.src.model.HopDong;

import java.sql.Date;
import java.util.List;

public class HopDongBLL {

    private HopDongDAL dal       = new HopDongDAL();
    private PhongTroDAL phongDAL = new PhongTroDAL();

    public List<HopDong> getAllHopDong() {
        return dal.getAll();
    }

    public List<HopDong> getHopDongDangThue() {
        return dal.getDangThue();
    }

    public HopDong getById(int id) {
        return dal.getById(id);
    }

    public boolean taoHopDong(HopDong hd) {
        if (hd.getIdPhong() <= 0)
            throw new IllegalArgumentException("Chưa chọn phòng!");
        if (hd.getIdKhach() <= 0)
            throw new IllegalArgumentException("Chưa chọn khách thuê!");
        if (hd.getNgayBatDau() == null)
            throw new IllegalArgumentException("Ngày bắt đầu không được để trống!");
        if (dal.isPhongDangThue(hd.getIdPhong()))
            throw new IllegalArgumentException("Phòng này đang có người thuê!");

        hd.setTrangThai("Đang thuê");
        boolean ok = dal.insert(hd);
        if (ok) phongDAL.updateTrangThai(hd.getIdPhong(), "Đã thuê");
        return ok;
    }

    public boolean ketThucHopDong(int hopDongId, int phongId) {
        Date hom_nay = new Date(System.currentTimeMillis());
        boolean ok = dal.ketThucHopDong(hopDongId, hom_nay);
        if (ok) phongDAL.updateTrangThai(phongId, "Trống");
        return ok;
    }

    public boolean xoaHopDong(int id) {
        return dal.delete(id);
    }
}
