package com.clothingstore.dao;

import com.clothingstore.entity.DiscountCode;
import com.clothingstore.util.DbConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class DiscountCodeDAO {

    private DiscountCode mapDiscountCode(ResultSet rs) throws SQLException {
        DiscountCode code = new DiscountCode();
        code.setId(rs.getInt("id"));
        code.setCode(rs.getString("code"));
        code.setDescription(rs.getString("description"));
        code.setDiscountValue(rs.getDouble("discount_value"));
        code.setDiscountType(rs.getString("discount_type"));
        code.setMaxUses(rs.getInt("max_uses"));
        code.setUsesCount(rs.getInt("uses_count"));
        code.setStartDate(rs.getDate("start_date"));
        code.setEndDate(rs.getDate("end_date"));
        code.setStatus(rs.getString("status"));
        code.setCreatedAt(rs.getTimestamp("created_at"));
        return code;
    }

    public DiscountCode getByCode(String code) {
        String sql = "SELECT * FROM discount_codes WHERE code = ? AND status = 'ACTIVE'";
        try (Connection conn = DbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, code);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapDiscountCode(rs);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public boolean incrementUseCount(String code) {
        String sql = "UPDATE discount_codes SET uses_count = uses_count + 1 WHERE code = ? AND uses_count < max_uses";
        try (Connection conn = DbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, code);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public List<DiscountCode> getAll() {
        List<DiscountCode> list = new ArrayList<>();
        String sql = "SELECT * FROM discount_codes ORDER BY created_at DESC";
        try (Connection conn = DbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapDiscountCode(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public boolean insert(DiscountCode dc) {
        String sql = "INSERT INTO discount_codes (code, description, discount_value, discount_type, max_uses, start_date, end_date, status) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, dc.getCode());
            ps.setString(2, dc.getDescription());
            ps.setDouble(3, dc.getDiscountValue());
            ps.setString(4, dc.getDiscountType());
            ps.setInt(5, dc.getMaxUses());
            ps.setDate(6, dc.getStartDate());
            ps.setDate(7, dc.getEndDate());
            ps.setString(8, dc.getStatus());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean update(DiscountCode dc) {
        String sql = "UPDATE discount_codes SET description = ?, discount_value = ?, discount_type = ?, max_uses = ?, start_date = ?, end_date = ?, status = ? WHERE id = ?";
        try (Connection conn = DbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, dc.getDescription());
            ps.setDouble(2, dc.getDiscountValue());
            ps.setString(3, dc.getDiscountType());
            ps.setInt(4, dc.getMaxUses());
            ps.setDate(5, dc.getStartDate());
            ps.setDate(6, dc.getEndDate());
            ps.setString(7, dc.getStatus());
            ps.setInt(8, dc.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean delete(int id) {
        String sql = "DELETE FROM discount_codes WHERE id = ?";
        try (Connection conn = DbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }
}
