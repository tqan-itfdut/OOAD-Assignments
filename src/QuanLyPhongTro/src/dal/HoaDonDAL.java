package QuanLyPhongTro.src.dal;

import QuanLyPhongTro.src.model.HoaDon;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class HoaDonDAL {

    private Connection conn;

    public HoaDonDAL() {
        this.conn = DBConnection.getConnection();
    }

    public List<HoaDon> getAll() {
        List<HoaDon> list = new ArrayList<>();
        String sql = "SELECT hdon.*, pt.so_phong, kt.ho_ten " +
                     "FROM hoa_don hdon " +
                     "JOIN hop_dong hd ON hdon.id_hop_dong = hd.id " +
                     "JOIN phong_tro pt ON hd.id_phong = pt.id " +
                     "JOIN khach_thue kt ON hd.id_khach = kt.id " +
                     "ORDER BY hdon.nam DESC, hdon.thang DESC";
        try (Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) list.add(mapRow(rs));
        } catch (SQLException e) {
            System.err.println("[HoaDonDAL] getAll: " + e.getMessage());
        }
        return list;
    }

    public List<HoaDon> getByHopDong(int idHopDong) {
        List<HoaDon> list = new ArrayList<>();
        String sql = "SELECT hdon.*, pt.so_phong, kt.ho_ten " +
                     "FROM hoa_don hdon " +
                     "JOIN hop_dong hd ON hdon.id_hop_dong = hd.id " +
                     "JOIN phong_tro pt ON hd.id_phong = pt.id " +
                     "JOIN khach_thue kt ON hd.id_khach = kt.id " +
                     "WHERE hdon.id_hop_dong = ? ORDER BY hdon.nam DESC, hdon.thang DESC";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idHopDong);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(mapRow(rs));
        } catch (SQLException e) {
            System.err.println("[HoaDonDAL] getByHopDong: " + e.getMessage());
        }
        return list;
    }

    public boolean isExist(int idHopDong, int thang, int nam) {
        String sql = "SELECT COUNT(*) FROM hoa_don WHERE id_hop_dong=? AND thang=? AND nam=?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idHopDong); ps.setInt(2, thang); ps.setInt(3, nam);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return rs.getInt(1) > 0;
        } catch (SQLException e) {
            System.err.println("[HoaDonDAL] isExist: " + e.getMessage());
        }
        return false;
    }

    public boolean insert(HoaDon h) {
        String sql = "INSERT INTO hoa_don (id_hop_dong, thang, nam, chi_so_dien_cu, chi_so_dien_moi, " +
                     "chi_so_nuoc_cu, chi_so_nuoc_moi, don_gia_dien, don_gia_nuoc, tien_phong, tong_tien, ngay_tao, trang_thai) " +
                     "VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, h.getIdHopDong());
            ps.setInt(2, h.getThang());
            ps.setInt(3, h.getNam());
            ps.setInt(4, h.getChiSoDienCu());
            ps.setInt(5, h.getChiSoDienMoi());
            ps.setInt(6, h.getChiSoNuocCu());
            ps.setInt(7, h.getChiSoNuocMoi());
            ps.setDouble(8, h.getDonGiaDien());
            ps.setDouble(9, h.getDonGiaNuoc());
            ps.setDouble(10, h.getTienPhong());
            ps.setDouble(11, h.getTongTien());
            ps.setDate(12, new java.sql.Date(System.currentTimeMillis()));
            ps.setString(13, h.getTrangThai());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("[HoaDonDAL] insert: " + e.getMessage());
            return false;
        }
    }

    public boolean thanhToan(int id) {
        String sql = "UPDATE hoa_don SET trang_thai = 'Đã thanh toán' WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("[HoaDonDAL] thanhToan: " + e.getMessage());
            return false;
        }
    }

    public boolean delete(int id) {
        String sql = "DELETE FROM hoa_don WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("[HoaDonDAL] delete: " + e.getMessage());
            return false;
        }
    }

    public double getTongDoanhThu(int nam) {
        String sql = "SELECT SUM(tong_tien) FROM hoa_don WHERE nam = ? AND trang_thai = 'Đã thanh toán'";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, nam);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return rs.getDouble(1);
        } catch (SQLException e) {
            System.err.println("[HoaDonDAL] getTongDoanhThu: " + e.getMessage());
        }
        return 0;
    }

    private HoaDon mapRow(ResultSet rs) throws SQLException {
        HoaDon h = new HoaDon();
        h.setId(rs.getInt("id"));
        h.setIdHopDong(rs.getInt("id_hop_dong"));
        h.setThang(rs.getInt("thang"));
        h.setNam(rs.getInt("nam"));
        h.setChiSoDienCu(rs.getInt("chi_so_dien_cu"));
        h.setChiSoDienMoi(rs.getInt("chi_so_dien_moi"));
        h.setChiSoNuocCu(rs.getInt("chi_so_nuoc_cu"));
        h.setChiSoNuocMoi(rs.getInt("chi_so_nuoc_moi"));
        h.setDonGiaDien(rs.getDouble("don_gia_dien"));
        h.setDonGiaNuoc(rs.getDouble("don_gia_nuoc"));
        h.setTienPhong(rs.getDouble("tien_phong"));
        h.setTongTien(rs.getDouble("tong_tien"));
        h.setNgayTao(rs.getDate("ngay_tao"));
        h.setTrangThai(rs.getString("trang_thai"));
        try { h.setSoPhong(rs.getString("so_phong")); }   catch (SQLException ignored) {}
        try { h.setTenKhach(rs.getString("ho_ten")); }    catch (SQLException ignored) {}
        return h;
    }
}
