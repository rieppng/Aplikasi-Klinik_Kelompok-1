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
import com.mycompany.aplikasiklinik.model.entity.Patient;

/**
 * DAO (Data Access Object) untuk entitas Patient.
 */
public class PatientDAO {

    /**
     * Menambahkan pasien baru ke dalam database dan mengembalikan ID-nya.
     *
     * @param p objek Patient yang akan disimpan.
     * @return ID pasien yang baru dibuat, atau 0 jika gagal.
     * @throws DataAccessException jika terjadi kesalahan database.
     */
    public int addPatient(Patient p) {
        try (Connection conn = DatabaseConnection.getConnection()) {
            return addPatient(conn, p);
        } catch (SQLException e) {
            throw new DataAccessException("Gagal menyimpan data pasien: " + e.getMessage(), e);
        }
    }

    /**
     * Versi transaksional: memakai koneksi yang diberikan pemanggil.
     */
    public int addPatient(Connection conn, Patient p) throws SQLException {
        String sql = "INSERT INTO patients (name, nik, birth_date, gender, address, phone_number) "
                + "VALUES (?, ?, ?, ?, ?, ?)";

        try (PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setString(1, p.getName());
            stmt.setString(2, p.getNik());
            stmt.setDate(3, java.sql.Date.valueOf(p.getBirthDate()));
            stmt.setString(4, p.getGender());
            stmt.setString(5, p.getAddress());
            stmt.setString(6, p.getPhoneNumber());

            int affectedRows = stmt.executeUpdate();
            if (affectedRows == 0) {
                return 0;
            }
            try (ResultSet rs = stmt.getGeneratedKeys()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        }
    }

    /**
     * Mengambil data pasien berdasarkan ID-nya.
     */
    public Patient getPatientById(int id) {
        String sql = "SELECT * FROM patients WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);
            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next() ? mapPatient(rs) : null;
            }
        } catch (SQLException e) {
            throw new DataAccessException("Gagal mengambil pasien ID " + id + ": " + e.getMessage(), e);
        }
    }

    /**
     * Mencari pasien berdasarkan NIK.
     */
    public Patient getPatientByNik(String nik) {
        String sql = "SELECT * FROM patients WHERE nik = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, nik);
            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next() ? mapPatient(rs) : null;
            }
        } catch (SQLException e) {
            throw new DataAccessException("Gagal mencari pasien berdasarkan NIK: " + e.getMessage(), e);
        }
    }

    /**
     * Mengambil semua pasien dari database.
     */
    public List<Patient> getAllPatients() {
        String sql = "SELECT * FROM patients ORDER BY name ASC";
        List<Patient> patients = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                patients.add(mapPatient(rs));
            }
        } catch (SQLException e) {
            throw new DataAccessException("Gagal mengambil daftar pasien: " + e.getMessage(), e);
        }
        return patients;
    }

    private Patient mapPatient(ResultSet rs) throws SQLException {
        Patient p = new Patient();
        p.setId(rs.getInt("id"));
        p.setName(rs.getString("name"));
        p.setNik(rs.getString("nik"));
        p.setBirthDate(rs.getDate("birth_date") == null ? null : rs.getDate("birth_date").toLocalDate());
        p.setGender(rs.getString("gender"));
        p.setAddress(rs.getString("address"));
        p.setPhoneNumber(rs.getString("phone_number"));
        return p;
    }
}
