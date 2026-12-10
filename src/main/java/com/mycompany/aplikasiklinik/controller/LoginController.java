package com.mycompany.aplikasiklinik.controller;

import com.mycompany.aplikasiklinik.model.dao.AppointmentDAO;
import com.mycompany.aplikasiklinik.model.dao.UserDAO;
import com.mycompany.aplikasiklinik.model.db.DataAccessException;
import com.mycompany.aplikasiklinik.model.entity.User;
import com.mycompany.aplikasiklinik.model.entity.UserRole;
import com.mycompany.aplikasiklinik.util.SessionManager;
import com.mycompany.aplikasiklinik.view.LoginView;
import com.mycompany.aplikasiklinik.view.MainDashboard;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JOptionPane;

/**
 * Controller untuk menangani proses autentikasi pengguna (Login & Logout).
 */
public class LoginController {

    private final LoginView view;
    private final UserDAO userDAO;
    private final List<Runnable> stopTasks = new ArrayList<>();

    public LoginController(LoginView view) {
        this.view = view;
        this.userDAO = new UserDAO();
        this.view.getBtnLogin().addActionListener(e -> handleLogin());
    }

    /**
     * Menangani logika utama login.
     */
    private void handleLogin() {
        String username = view.getUsernameInput().trim();
        String password = view.getPasswordInput();

        if (username.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(view, "Username dan Password tidak boleh kosong!",
                    "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            User user = userDAO.login(username, password);

            if (user == null) {
                JOptionPane.showMessageDialog(view, "Username atau Password salah!",
                        "Login Gagal", JOptionPane.ERROR_MESSAGE);
                return;
            }

            SessionManager.getInstance().setCurrentUser(user);

            if (user.getRole() == UserRole.DOCTOR) {
                boolean statusUpdated = userDAO.updateUserActiveStatus(user.getId(), true);
                if (!statusUpdated) {
                    SessionManager.getInstance().logout();
                    JOptionPane.showMessageDialog(view, "Gagal memperbarui status login dokter.",
                            "Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }
                new AppointmentDAO().resetDoctorConsultationStatus(user.getId());
            }

            MainDashboard dashboard = new MainDashboard();
            setupDashboardLogout(dashboard);
            initializeSubControllers(dashboard, user);
            view.dispose();
            dashboard.setVisible(true);
            dashboard.showPanel(user.getRole().name());

        } catch (DataAccessException ex) {
            SessionManager.getInstance().logout();
            JOptionPane.showMessageDialog(view,
                    "Gagal mengakses database:\n" + ex.getMessage(),
                    "Error Database", JOptionPane.ERROR_MESSAGE);
        } catch (RuntimeException ex) {
            SessionManager.getInstance().logout();
            JOptionPane.showMessageDialog(view,
                    "Terjadi kesalahan saat login:\n" + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    /**
     * Mengatur logika tombol Logout pada dashboard.
     */
    private void setupDashboardLogout(MainDashboard dashboard) {
        dashboard.getBtnLogout().addActionListener(e -> {
            stopAllAutoRefresh();

            User currentUser = SessionManager.getInstance().getCurrentUser();
            try {
                if (currentUser != null && currentUser.getRole() == UserRole.DOCTOR) {
                    userDAO.updateUserActiveStatus(currentUser.getId(), false);
                    new AppointmentDAO().resetDoctorConsultationStatus(currentUser.getId());
                }
            } catch (DataAccessException ex) {
                JOptionPane.showMessageDialog(dashboard,
                        "Gagal memperbarui status logout: " + ex.getMessage(),
                        "Peringatan", JOptionPane.WARNING_MESSAGE);
            } finally {
                SessionManager.getInstance().logout();
                dashboard.dispose();

                LoginView newLoginView = new LoginView();
                new LoginController(newLoginView);
                newLoginView.setVisible(true);
            }
        });
    }

    /**
     * Menginisialisasi controller sesuai role pengguna (otorisasi di level aplikasi).
     */
    private void initializeSubControllers(MainDashboard dashboard, User user) {
        UserRole role = user.getRole();
        if (role == null) {
            throw new DataAccessException("Role pengguna tidak dikenali.");
        }

        switch (role) {
            case SUPERADMIN:
                new AdminController(dashboard, dashboard.getAdminPanel(), userDAO);
                break;
            case RECEPTIONIST:
                ReceptionistController receptionist = new ReceptionistController(dashboard.getReceptionistPanel());
                stopTasks.add(receptionist::stopAutoRefresh);
                break;
            case DOCTOR:
                DoctorController doctor = new DoctorController(dashboard.getDoctorPanel(), userDAO, user.getId());
                stopTasks.add(doctor::stopAutoRefresh);
                break;
            case PHARMACIST:
                InventoryController inventory = new InventoryController(dashboard.getInventoryPanel());
                stopTasks.add(inventory::stopAutoRefresh);
                break;
            case CASHIER:
                CashierController cashier = new CashierController(dashboard.getCashierPanel());
                stopTasks.add(cashier::stopAutoRefresh);
                break;
            default:
                throw new DataAccessException("Role pengguna tidak dikenali: " + role);
        }
    }

    private void stopAllAutoRefresh() {
        for (Runnable task : stopTasks) {
            try {
                task.run();
            } catch (RuntimeException ignored) {
                // Penghentian timer tidak boleh menghalangi logout.
            }
        }
        stopTasks.clear();
    }
}
