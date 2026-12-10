package com.mycompany.aplikasiklinik.model.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import com.mycompany.aplikasiklinik.model.db.DataAccessException;
import com.mycompany.aplikasiklinik.model.db.DatabaseConnection;
import com.mycompany.aplikasiklinik.model.entity.Medication;

/**
 * DAO (Data Access Object) untuk entitas Medication.
 */
public class MedicationDAO {

    /**
     * Menambahkan obat baru ke dalam database.
     */
    public boolean addMedication(Medication med) {
        String sql = "INSERT INTO medications (name, category, stock_quantity, price) VALUES (?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, med.getName());
            stmt.setString(2, med.getCategory());
            stmt.setInt(3, med.getStockQuantity());
            stmt.setDouble(4, med.getPrice());
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DataAccessException("Gagal menambahkan obat: " + e.getMessage(), e);
        }
    }

    /**
     * Memperbarui data obat yang sudah ada.
     */
    public boolean updateMedication(Medication med) {
        String sql = "UPDATE medications SET name = ?, category = ?, stock_quantity = ?, price = ? WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, med.getName());
            stmt.setString(2, med.getCategory());
            stmt.setInt(3, med.getStockQuantity());
            stmt.setDouble(4, med.getPrice());
            stmt.setInt(5, med.getId());
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DataAccessException("Gagal memperbarui obat: " + e.getMessage(), e);
        }
    }

    /**
     * Menghapus obat dari database berdasarkan ID-nya.
     */
    public boolean deleteMedication(int id) {
        String sql = "DELETE FROM medications WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DataAccessException("Gagal menghapus obat: " + e.getMessage(), e);
        }
    }

    /**
     * Mengambil semua obat dari database.
     */
    public List<Medication> getAllMedications() {
        List<Medication> medications = new ArrayList<>();
        String sql = "SELECT id, name, category, stock_quantity, price FROM medications ORDER BY name ASC";

        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                medications.add(mapMedication(rs));
            }
        } catch (SQLException e) {
            throw new DataAccessException("Gagal mengambil daftar obat: " + e.getMessage(), e);
        }
        return medications;
    }

    /**
     * Mengurangi stok obat saat resep diproses.
     * Update bersifat atomik: stok tidak akan menjadi negatif.
     */
    public boolean updateStock(int medicationId, int quantityToDeduct) {
        try (Connection conn = DatabaseConnection.getConnection()) {
            return updateStock(conn, medicationId, quantityToDeduct);
        } catch (SQLException e) {
            throw new DataAccessException("Gagal memperbarui stok obat: " + e.getMessage(), e);
        }
    }

    /**
     * Versi transaksional: memakai koneksi yang diberikan pemanggil.
     */
    public boolean updateStock(Connection conn, int medicationId, int quantityToDeduct) throws SQLException {
        String sql = "UPDATE medications SET stock_quantity = stock_quantity - ? "
                + "WHERE id = ? AND stock_quantity >= ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, quantityToDeduct);
            ps.setInt(2, medicationId);
            ps.setInt(3, quantityToDeduct);
            return ps.executeUpdate() > 0;
        }
    }

    /**
     * Mengambil data obat berdasarkan ID-nya.
     */
    public Medication getMedicationById(int id) {
        String sql = "SELECT id, name, category, stock_quantity, price FROM medications WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);
            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next() ? mapMedication(rs) : null;
            }
        } catch (SQLException e) {
            throw new DataAccessException("Gagal mengambil obat ID " + id + ": " + e.getMessage(), e);
        }
    }

    private Medication mapMedication(ResultSet rs) throws SQLException {
        return new Medication(
                rs.getInt("id"),
                rs.getString("name"),
                rs.getString("category"),
                rs.getInt("stock_quantity"),
                rs.getDouble("price")
        );
    }
}
