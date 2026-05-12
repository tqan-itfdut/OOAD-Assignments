package QuanLyPhongTro.src.dal;

import QuanLyPhongTro.src.model.PhongTro;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class PhongTroDAL {

    private Connection conn;

    public PhongTroDAL() {
        this.conn = DBConnection.getConnection();
    }

    public List<PhongTro> getAll() {
        List<PhongTro> list = new ArrayList<>();
        String sql = "SELECT * FROM phong_tro ORDER BY so_phong";
        try (Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        } catch (SQLException e) {
            System.err.println("[PhongTroDAL] getAll: " + e.getMessage());
        }
        return list;
    }

    public List<PhongTro> getByTrangThai(String trangThai) {
        List<PhongTro> list = new ArrayList<>();
        String sql = "SELECT * FROM phong_tro WHERE trang_thai = ? ORDER BY so_phong";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, trangThai);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(mapRow(rs));
        } catch (SQLException e) {
            System.err.println("[PhongTroDAL] getByTrangThai: " + e.getMessage());
        }
        return list;
    }

    public List<PhongTro> search(String keyword) {
        List<PhongTro> list = new ArrayList<>();
        String sql = "SELECT * FROM phong_tro WHERE so_phong LIKE ? OR loai_phong LIKE ? ORDER BY so_phong";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            String kw = "%" + keyword + "%";
            ps.setString(1, kw);
            ps.setString(2, kw);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(mapRow(rs));
        } catch (SQLException e) {
            System.err.println("[PhongTroDAL] search: " + e.getMessage());
        }
        return list;
    }

    public PhongTro getById(int id) {
        String sql = "SELECT * FROM phong_tro WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return mapRow(rs);
        } catch (SQLException e) {
            System.err.println("[PhongTroDAL] getById: " + e.getMessage());
        }
        return null;
    }

    public boolean insert(PhongTro p) {
        String sql = "INSERT INTO phong_tro (so_phong, loai_phong, gia_thue, dien_tich, trang_thai, mo_ta) VALUES (?,?,?,?,?,?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, p.getSoPhong());
            ps.setString(2, p.getLoaiPhong());
            ps.setDouble(3, p.getGiaThueTrongThang());
            ps.setDouble(4, p.getDienTich());
            ps.setString(5, p.getTrangThai());
            ps.setString(6, p.getMoTa());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("[PhongTroDAL] insert: " + e.getMessage());
            return false;
        }
    }

    public boolean update(PhongTro p) {
        String sql = "UPDATE phong_tro SET so_phong=?, loai_phong=?, gia_thue=?, dien_tich=?, trang_thai=?, mo_ta=? WHERE id=?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, p.getSoPhong());
            ps.setString(2, p.getLoaiPhong());
            ps.setDouble(3, p.getGiaThueTrongThang());
            ps.setDouble(4, p.getDienTich());
            ps.setString(5, p.getTrangThai());
            ps.setString(6, p.getMoTa());
            ps.setInt(7, p.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("[PhongTroDAL] update: " + e.getMessage());
            return false;
        }
    }

    public boolean delete(int id) {
        String sql = "DELETE FROM phong_tro WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("[PhongTroDAL] delete: " + e.getMessage());
            return false;
        }
    }

    public boolean updateTrangThai(int id, String trangThai) {
        String sql = "UPDATE phong_tro SET trang_thai = ? WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, trangThai);
            ps.setInt(2, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("[PhongTroDAL] updateTrangThai: " + e.getMessage());
            return false;
        }
    }

    public int countByTrangThai(String trangThai) {
        String sql = "SELECT COUNT(*) FROM phong_tro WHERE trang_thai = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, trangThai);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return rs.getInt(1);
        } catch (SQLException e) {
            System.err.println("[PhongTroDAL] countByTrangThai: " + e.getMessage());
        }
        return 0;
    }

    private PhongTro mapRow(ResultSet rs) throws SQLException {
        return new PhongTro(
            rs.getInt("id"),
            rs.getString("so_phong"),
            rs.getString("loai_phong"),
            rs.getDouble("gia_thue"),
            rs.getDouble("dien_tich"),
            rs.getString("trang_thai"),
            rs.getString("mo_ta")
        );
    }
}
