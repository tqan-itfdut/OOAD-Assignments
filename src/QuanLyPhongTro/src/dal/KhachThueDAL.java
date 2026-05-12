package QuanLyPhongTro.src.dal;

import QuanLyPhongTro.src.model.KhachThue;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class KhachThueDAL {

    private Connection conn;

    public KhachThueDAL() {
        this.conn = DBConnection.getConnection();
    }

    public List<KhachThue> getAll() {
        List<KhachThue> list = new ArrayList<>();
        String sql = "SELECT * FROM khach_thue ORDER BY ho_ten";
        try (Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) list.add(mapRow(rs));
        } catch (SQLException e) {
            System.err.println("[KhachThueDAL] getAll: " + e.getMessage());
        }
        return list;
    }

    public List<KhachThue> search(String keyword) {
        List<KhachThue> list = new ArrayList<>();
        String sql = "SELECT * FROM khach_thue WHERE ho_ten LIKE ? OR cmnd LIKE ? OR so_dien_thoai LIKE ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            String kw = "%" + keyword + "%";
            ps.setString(1, kw); ps.setString(2, kw); ps.setString(3, kw);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(mapRow(rs));
        } catch (SQLException e) {
            System.err.println("[KhachThueDAL] search: " + e.getMessage());
        }
        return list;
    }

    public KhachThue getById(int id) {
        String sql = "SELECT * FROM khach_thue WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return mapRow(rs);
        } catch (SQLException e) {
            System.err.println("[KhachThueDAL] getById: " + e.getMessage());
        }
        return null;
    }

    public boolean insert(KhachThue k) {
        String sql = "INSERT INTO khach_thue (ho_ten, cmnd, ngay_sinh, gioi_tinh, so_dien_thoai, dia_chi) VALUES (?,?,?,?,?,?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, k.getHoTen());
            ps.setString(2, k.getCmnd());
            ps.setDate(3, k.getNgaySinh() != null ? new java.sql.Date(k.getNgaySinh().getTime()) : null);
            ps.setString(4, k.getGioiTinh());
            ps.setString(5, k.getSoDienThoai());
            ps.setString(6, k.getDiaChi());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("[KhachThueDAL] insert: " + e.getMessage());
            return false;
        }
    }

    public boolean update(KhachThue k) {
        String sql = "UPDATE khach_thue SET ho_ten=?, cmnd=?, ngay_sinh=?, gioi_tinh=?, so_dien_thoai=?, dia_chi=? WHERE id=?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, k.getHoTen());
            ps.setString(2, k.getCmnd());
            ps.setDate(3, k.getNgaySinh() != null ? new java.sql.Date(k.getNgaySinh().getTime()) : null);
            ps.setString(4, k.getGioiTinh());
            ps.setString(5, k.getSoDienThoai());
            ps.setString(6, k.getDiaChi());
            ps.setInt(7, k.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("[KhachThueDAL] update: " + e.getMessage());
            return false;
        }
    }

    public boolean delete(int id) {
        String sql = "DELETE FROM khach_thue WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("[KhachThueDAL] delete: " + e.getMessage());
            return false;
        }
    }

    private KhachThue mapRow(ResultSet rs) throws SQLException {
        return new KhachThue(
            rs.getInt("id"),
            rs.getString("ho_ten"),
            rs.getString("cmnd"),
            rs.getDate("ngay_sinh"),
            rs.getString("gioi_tinh"),
            rs.getString("so_dien_thoai"),
            rs.getString("dia_chi")
        );
    }
}
