package com.mycompany.aplikasiklinik.model.db;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Kelas utilitas untuk mengelola koneksi ke database MySQL.
 *
 * Konfigurasi dapat dioverride tanpa mengubah kode melalui:
 * - system property: {@code klinik.db.url}, {@code klinik.db.user}, {@code klinik.db.password}
 * - environment variable: {@code KLINIK_DB_URL}, {@code KLINIK_DB_USER}, {@code KLINIK_DB_PASSWORD}
 *
 * Setiap pemanggilan {@link #getConnection()} membuat koneksi baru. Untuk operasi
 * yang terdiri dari beberapa langkah, gunakan {@link #beginTransaction()} lalu
 * commit/rollback secara eksplisit.
 */
public class DatabaseConnection {

    private static final String DEFAULT_URL =
            "jdbc:mysql://localhost:3306/klinik_db?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=Asia/Jakarta";
    private static final String DEFAULT_USER = "root";
    private static final String DEFAULT_PASSWORD = "";

    private DatabaseConnection() {
    }

    /**
     * Membuat dan mengembalikan koneksi baru ke database.
     *
     * @return objek {@link Connection} yang siap digunakan.
     * @throws SQLException jika gagal terhubung ke database atau driver tidak ditemukan.
     */
    public static Connection getConnection() throws SQLException {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            throw new SQLException(
                    "Driver MySQL tidak ditemukan! Pastikan dependency mysql-connector-j tersedia.", e);
        }

        String url = readConfig("klinik.db.url", "KLINIK_DB_URL", DEFAULT_URL);
        String user = readConfig("klinik.db.user", "KLINIK_DB_USER", DEFAULT_USER);
        String password = readConfig("klinik.db.password", "KLINIK_DB_PASSWORD", DEFAULT_PASSWORD);

        return DriverManager.getConnection(url, user, password);
    }

    /**
     * Membuka koneksi dengan mode transaksi (auto-commit dimatikan).
     * Pemanggil bertanggung jawab memanggil {@code commit()}, {@code rollback()},
     * dan menutup koneksi.
     *
     * @return koneksi dalam mode transaksi.
     * @throws SQLException jika koneksi gagal dibuat.
     */
    public static Connection beginTransaction() throws SQLException {
        Connection connection = getConnection();
        connection.setAutoCommit(false);
        return connection;
    }

    private static String readConfig(String propertyKey, String envKey, String fallback) {
        String value = System.getProperty(propertyKey);
        if (value == null || value.isBlank()) {
            value = System.getenv(envKey);
        }
        return (value == null || value.isBlank()) ? fallback : value;
    }
}
