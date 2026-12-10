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
import com.mycompany.aplikasiklinik.model.entity.MedicalSpecialty;

/**
 * DAO (Data Access Object) untuk entitas MedicalSpecialty.
 */
public class MedicalSpecialtyDAO {

    public boolean addSpecialty(MedicalSpecialty specialty) {
        String sql = "INSERT INTO medical_specialties (name) VALUES (?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, specialty.getName());
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DataAccessException("Gagal menambahkan poli: " + e.getMessage(), e);
        }
    }

    public boolean updateSpecialty(MedicalSpecialty specialty) {
        String sql = "UPDATE medical_specialties SET name = ? WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, specialty.getName());
            stmt.setInt(2, specialty.getId());
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DataAccessException("Gagal memperbarui poli: " + e.getMessage(), e);
        }
    }

    public boolean deleteSpecialty(int id) {
        String sql = "DELETE FROM medical_specialties WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DataAccessException("Gagal menghapus poli: " + e.getMessage(), e);
        }
    }

    public MedicalSpecialty getSpecialtyById(int id) {
        String sql = "SELECT id, name FROM medical_specialties WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id);
            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next() ? new MedicalSpecialty(rs.getInt("id"), rs.getString("name")) : null;
            }
        } catch (SQLException e) {
            throw new DataAccessException("Gagal mengambil poli ID " + id + ": " + e.getMessage(), e);
        }
    }

    public List<MedicalSpecialty> getAllSpecialties() {
        List<MedicalSpecialty> specialties = new ArrayList<>();
        String sql = "SELECT id, name FROM medical_specialties ORDER BY name ASC";
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                specialties.add(new MedicalSpecialty(rs.getInt("id"), rs.getString("name")));
            }
        } catch (SQLException e) {
            throw new DataAccessException("Gagal mengambil daftar poli: " + e.getMessage(), e);
        }
        return specialties;
    }
}
