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
import com.mycompany.aplikasiklinik.model.entity.MedicalRecord;
import com.mycompany.aplikasiklinik.model.entity.MedicalRecordHistory;

/**
 * DAO (Data Access Object) untuk entitas MedicalRecord.
 */
public class MedicalRecordDAO {

    /**
     * Menyimpan rekam medis baru dan mengembalikan ID-nya.
     */
    public int addMedicalRecord(MedicalRecord mr) {
        try (Connection conn = DatabaseConnection.getConnection()) {
            return addMedicalRecord(conn, mr);
        } catch (SQLException e) {
            throw new DataAccessException("Gagal menyimpan rekam medis: " + e.getMessage(), e);
        }
    }

    /**
     * Versi transaksional: memakai koneksi yang diberikan pemanggil.
     */
    public int addMedicalRecord(Connection conn, MedicalRecord mr) throws SQLException {
        String sql = "INSERT INTO medical_records (appointment_id, symptoms, diagnosis, treatment, consultation_fee) "
                + "VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setInt(1, mr.getAppointmentId());
            stmt.setString(2, mr.getSymptoms());
            stmt.setString(3, mr.getDiagnosis());
            stmt.setString(4, mr.getTreatment());
            stmt.setDouble(5, mr.getConsultationFee());

            stmt.executeUpdate();
            try (ResultSet rs = stmt.getGeneratedKeys()) {
                return rs.next() ? rs.getInt(1) : -1;
            }
        }
    }

    /**
     * Mengambil riwayat lengkap rekam medis untuk panel admin.
     */
    public List<MedicalRecordHistory> getAllHistory() {
        List<MedicalRecordHistory> list = new ArrayList<>();
        String sql = "SELECT mr.id, a.date, p.name AS patient_name, u.full_name AS doctor_name, "
                + "ms.name AS poli_name, mr.diagnosis, mr.treatment "
                + "FROM medical_records mr "
                + "JOIN appointments a ON mr.appointment_id = a.id "
                + "JOIN patients p ON a.patient_id = p.id "
                + "JOIN users u ON a.doctor_id = u.id "
                + "LEFT JOIN medical_specialties ms ON u.medical_specialty_id = ms.id "
                + "ORDER BY a.date DESC, mr.id DESC";

        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                list.add(new MedicalRecordHistory(
                        rs.getInt("id"),
                        rs.getDate("date").toLocalDate(),
                        rs.getString("patient_name"),
                        rs.getString("doctor_name"),
                        rs.getString("poli_name") != null ? rs.getString("poli_name") : "Umum",
                        rs.getString("diagnosis"),
                        rs.getString("treatment")
                ));
            }
        } catch (SQLException e) {
            throw new DataAccessException("Gagal mengambil riwayat rekam medis: " + e.getMessage(), e);
        }
        return list;
    }

    /**
     * Mengambil daftar obat dalam format teks berdasarkan ID rekam medis.
     */
    public String getPrescriptionDetails(int medicalRecordId) {
        StringBuilder sb = new StringBuilder();
        String sql = "SELECT m.name, pi.quantity, pi.instructions "
                + "FROM prescription_items pi "
                + "JOIN medications m ON pi.medication_id = m.id "
                + "WHERE pi.medical_record_id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, medicalRecordId);
            try (ResultSet rs = ps.executeQuery()) {
                int count = 1;
                while (rs.next()) {
                    sb.append(count++).append(". ")
                            .append(rs.getString("name")).append(" (")
                            .append(rs.getInt("quantity")).append(") - ")
                            .append(rs.getString("instructions")).append("\n");
                }
            }
        } catch (SQLException e) {
            throw new DataAccessException("Gagal mengambil detail resep: " + e.getMessage(), e);
        }

        return sb.length() == 0 ? "- Tidak ada resep obat -" : sb.toString();
    }

    /**
     * Mengambil daftar layanan tambahan dalam format teks berdasarkan ID appointment.
     */
    public String getServiceDetails(int appointmentId) {
        StringBuilder sb = new StringBuilder();
        String sql = "SELECT sf.name, aps.quantity "
                + "FROM appointment_services aps "
                + "JOIN service_fees sf ON aps.service_fee_id = sf.id "
                + "WHERE aps.appointment_id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, appointmentId);
            try (ResultSet rs = ps.executeQuery()) {
                int count = 1;
                while (rs.next()) {
                    sb.append(count++).append(". ")
                            .append(rs.getString("name")).append(" (")
                            .append(rs.getInt("quantity")).append("x)\n");
                }
            }
        } catch (SQLException e) {
            throw new DataAccessException("Gagal mengambil detail layanan: " + e.getMessage(), e);
        }

        return sb.length() == 0 ? "- Tidak ada layanan tambahan -" : sb.toString();
    }

    /**
     * Mengambil data tanda vital pasien pada saat appointment.
     */
    public String getPatientVitals(int appointmentId) {
        String sql = "SELECT weight, height, blood_pressure FROM appointments WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, appointmentId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return "Berat: " + rs.getDouble("weight") + " kg, Tinggi: "
                            + rs.getDouble("height") + " cm, Tensi: " + rs.getString("blood_pressure");
                }
            }
        } catch (SQLException e) {
            throw new DataAccessException("Gagal mengambil data vital: " + e.getMessage(), e);
        }
        return "Data vital tidak ditemukan";
    }

    /**
     * Mengambil ID appointment berdasarkan ID rekam medis.
     */
    public int getAppointmentIdByMedicalRecord(int medicalRecordId) {
        String sql = "SELECT appointment_id FROM medical_records WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, medicalRecordId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("appointment_id");
                }
            }
        } catch (SQLException e) {
            throw new DataAccessException("Gagal mengambil ID antrean dari rekam medis: " + e.getMessage(), e);
        }
        return -1;
    }
}
