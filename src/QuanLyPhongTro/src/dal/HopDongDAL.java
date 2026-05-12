package QuanLyPhongTro.src.dal;

import QuanLyPhongTro.src.model.HopDong;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class HopDongDAL {

    private Connection conn;

    public HopDongDAL() {
        this.conn = DBConnection.getConnection();
    }

    public List<HopDong> getAll() {
        List<HopDong> list = new ArrayList<>();
        String sql = "SELECT hd.*, pt.so_phong, kt.ho_ten " +
                     "FROM hop_dong hd " +
                     "JOIN phong_tro pt ON hd.id_phong = pt.id " +
                     "JOIN khach_thue kt ON hd.id_khach = kt.id " +
                     "ORDER BY hd.id DESC";
        try (Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) list.add(mapRow(rs));
        } catch (SQLException e) {
            System.err.println("[HopDongDAL] getAll: " + e.getMessage());
        }
        return list;
    }

    public List<HopDong> getDangThue() {
        List<HopDong> list = new ArrayList<>();
        String sql = "SELECT hd.*, pt.so_phong, kt.ho_ten " +
                     "FROM hop_dong hd " +
                     "JOIN phong_tro pt ON hd.id_phong = pt.id " +
                     "JOIN khach_thue kt ON hd.id_khach = kt.id " +
                     "WHERE hd.trang_thai = 'Đang thuê' ORDER BY hd.id DESC";
        try (Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) list.add(mapRow(rs));
        } catch (SQLException e) {
            System.err.println("[HopDongDAL] getDangThue: " + e.getMessage());
        }
        return list;
    }

    public HopDong getById(int id) {
        String sql = "SELECT hd.*, pt.so_phong, kt.ho_ten " +
                     "FROM hop_dong hd " +
                     "JOIN phong_tro pt ON hd.id_phong = pt.id " +
                     "JOIN khach_thue kt ON hd.id_khach = kt.id " +
                     "WHERE hd.id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return mapRow(rs);
        } catch (SQLException e) {
            System.err.println("[HopDongDAL] getById: " + e.getMessage());
        }
        return null;
    }

    public boolean isPhongDangThue(int idPhong) {
        String sql = "SELECT COUNT(*) FROM hop_dong WHERE id_phong = ? AND trang_thai = 'Đang thuê'";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idPhong);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return rs.getInt(1) > 0;
        } catch (SQLException e) {
            System.err.println("[HopDongDAL] isPhongDangThue: " + e.getMessage());
        }
        return false;
    }

    public boolean insert(HopDong hd) {
        String sql = "INSERT INTO hop_dong (id_phong, id_khach, ngay_bat_dau, ngay_ket_thuc, tien_coc, trang_thai) VALUES (?,?,?,?,?,?)";
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, hd.getIdPhong());
            ps.setInt(2, hd.getIdKhach());
            ps.setDate(3, new java.sql.Date(hd.getNgayBatDau().getTime()));
            ps.setDate(4, hd.getNgayKetThuc() != null ? new java.sql.Date(hd.getNgayKetThuc().getTime()) : null);
            ps.setDouble(5, hd.getTienCoc());
            ps.setString(6, hd.getTrangThai());
            int rows = ps.executeUpdate();
            if (rows > 0) {
                ResultSet keys = ps.getGeneratedKeys();
                if (keys.next()) hd.setId(keys.getInt(1));
            }
            return rows > 0;
        } catch (SQLException e) {
            System.err.println("[HopDongDAL] insert: " + e.getMessage());
            return false;
        }
    }

    public boolean ketThucHopDong(int id, Date ngayKetThuc) {
        String sql = "UPDATE hop_dong SET trang_thai = 'Đã kết thúc', ngay_ket_thuc = ? WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setDate(1, ngayKetThuc);
            ps.setInt(2, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("[HopDongDAL] ketThucHopDong: " + e.getMessage());
            return false;
        }
    }

    public boolean delete(int id) {
        String sql = "DELETE FROM hop_dong WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("[HopDongDAL] delete: " + e.getMessage());
            return false;
        }
    }

    private HopDong mapRow(ResultSet rs) throws SQLException {
        HopDong hd = new HopDong(
            rs.getInt("id"),
            rs.getInt("id_phong"),
            rs.getInt("id_khach"),
            rs.getDate("ngay_bat_dau"),
            rs.getDate("ngay_ket_thuc"),
            rs.getDouble("tien_coc"),
            rs.getString("trang_thai")
        );
        try { hd.setSoPhong(rs.getString("so_phong")); } catch (SQLException ignored) {}
        try { hd.setTenKhach(rs.getString("ho_ten")); }  catch (SQLException ignored) {}
        return hd;
    }
}
