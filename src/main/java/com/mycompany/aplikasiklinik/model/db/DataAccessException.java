package com.mycompany.aplikasiklinik.model.db;

/**
 * Exception khusus untuk kegagalan akses data (database).
 * Dipakai agar kegagalan teknis tidak lagi tertukar dengan kondisi
 * "data tidak ditemukan" atau "operasi gagal biasa".
 */
public class DataAccessException extends RuntimeException {

    public DataAccessException(String message) {
        super(message);
    }

    public DataAccessException(String message, Throwable cause) {
        super(message, cause);
    }
}
