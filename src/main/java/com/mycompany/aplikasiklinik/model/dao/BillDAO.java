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
import com.mycompany.aplikasiklinik.model.entity.Bill;

/**
 * DAO (Data Access Object) untuk entitas Bill.
 */
public class BillDAO {

    /**
     * Menandai tagihan sebagai telah dibayar dan mencatat waktu pembayaran.
     * Idempoten: tagihan yang sudah lunas tidak akan diperbarui lagi.
     */
    public boolean markAsPaid(int billId) {
        try (Connection conn = DatabaseConnection.getConnection()) {
            return markAsPaid(conn, billId);
        } catch (SQLException e) {
            throw new DataAccessException("Gagal menandai tagihan lunas: " + e.getMessage(), e);
        }
    }

    /**
     * Versi transaksional: memakai koneksi yang diberikan pemanggil.
     */
    public boolean markAsPaid(Connection conn, int billId) throws SQLException {
        String sql = "UPDATE bills SET is_paid = true, payment_date = NOW() WHERE id = ? AND is_paid = 0";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, billId);
            return stmt.executeUpdate() > 0;
        }
    }

    /**
     * Mengambil tagihan berdasarkan ID appointment terkait.
     */
    public Bill getBillByAppointmentId(int appointmentId) {
        String sql = "SELECT * FROM bills WHERE appointment_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, appointmentId);
            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next() ? mapBill(rs) : null;
            }
        } catch (SQLException e) {
            throw new DataAccessException("Gagal mengambil tagihan antrean: " + e.getMessage(), e);
        }
    }

    /**
     * Mengambil semua tagihan yang belum dibayar.
     */
    public List<Bill> getUnpaidBills() {
        List<Bill> unpaidBills = new ArrayList<>();
        String sql = "SELECT id, appointment_id, total_medication_cost, total_service_cost, consultation_fee, "
                + "(total_medication_cost + total_service_cost + consultation_fee) AS calculated_total "
                + "FROM bills WHERE is_paid = 0";
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                Bill bill = new Bill();
                bill.setId(rs.getInt("id"));
                bill.setAppointmentId(rs.getInt("appointment_id"));
                bill.setTotalMedicationCost(rs.getDouble("total_medication_cost"));
                bill.setTotalServiceCost(rs.getDouble("total_service_cost"));
                bill.setConsultationFee(rs.getDouble("consultation_fee"));
                bill.setTotalAmount(rs.getDouble("calculated_total"));
                bill.setPaid(false);
                unpaidBills.add(bill);
            }
        } catch (SQLException e) {
            throw new DataAccessException("Gagal mengambil tagihan belum dibayar: " + e.getMessage(), e);
        }
        return unpaidBills;
    }

    /**
     * Mengambil daftar tagihan yang telah dibayar (maksimal 20 terbaru).
     */
    public List<Bill> getPaidBills() {
        String sql = "SELECT * FROM bills WHERE is_paid = 1 ORDER BY payment_date DESC LIMIT 20";
        List<Bill> bills = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                bills.add(mapBill(rs));
            }
        } catch (SQLException e) {
            throw new DataAccessException("Gagal mengambil tagihan lunas: " + e.getMessage(), e);
        }
        return bills;
    }

    /**
     * Mengambil tagihan berdasarkan ID tagihan.
     */
    public Bill getBillById(int id) {
        String sql = "SELECT * FROM bills WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);
            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next() ? mapBill(rs) : null;
            }
        } catch (SQLException e) {
            throw new DataAccessException("Gagal mengambil tagihan ID " + id + ": " + e.getMessage(), e);
        }
    }

    /**
     * Mengambil semua tagihan (lunas dan belum lunas).
     */
    public List<Bill> getAllBills() {
        String sql = "SELECT * FROM bills ORDER BY is_paid ASC, id ASC";
        List<Bill> bills = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                bills.add(mapBill(rs));
            }
        } catch (SQLException e) {
            throw new DataAccessException("Gagal mengambil daftar tagihan: " + e.getMessage(), e);
        }
        return bills;
    }

    /**
     * Membuat tagihan baru di database.
     */
    public boolean createBill(Bill bill) {
        try (Connection conn = DatabaseConnection.getConnection()) {
            return createBill(conn, bill);
        } catch (SQLException e) {
            throw new DataAccessException("Gagal membuat tagihan: " + e.getMessage(), e);
        }
    }

    /**
     * Versi transaksional: memakai koneksi yang diberikan pemanggil.
     */
    public boolean createBill(Connection conn, Bill bill) throws SQLException {
        String sql = "INSERT INTO bills (appointment_id, total_medication_cost, total_service_cost, "
                + "consultation_fee, total_amount, is_paid) VALUES (?, ?, ?, ?, ?, ?)";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, bill.getAppointmentId());
            stmt.setDouble(2, bill.getTotalMedicationCost());
            stmt.setDouble(3, bill.getTotalServiceCost());
            stmt.setDouble(4, bill.getConsultationFee());
            stmt.setDouble(5, bill.getTotalAmount());
            stmt.setBoolean(6, bill.isPaid());
            return stmt.executeUpdate() > 0;
        }
    }

    private Bill mapBill(ResultSet rs) throws SQLException {
        Bill bill = new Bill();
        bill.setId(rs.getInt("id"));
        bill.setAppointmentId(rs.getInt("appointment_id"));
        bill.setTotalMedicationCost(rs.getDouble("total_medication_cost"));
        bill.setTotalServiceCost(rs.getDouble("total_service_cost"));
        bill.setConsultationFee(rs.getDouble("consultation_fee"));
        bill.setTotalAmount(rs.getDouble("total_amount"));
        bill.setPaid(rs.getBoolean("is_paid"));
        if (rs.getTimestamp("payment_date") != null) {
            bill.setPaymentDate(rs.getTimestamp("payment_date").toLocalDateTime());
        }
        return bill;
    }
}
