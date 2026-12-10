package com.mycompany.aplikasiklinik.util;

import com.mycompany.aplikasiklinik.model.entity.User;
import com.mycompany.aplikasiklinik.model.entity.UserRole;

/**
 * Mengelola sesi pengguna saat ini dalam aplikasi.
 * Mengimplementasikan pola Singleton yang aman dipanggil dari beberapa thread.
 */
public class SessionManager {

    private static volatile SessionManager instance;
    private volatile User currentUser;

    private SessionManager() {
    }

    /**
     * Mengembalikan satu-satunya instance dari SessionManager (Singleton).
     */
    public static SessionManager getInstance() {
        SessionManager local = instance;
        if (local == null) {
            synchronized (SessionManager.class) {
                local = instance;
                if (local == null) {
                    local = new SessionManager();
                    instance = local;
                }
            }
        }
        return local;
    }

    /**
     * Menyimpan objek pengguna yang sedang login ke dalam sesi.
     * Password tidak disimpan di sesi demi keamanan.
     *
     * @param user objek User yang telah berhasil login.
     */
    public synchronized void setCurrentUser(User user) {
        if (user != null) {
            user.setPassword(null);
        }
        this.currentUser = user;
    }

    /**
     * Mengembalikan objek pengguna yang sedang aktif dalam sesi.
     *
     * @return objek User yang sedang login, atau null jika belum ada yang login.
     */
    public User getCurrentUser() {
        return currentUser;
    }

    /**
     * Mengembalikan ID pengguna aktif, atau -1 jika belum login.
     */
    public int getCurrentUserId() {
        User user = currentUser;
        return user == null ? -1 : user.getId();
    }

    /**
     * Mengembalikan role pengguna aktif, atau null jika belum login.
     */
    public UserRole getCurrentRole() {
        User user = currentUser;
        return user == null ? null : user.getRole();
    }

    /**
     * Memeriksa apakah ada pengguna yang sedang login.
     */
    public boolean isLoggedIn() {
        return currentUser != null;
    }

    /**
     * Mengakhiri sesi pengguna saat ini.
     */
    public synchronized void logout() {
        this.currentUser = null;
    }
}
