package model;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object (DAO) untuk operasi CRUD pada tabel tachievement.
 * Dirancang tanpa mengasumsikan adanya Primary Key dan tanpa tabel tambahan.
 * Menyediakan fallback in-memory sementara jika MySQL belum aktif saat pengujian UI.
 */
public class AchievementDAO {
    /** Pengelola koneksi database */
    private final DatabaseConnection db;
    /** Penyimpanan sementara di RAM jika koneksi MySQL gagal */
    private final List<Achievement> fallbackMemory = new ArrayList<>();
    /** Penanda apakah aplikasi sedang berjalan pada mode offline (fallback) */
    private boolean offlineFallback = false;

    public AchievementDAO() {
        this.db = new DatabaseConnection();
    }

    public boolean isOfflineFallback() {
        return offlineFallback;
    }

    /**
     * Mengambil seluruh data dari tabel tachievement yang diurutkan dari skor tertinggi.
     */
    public List<Achievement> getAllAchievements() {
        List<Achievement> list = new ArrayList<>();
        String sql = "SELECT username, destroyer, fire, achievement FROM tachievement ORDER BY achievement DESC";
        try (Connection conn = db.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            offlineFallback = false;
            while (rs.next()) {
                list.add(new Achievement(
                        rs.getString("username"),
                        rs.getInt("destroyer"),
                        rs.getInt("fire"),
                        rs.getInt("achievement")
                ));
            }
            return list;
        } catch (SQLException e) {
            offlineFallback = true;
            System.err.println("[DB Warning] Gagal konek ke MySQL (" + e.getMessage() + "). Menggunakan mode fallback memori.");
            return new ArrayList<>(fallbackMemory);
        }
    }

    /**
     * Mencari data pemain berdasarkan username (karena tabel tachievement tanpa Primary Key).
     */
    public Achievement findByUsername(String username) {
        String sql = "SELECT username, destroyer, fire, achievement FROM tachievement WHERE username = ? LIMIT 1";
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                offlineFallback = false;
                if (rs.next()) {
                    return new Achievement(
                            rs.getString("username"),
                            rs.getInt("destroyer"),
                            rs.getInt("fire"),
                            rs.getInt("achievement")
                    );
                }
            }
            return null;
        } catch (SQLException e) {
            offlineFallback = true;
            for (Achievement a : fallbackMemory) {
                if (a.getUsername().equalsIgnoreCase(username)) {
                    return a;
                }
            }
            return null;
        }
    }

    /**
     * Menyimpan baris pemain baru ke tabel tachievement saat tombol Play diklik.
     */
    public void insert(Achievement a) {
        String sql = "INSERT INTO tachievement (username, destroyer, fire, achievement) VALUES (?, ?, ?, ?)";
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, a.getUsername());
            ps.setInt(2, a.getDestroyer());
            ps.setInt(3, a.getFire());
            ps.setInt(4, a.getAchievement());
            ps.executeUpdate();
            offlineFallback = false;
        } catch (SQLException e) {
            offlineFallback = true;
            fallbackMemory.add(a);
        }
    }

    /**
     * Memperbarui akumulasi destroyer, fire, dan achievement pemain setelah bermain.
     */
    public void update(Achievement a) {
        String sql = "UPDATE tachievement SET destroyer = ?, fire = ?, achievement = ? WHERE username = ?";
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, a.getDestroyer());
            ps.setInt(2, a.getFire());
            ps.setInt(3, a.getAchievement());
            ps.setString(4, a.getUsername());
            ps.executeUpdate();
            offlineFallback = false;
        } catch (SQLException e) {
            offlineFallback = true;
            for (Achievement item : fallbackMemory) {
                if (item.getUsername().equals(a.getUsername())) {
                    item.setDestroyer(a.getDestroyer());
                    item.setFire(a.getFire());
                    item.setAchievement(a.getAchievement());
                    return;
                }
            }
            fallbackMemory.add(a);
        }
    }
}
