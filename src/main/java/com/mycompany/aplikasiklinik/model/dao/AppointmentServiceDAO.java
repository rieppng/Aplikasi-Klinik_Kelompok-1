package com.mycompany.aplikasiklinik.model.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import com.mycompany.aplikasiklinik.model.db.DataAccessException;
import com.mycompany.aplikasiklinik.model.db.DatabaseConnection;
import com.mycompany.aplikasiklinik.model.entity.AppointmentService;

/**
 * DAO (Data Access Object) untuk entitas AppointmentService.
 */
public class AppointmentServiceDAO {

    /**
     * Menyimpan satu layanan tambahan ke dalam database.
     */
    public boolean addAppointmentService(AppointmentService service) {
        try (Connection conn = DatabaseConnection.getConnection()) {
            return addAppointmentService(conn, service);
        } catch (SQLException e) {
            throw new DataAccessException("Gagal menyimpan layanan tindakan: " + e.getMessage(), e);
        }
    }

    /**
     * Versi transaksional: memakai koneksi yang diberikan pemanggil.
     */
    public boolean addAppointmentService(Connection conn, AppointmentService service) throws SQLException {
        String sql = "INSERT INTO appointment_services (appointment_id, service_fee_id, quantity, price_at_time) "
                + "VALUES (?, ?, ?, ?)";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, service.getAppointmentId());
            stmt.setInt(2, service.getServiceFeeId());
            stmt.setInt(3, service.getQuantity());
            stmt.setDouble(4, service.getPriceAtTime());
            return stmt.executeUpdate() > 0;
        }
    }

    /**
     * Mengambil semua layanan tambahan yang terkait dengan suatu appointment.
     */
    public List<AppointmentService> getServicesByAppointmentId(int appointmentId) {
        List<AppointmentService> list = new ArrayList<>();
        String sql = "SELECT * FROM appointment_services WHERE appointment_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, appointmentId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    AppointmentService s = new AppointmentService();
                    s.setId(rs.getInt("id"));
                    s.setAppointmentId(rs.getInt("appointment_id"));
                    s.setServiceFeeId(rs.getInt("service_fee_id"));
                    s.setQuantity(rs.getInt("quantity"));
                    s.setPriceAtTime(rs.getDouble("price_at_time"));
                    list.add(s);
                }
            }
        } catch (SQLException e) {
            throw new DataAccessException("Gagal mengambil layanan tindakan: " + e.getMessage(), e);
        }
        return list;
    }
}
