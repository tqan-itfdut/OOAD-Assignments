package QuanLyPhongTro.src.bll;

import QuanLyPhongTro.src.dal.HoaDonDAL;
import QuanLyPhongTro.src.model.HoaDon;

import java.util.List;

public class HoaDonBLL {

    private HoaDonDAL dal = new HoaDonDAL();

    public List<HoaDon> getAllHoaDon() {
        return dal.getAll();
    }

    public List<HoaDon> getByHopDong(int idHopDong) {
        return dal.getByHopDong(idHopDong);
    }

    public boolean taoHoaDon(HoaDon h) {
        validate(h);
        if (dal.isExist(h.getIdHopDong(), h.getThang(), h.getNam()))
            throw new IllegalArgumentException("Hóa đơn tháng " + h.getThang() + "/" + h.getNam() + " đã tồn tại!");

        h.tinhTongTien();
        h.setTrangThai("Chưa thanh toán");
        return dal.insert(h);
    }

    public boolean thanhToanHoaDon(int id) {
        return dal.thanhToan(id);
    }

    public boolean xoaHoaDon(int id) {
        return dal.delete(id);
    }

    public double getDoanhThuNam(int nam) {
        return dal.getTongDoanhThu(nam);
    }

    private void validate(HoaDon h) {
        if (h.getIdHopDong() <= 0)
            throw new IllegalArgumentException("Chưa chọn hợp đồng!");
        if (h.getThang() < 1 || h.getThang() > 12)
            throw new IllegalArgumentException("Tháng không hợp lệ (1-12)!");
        if (h.getNam() < 2000)
            throw new IllegalArgumentException("Năm không hợp lệ!");
        if (h.getChiSoDienMoi() < h.getChiSoDienCu())
            throw new IllegalArgumentException("Chỉ số điện mới phải >= chỉ số cũ!");
        if (h.getChiSoNuocMoi() < h.getChiSoNuocCu())
            throw new IllegalArgumentException("Chỉ số nước mới phải >= chỉ số cũ!");
    }
}
