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
import com.mycompany.aplikasiklinik.model.entity.PrescriptionItem;

/**
 * DAO (Data Access Object) untuk entitas PrescriptionItem.
 */
public class PrescriptionItemDAO {

    /**
     * Menyimpan satu item resep ke dalam database.
     */
    public boolean addPrescriptionItem(PrescriptionItem item) {
        try (Connection conn = DatabaseConnection.getConnection()) {
            return addPrescriptionItem(conn, item);
        } catch (SQLException e) {
            throw new DataAccessException("Gagal menyimpan item resep: " + e.getMessage(), e);
        }
    }

    /**
     * Versi transaksional: memakai koneksi yang diberikan pemanggil.
     */
    public boolean addPrescriptionItem(Connection conn, PrescriptionItem item) throws SQLException {
        String sql = "INSERT INTO prescription_items (medical_record_id, medication_id, quantity, "
                + "price_at_time, instructions, status) VALUES (?, ?, ?, ?, ?, ?)";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, item.getMedicalRecordId());
            stmt.setInt(2, item.getMedicationId());
            stmt.setInt(3, item.getQuantity());
            stmt.setDouble(4, item.getPriceAtTime());
            stmt.setString(5, item.getInstructions());
            stmt.setString(6, item.getStatus());
            return stmt.executeUpdate() > 0;
        }
    }

    /**
     * Mengambil semua item resep yang statusnya PENDING.
     */
    public List<PrescriptionItem> getPendingPrescriptions() {
        List<PrescriptionItem> list = new ArrayList<>();
        String sql = "SELECT * FROM prescription_items WHERE status = 'PENDING' ORDER BY medical_record_id ASC";
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                list.add(mapItem(rs));
            }
        } catch (SQLException e) {
            throw new DataAccessException("Gagal mengambil resep pending: " + e.getMessage(), e);
        }
        return list;
    }

    /**
     * Memperbarui status satu item resep berdasarkan ID-nya.
     */
    public boolean updateStatus(int id, String newStatus) {
        try (Connection conn = DatabaseConnection.getConnection()) {
            return updateStatus(conn, id, newStatus);
        } catch (SQLException e) {
            throw new DataAccessException("Gagal memperbarui status resep: " + e.getMessage(), e);
        }
    }

    /**
     * Versi transaksional: memakai koneksi yang diberikan pemanggil.
     */
    public boolean updateStatus(Connection conn, int id, String newStatus) throws SQLException {
        String sql = "UPDATE prescription_items SET status = ? WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, newStatus);
            ps.setInt(2, id);
            return ps.executeUpdate() > 0;
        }
    }

    /**
     * Memperbarui status semua item resep yang terkait dengan satu rekam medis.
     */
    public boolean updateStatusByMedicalRecordId(int medicalRecordId, String newStatus) {
        String sql = "UPDATE prescription_items SET status = ? WHERE medical_record_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, newStatus);
            ps.setInt(2, medicalRecordId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DataAccessException("Gagal memperbarui status resep: " + e.getMessage(), e);
        }
    }

    /**
     * Mengambil semua item resep yang terkait dengan satu rekam medis.
     */
    public List<PrescriptionItem> getPrescriptionItemsByMedicalRecordId(int medicalRecordId) {
        List<PrescriptionItem> list = new ArrayList<>();
        String sql = "SELECT * FROM prescription_items WHERE medical_record_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, medicalRecordId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapItem(rs));
                }
            }
        } catch (SQLException e) {
            throw new DataAccessException("Gagal mengambil item resep: " + e.getMessage(), e);
        }
        return list;
    }

    /**
     * Mengambil ID appointment berdasarkan ID rekam medis.
     */
    public int getAppointmentIdByMedicalRecordId(int medicalRecordId) {
        try (Connection conn = DatabaseConnection.getConnection()) {
            return getAppointmentIdByMedicalRecordId(conn, medicalRecordId);
        } catch (SQLException e) {
            throw new DataAccessException("Gagal mengambil ID antrean dari rekam medis: " + e.getMessage(), e);
        }
    }

    /**
     * Versi transaksional: memakai koneksi yang diberikan pemanggil.
     */
    public int getAppointmentIdByMedicalRecordId(Connection conn, int medicalRecordId) throws SQLException {
        String sql = "SELECT appointment_id FROM medical_records WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, medicalRecordId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("appointment_id");
                }
            }
        }
        return -1;
    }

    private PrescriptionItem mapItem(ResultSet rs) throws SQLException {
        PrescriptionItem item = new PrescriptionItem();
        item.setId(rs.getInt("id"));
        item.setMedicalRecordId(rs.getInt("medical_record_id"));
        item.setMedicationId(rs.getInt("medication_id"));
        item.setQuantity(rs.getInt("quantity"));
        item.setPriceAtTime(rs.getDouble("price_at_time"));
        item.setInstructions(rs.getString("instructions"));
        item.setStatus(rs.getString("status"));
        return item;
    }
}
