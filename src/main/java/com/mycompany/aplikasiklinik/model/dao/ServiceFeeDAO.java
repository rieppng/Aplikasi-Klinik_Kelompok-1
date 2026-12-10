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
import com.mycompany.aplikasiklinik.model.entity.ServiceFee;

/**
 * DAO (Data Access Object) untuk entitas ServiceFee.
 */
public class ServiceFeeDAO {

    public List<ServiceFee> getAllServiceFees() {
        List<ServiceFee> fees = new ArrayList<>();
        String sql = "SELECT id, name, price FROM service_fees ORDER BY name ASC";
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                fees.add(new ServiceFee(rs.getInt("id"), rs.getString("name"), rs.getDouble("price")));
            }
        } catch (SQLException e) {
            throw new DataAccessException("Gagal mengambil daftar layanan: " + e.getMessage(), e);
        }
        return fees;
    }

    public ServiceFee getServiceFeeById(int id) {
        String sql = "SELECT id, name, price FROM service_fees WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);
            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next()
                        ? new ServiceFee(rs.getInt("id"), rs.getString("name"), rs.getDouble("price"))
                        : null;
            }
        } catch (SQLException e) {
            throw new DataAccessException("Gagal mengambil layanan ID " + id + ": " + e.getMessage(), e);
        }
    }

    public boolean updateServiceFee(ServiceFee fee) {
        String sql = "UPDATE service_fees SET name = ?, price = ? WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, fee.getName());
            stmt.setDouble(2, fee.getPrice());
            stmt.setInt(3, fee.getId());
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DataAccessException("Gagal memperbarui layanan: " + e.getMessage(), e);
        }
    }

    public boolean addServiceFee(ServiceFee fee) {
        String sql = "INSERT INTO service_fees (name, price) VALUES (?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, fee.getName());
            stmt.setDouble(2, fee.getPrice());
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DataAccessException("Gagal menambahkan layanan: " + e.getMessage(), e);
        }
    }

    public boolean deleteServiceFee(int id) {
        String sql = "DELETE FROM service_fees WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DataAccessException("Gagal menghapus layanan: " + e.getMessage(), e);
        }
    }
}
