package com.mycompany.aplikasiklinik.model.dao;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import com.mycompany.aplikasiklinik.model.db.DataAccessException;
import com.mycompany.aplikasiklinik.model.db.DatabaseConnection;
import com.mycompany.aplikasiklinik.model.entity.Appointment;

/**
 * DAO (Data Access Object) untuk entitas Appointment (antrean pasien).
 */
public class AppointmentDAO {

    /**
     * Menambahkan appointment (antrean) baru ke dalam database.
     */
    public boolean addAppointment(Appointment app) {
        try (Connection conn = DatabaseConnection.getConnection()) {
            return addAppointment(conn, app);
        } catch (SQLException e) {
            throw new DataAccessException("Gagal menyimpan antrean: " + e.getMessage(), e);
        }
    }

    /**
     * Versi transaksional: memakai koneksi yang diberikan pemanggil.
     */
    public boolean addAppointment(Connection conn, Appointment app) throws SQLException {
        String sql = "INSERT INTO appointments (patient_id, doctor_id, date, queue_number, weight, height, "
                + "blood_pressure, status, consultation_service_fee_id) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, app.getPatientId());
            stmt.setInt(2, app.getDoctorId());
            stmt.setDate(3, Date.valueOf(app.getDate()));
            stmt.setInt(4, app.getQueueNumber());
            stmt.setDouble(5, app.getWeight());
            stmt.setDouble(6, app.getHeight());
            stmt.setString(7, app.getBloodPressure());
            stmt.setString(8, app.getStatus());
            if (app.getConsultationServiceFeeId() > 0) {
                stmt.setInt(9, app.getConsultationServiceFeeId());
            } else {
                stmt.setNull(9, Types.INTEGER);
            }
            return stmt.executeUpdate() > 0;
        }
    }

    /**
     * Mengambil daftar antrian aktif (WAITING/IN_CONSULTATION) untuk dokter dan tanggal tertentu.
     */
    public List<Appointment> getWaitingListByDoctor(int doctorId, LocalDate date) {
        List<Appointment> list = new ArrayList<>();
        String sql = "SELECT id, patient_id, doctor_id, date, queue_number, weight, height, blood_pressure, status "
                + "FROM appointments WHERE doctor_id = ? AND date = ? "
                + "AND status IN ('WAITING', 'IN_CONSULTATION') ORDER BY queue_number ASC";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, doctorId);
            stmt.setDate(2, Date.valueOf(date));

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    Appointment app = new Appointment(
                            rs.getInt("id"),
                            rs.getInt("patient_id"),
                            rs.getInt("doctor_id"),
                            rs.getDate("date").toLocalDate(),
                            rs.getInt("queue_number"),
                            rs.getDouble("weight"),
                            rs.getDouble("height"),
                            rs.getString("status")
                    );
                    app.setBloodPressure(rs.getString("blood_pressure"));
                    list.add(app);
                }
            }
        } catch (SQLException e) {
            throw new DataAccessException("Gagal mengambil antrean dokter: " + e.getMessage(), e);
        }
        return list;
    }

    /**
     * Menghitung nomor antrian berikutnya untuk dokter pada tanggal tertentu.
     */
    public int getNextQueueNumber(int doctorId, LocalDate date) {
        try (Connection conn = DatabaseConnection.getConnection()) {
            return getNextQueueNumber(conn, doctorId, date);
        } catch (SQLException e) {
            throw new DataAccessException("Gagal menghitung nomor antrean: " + e.getMessage(), e);
        }
    }

    /**
     * Versi transaksional: memakai koneksi yang diberikan pemanggil.
     */
    public int getNextQueueNumber(Connection conn, int doctorId, LocalDate date) throws SQLException {
        String sql = "SELECT MAX(queue_number) AS max_queue FROM appointments WHERE doctor_id = ? AND date = ?";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, doctorId);
            stmt.setDate(2, Date.valueOf(date));
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next() && rs.getObject("max_queue") != null) {
                    return rs.getInt("max_queue") + 1;
                }
                return 1;
            }
        }
    }

    /**
     * Mengambil semua appointment pada tanggal tertentu yang belum selesai.
     */
    public List<Appointment> getAppointmentsByDate(LocalDate date) {
        List<Appointment> list = new ArrayList<>();
        String sql = "SELECT * FROM appointments WHERE date = ? AND status <> 'COMPLETED' ORDER BY queue_number ASC";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setDate(1, Date.valueOf(date));
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    Appointment app = new Appointment();
                    app.setId(rs.getInt("id"));
                    app.setPatientId(rs.getInt("patient_id"));
                    app.setDoctorId(rs.getInt("doctor_id"));
                    app.setDate(rs.getDate("date").toLocalDate());
                    app.setQueueNumber(rs.getInt("queue_number"));
                    app.setWeight(rs.getDouble("weight"));
                    app.setHeight(rs.getDouble("height"));
                    app.setBloodPressure(rs.getString("blood_pressure"));
                    app.setStatus(rs.getString("status"));
                    list.add(app);
                }
            }
        } catch (SQLException e) {
            throw new DataAccessException("Gagal mengambil antrean tanggal " + date + ": " + e.getMessage(), e);
        }
        return list;
    }

    /**
     * Memperbarui status appointment berdasarkan ID-nya.
     */
    public boolean updateStatus(int id, String status) {
        try (Connection conn = DatabaseConnection.getConnection()) {
            return updateStatus(conn, id, status);
        } catch (SQLException e) {
            throw new DataAccessException("Gagal memperbarui status antrean: " + e.getMessage(), e);
        }
    }

    /**
     * Versi transaksional: memakai koneksi yang diberikan pemanggil.
     */
    public boolean updateStatus(Connection conn, int id, String status) throws SQLException {
        String sql = "UPDATE appointments SET status = ? WHERE id = ?";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, status);
            stmt.setInt(2, id);
            return stmt.executeUpdate() > 0;
        }
    }

    /**
     * Mereset status pasien IN_CONSULTATION milik dokter kembali ke WAITING.
     */
    public boolean resetDoctorConsultationStatus(int doctorId) {
        String sql = "UPDATE appointments SET status = 'WAITING' WHERE doctor_id = ? AND status = 'IN_CONSULTATION'";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, doctorId);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DataAccessException("Gagal mereset status konsultasi: " + e.getMessage(), e);
        }
    }

    /**
     * Mengambil appointment berdasarkan ID-nya.
     */
    public Appointment getAppointmentById(int id) {
        String sql = "SELECT id, patient_id, doctor_id, date, queue_number, weight, height, blood_pressure, "
                + "status, consultation_service_fee_id FROM appointments WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    Appointment app = new Appointment();
                    app.setId(rs.getInt("id"));
                    app.setPatientId(rs.getInt("patient_id"));
                    app.setDoctorId(rs.getInt("doctor_id"));
                    app.setDate(rs.getDate("date").toLocalDate());
                    app.setQueueNumber(rs.getInt("queue_number"));
                    app.setWeight(rs.getDouble("weight"));
                    app.setHeight(rs.getDouble("height"));
                    app.setBloodPressure(rs.getString("blood_pressure"));
                    app.setStatus(rs.getString("status"));
                    app.setConsultationServiceFeeId(rs.getInt("consultation_service_fee_id"));
                    return app;
                }
            }
        } catch (SQLException e) {
            throw new DataAccessException("Gagal mengambil antrean ID " + id + ": " + e.getMessage(), e);
        }
        return null;
    }
}
