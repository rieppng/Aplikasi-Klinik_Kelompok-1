package com.mycompany.aplikasiklinik.util;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

/**
 * Utilitas hashing password menggunakan PBKDF2 (JDK bawaan, tanpa dependency tambahan).
 *
 * Format nilai tersimpan:
 * <pre>pbkdf2$&lt;iterations&gt;$&lt;saltBase64&gt;$&lt;hashBase64&gt;</pre>
 *
 * Password lama yang masih plain text tetap dapat diverifikasi agar kompatibel,
 * lalu dapat di-upgrade otomatis saat login berhasil.
 */
public final class PasswordUtil {

    private static final String PREFIX = "pbkdf2";
    private static final int ITERATIONS = 120_000;
    private static final int KEY_LENGTH_BITS = 256;
    private static final int SALT_BYTES = 16;
    private static final SecureRandom RANDOM = new SecureRandom();

    private PasswordUtil() {
    }

    /**
     * Membuat hash PBKDF2 dari password plain text.
     *
     * @param password password plain text.
     * @return nilai hash siap disimpan di database.
     */
    public static String hash(String password) {
        if (password == null) {
            throw new IllegalArgumentException("Password tidak boleh null");
        }
        byte[] salt = new byte[SALT_BYTES];
        RANDOM.nextBytes(salt);
        byte[] derived = derive(password.toCharArray(), salt, ITERATIONS);
        return PREFIX + "$" + ITERATIONS + "$"
                + Base64.getEncoder().encodeToString(salt) + "$"
                + Base64.getEncoder().encodeToString(derived);
    }

    /**
     * Memverifikasi password terhadap nilai tersimpan.
     * Mendukung nilai hash PBKDF2 maupun password lama berformat plain text.
     *
     * @param password password yang diinput pengguna.
     * @param stored   nilai yang tersimpan di database.
     * @return true jika cocok.
     */
    public static boolean verify(String password, String stored) {
        if (password == null || stored == null) {
            return false;
        }
        if (!isHashed(stored)) {
            // Kompatibilitas data lama (plain text) — bandingkan dengan aman.
            return constantTimeEquals(stored, password);
        }

        String[] parts = stored.split("\\$");
        if (parts.length != 4) {
            return false;
        }
        try {
            int iterations = Integer.parseInt(parts[1]);
            byte[] salt = Base64.getDecoder().decode(parts[2]);
            byte[] expected = Base64.getDecoder().decode(parts[3]);
            byte[] actual = derive(password.toCharArray(), salt, iterations);
            return MessageDigest.isEqual(expected, actual);
        } catch (IllegalArgumentException ex) {
            return false;
        }
    }

    /**
     * Menandakan apakah nilai tersimpan sudah memakai format hash PBKDF2.
     */
    public static boolean isHashed(String stored) {
        return stored != null && stored.startsWith(PREFIX + "$");
    }

    private static byte[] derive(char[] password, byte[] salt, int iterations) {
        PBEKeySpec spec = new PBEKeySpec(password, salt, iterations, KEY_LENGTH_BITS);
        try {
            SecretKeyFactory factory = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256");
            return factory.generateSecret(spec).getEncoded();
        } catch (Exception ex) {
            throw new IllegalStateException("Gagal membuat hash password", ex);
        } finally {
            spec.clearPassword();
        }
    }

    private static boolean constantTimeEquals(String a, String b) {
        return MessageDigest.isEqual(
                a.getBytes(StandardCharsets.UTF_8),
                b.getBytes(StandardCharsets.UTF_8));
    }
}
