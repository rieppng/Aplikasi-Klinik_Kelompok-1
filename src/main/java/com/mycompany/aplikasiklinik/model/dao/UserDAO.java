package com.mycompany.aplikasiklinik.model.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;
import com.mycompany.aplikasiklinik.model.db.DataAccessException;
import com.mycompany.aplikasiklinik.model.db.DatabaseConnection;
import com.mycompany.aplikasiklinik.model.entity.User;
import com.mycompany.aplikasiklinik.model.entity.UserRole;
import com.mycompany.aplikasiklinik.util.PasswordUtil;

/**
 * DAO (Data Access Object) untuk entitas User.
 * Bertanggung jawab atas autentikasi, pembuatan, pembaruan, dan pengambilan data pengguna.
 */
public class UserDAO {

    private static final Logger LOGGER = Logger.getLogger(UserDAO.class.getName());

    /**
     * Melakukan autentikasi pengguna berdasarkan username dan password.
     * Password dibandingkan dengan hash PBKDF2; data lama plain text tetap didukung
     * dan otomatis di-upgrade setelah login berhasil.
     *
     * @param username nama pengguna.
     * @param password kata sandi yang diinput pengguna.
     * @return objek User jika autentikasi berhasil; null jika kredensial tidak cocok.
     * @throws DataAccessException jika terjadi kesalahan database.
     */
    public User login(String username, String password) {
        String sql = "SELECT u.id, u.username, u.password, u.full_name, u.role, "
                + "u.medical_specialty_id, u.is_active, u.consultation_fee "
                + "FROM users u WHERE u.username = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, username);
            try (ResultSet rs = stmt.executeQuery()) {
                if (!rs.next()) {
                    return null;
                }

                String storedPassword = rs.getString("password");
                if (!PasswordUtil.verify(password, storedPassword)) {
                    return null;
                }

                User user = new User(
                        rs.getInt("id"),
                        rs.getString("username"),
                        null,
                        rs.getString("full_name"),
                        parseRole(rs.getString("role")),
                        rs.getInt("medical_specialty_id"),
                        rs.getBoolean("is_active"),
                        rs.getDouble("consultation_fee")
                );

                if (!PasswordUtil.isHashed(storedPassword)) {
                    upgradeLegacyPassword(user.getId(), password);
                }
                return user;
            }
        } catch (SQLException e) {
            throw new DataAccessException("Gagal memverifikasi login: " + e.getMessage(), e);
        }
    }

    /**
     * Menambahkan pengguna baru ke dalam database. Password di-hash sebelum disimpan.
     *
     * @param user objek User yang akan disimpan.
     * @return true jika berhasil.
     * @throws DataAccessException jika terjadi kesalahan database.
     */
    public boolean addUser(User user) {
        String sql = "INSERT INTO users (username, password, full_name, role, medical_specialty_id, is_active, consultation_fee) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, user.getUsername());
            stmt.setString(2, PasswordUtil.hash(user.getPassword()));
            stmt.setString(3, user.getFullName());
            stmt.setString(4, user.getRole().name());
            stmt.setInt(5, user.getMedicalSpecialtyId());
            stmt.setBoolean(6, user.isActive());
            stmt.setDouble(7, user.getConsultationFee());

            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DataAccessException("Gagal menambahkan pengguna: " + e.getMessage(), e);
        }
    }

    /**
     * Mengambil semua pengguna dari database (password disembunyikan).
     */
    public List<User> getAllUsers() {
        List<User> list = new ArrayList<>();
        String sql = "SELECT id, username, full_name, role, is_active, consultation_fee FROM users";
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                list.add(new User(
                        rs.getInt("id"),
                        rs.getString("username"),
                        "***",
                        rs.getString("full_name"),
                        parseRole(rs.getString("role")),
                        0,
                        rs.getBoolean("is_active"),
                        rs.getDouble("consultation_fee")
                ));
            }
        } catch (SQLException e) {
            throw new DataAccessException("Gagal mengambil daftar pengguna: " + e.getMessage(), e);
        }
        return list;
    }

    /**
     * Mengambil pengguna berdasarkan ID-nya.
     */
    public User getUserById(int id) {
        String sql = "SELECT u.id, u.username, u.full_name, u.role, u.medical_specialty_id, "
                + "u.is_active, u.consultation_fee FROM users u WHERE u.id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return new User(
                            rs.getInt("id"),
                            rs.getString("username"),
                            "***",
                            rs.getString("full_name"),
                            parseRole(rs.getString("role")),
                            rs.getInt("medical_specialty_id"),
                            rs.getBoolean("is_active"),
                            rs.getDouble("consultation_fee")
                    );
                }
            }
        } catch (SQLException e) {
            throw new DataAccessException("Gagal mengambil pengguna ID " + id + ": " + e.getMessage(), e);
        }
        return null;
    }

    /**
     * Mengambil semua pengguna dengan role DOCTOR.
     */
    public List<User> getDoctors() {
        List<User> list = new ArrayList<>();
        String sql = "SELECT id, username, full_name, medical_specialty_id, is_active, consultation_fee "
                + "FROM users WHERE role = 'DOCTOR'";
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                list.add(new User(
                        rs.getInt("id"),
                        rs.getString("username"),
                        "***",
                        rs.getString("full_name"),
                        UserRole.DOCTOR,
                        rs.getInt("medical_specialty_id"),
                        rs.getBoolean("is_active"),
                        rs.getDouble("consultation_fee")
                ));
            }
        } catch (SQLException e) {
            throw new DataAccessException("Gagal mengambil daftar dokter: " + e.getMessage(), e);
        }
        return list;
    }

    /**
     * Mengambil daftar dokter aktif berdasarkan ID spesialisasi medis (poli).
     */
    public List<User> getActiveDoctorsBySpecialtyId(int specialtyId) {
        String sql = "SELECT u.id, u.username, u.full_name, u.medical_specialty_id, u.is_active, u.consultation_fee "
                + "FROM users u WHERE u.role = 'DOCTOR' AND u.medical_specialty_id = ? AND u.is_active = TRUE";
        List<User> doctors = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, specialtyId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    User doctor = new User();
                    doctor.setId(rs.getInt("id"));
                    doctor.setUsername(rs.getString("username"));
                    doctor.setFullName(rs.getString("full_name"));
                    doctor.setMedicalSpecialtyId(rs.getInt("medical_specialty_id"));
                    doctor.setRole(UserRole.DOCTOR);
                    doctor.setActive(rs.getBoolean("is_active"));
                    doctor.setConsultationFee(rs.getDouble("consultation_fee"));
                    doctors.add(doctor);
                }
            }
        } catch (SQLException e) {
            throw new DataAccessException("Gagal mengambil dokter aktif: " + e.getMessage(), e);
        }
        return doctors;
    }

    /**
     * Memperbarui data pengguna yang sudah ada. Password tidak diubah di sini.
     */
    public boolean updateUser(User user) {
        String sql = "UPDATE users SET username = ?, full_name = ?, role = ?, "
                + "medical_specialty_id = ?, is_active = ?, consultation_fee = ? WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, user.getUsername());
            stmt.setString(2, user.getFullName());
            stmt.setString(3, user.getRole().name());
            stmt.setInt(4, user.getMedicalSpecialtyId());
            stmt.setBoolean(5, user.isActive());
            stmt.setDouble(6, user.getConsultationFee());
            stmt.setInt(7, user.getId());

            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DataAccessException("Gagal memperbarui pengguna: " + e.getMessage(), e);
        }
    }

    /**
     * Memperbarui status aktif (login/logout) pengguna.
     */
    public boolean updateUserActiveStatus(int userId, boolean isActive) {
        String sql = "UPDATE users SET is_active = ? WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setBoolean(1, isActive);
            stmt.setInt(2, userId);

            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DataAccessException("Gagal memperbarui status pengguna: " + e.getMessage(), e);
        }
    }

    /**
     * Mencari pengguna berdasarkan username.
     */
    public User getUserByUsername(String username) {
        String sql = "SELECT u.id, u.username, u.full_name, u.role, u.medical_specialty_id, "
                + "u.is_active, u.consultation_fee FROM users u WHERE u.username = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, username);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return new User(
                            rs.getInt("id"),
                            rs.getString("username"),
                            "***",
                            rs.getString("full_name"),
                            parseRole(rs.getString("role")),
                            rs.getInt("medical_specialty_id"),
                            rs.getBoolean("is_active"),
                            rs.getDouble("consultation_fee")
                    );
                }
            }
        } catch (SQLException e) {
            throw new DataAccessException("Gagal mencari pengguna: " + e.getMessage(), e);
        }
        return null;
    }

    /**
     * Mengubah password pengguna (disimpan sebagai hash).
     */
    public boolean updatePassword(int userId, String newPassword) {
        String sql = "UPDATE users SET password = ? WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, PasswordUtil.hash(newPassword));
            stmt.setInt(2, userId);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DataAccessException("Gagal memperbarui password: " + e.getMessage(), e);
        }
    }

    private void upgradeLegacyPassword(int userId, String plainPassword) {
        try {
            updatePassword(userId, plainPassword);
        } catch (DataAccessException e) {
            LOGGER.log(Level.WARNING, "Gagal meng-upgrade password lama untuk user ID " + userId, e);
        }
    }

    private UserRole parseRole(String value) {
        if (value == null || value.isBlank()) {
            throw new DataAccessException("Role pengguna tidak valid: kosong");
        }
        try {
            return UserRole.valueOf(value.trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new DataAccessException("Role pengguna tidak valid: " + value, e);
        }
    }
}
