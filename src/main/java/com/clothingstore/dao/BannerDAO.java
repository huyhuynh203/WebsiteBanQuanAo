package com.clothingstore.dao;

import com.clothingstore.entity.Banner;
import com.clothingstore.util.DbConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class BannerDAO {

    public List<Banner> getActiveBanners() {
        List<Banner> list = new ArrayList<>();
        String sql = "SELECT * FROM banners WHERE status = 'ACTIVE' ORDER BY id ASC";
        try (Connection conn = DbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Banner banner = new Banner();
                banner.setId(rs.getInt("id"));
                banner.setTitle(rs.getString("title"));
                banner.setImageUrl(rs.getString("image_url"));
                banner.setLink(rs.getString("link"));
                banner.setStatus(rs.getString("status"));
                banner.setCreatedAt(rs.getTimestamp("created_at"));
                list.add(banner);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public List<Banner> getAll() {
        List<Banner> list = new ArrayList<>();
        String sql = "SELECT * FROM banners ORDER BY id DESC";
        try (Connection conn = DbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Banner banner = new Banner();
                banner.setId(rs.getInt("id"));
                banner.setTitle(rs.getString("title"));
                banner.setImageUrl(rs.getString("image_url"));
                banner.setLink(rs.getString("link"));
                banner.setStatus(rs.getString("status"));
                banner.setCreatedAt(rs.getTimestamp("created_at"));
                list.add(banner);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public boolean insert(Banner banner) {
        String sql = "INSERT INTO banners (title, image_url, link, status) VALUES (?, ?, ?, ?)";
        try (Connection conn = DbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, banner.getTitle());
            ps.setString(2, banner.getImageUrl());
            ps.setString(3, banner.getLink());
            ps.setString(4, banner.getStatus());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean update(Banner banner) {
        String sql = "UPDATE banners SET title = ?, image_url = ?, link = ?, status = ? WHERE id = ?";
        try (Connection conn = DbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, banner.getTitle());
            ps.setString(2, banner.getImageUrl());
            ps.setString(3, banner.getLink());
            ps.setString(4, banner.getStatus());
            ps.setInt(5, banner.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean delete(int id) {
        String sql = "DELETE FROM banners WHERE id = ?";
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
