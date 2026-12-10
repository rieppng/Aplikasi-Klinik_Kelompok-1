package com.mycompany.aplikasiklinik.controller;

import com.mycompany.aplikasiklinik.model.dao.AppointmentDAO;
import com.mycompany.aplikasiklinik.model.dao.MedicalSpecialtyDAO;
import com.mycompany.aplikasiklinik.model.dao.PatientDAO;
import com.mycompany.aplikasiklinik.model.dao.UserDAO;
import com.mycompany.aplikasiklinik.model.db.DataAccessException;
import com.mycompany.aplikasiklinik.model.db.DatabaseConnection;
import com.mycompany.aplikasiklinik.model.entity.Appointment;
import com.mycompany.aplikasiklinik.model.entity.MedicalSpecialty;
import com.mycompany.aplikasiklinik.model.entity.Patient;
import com.mycompany.aplikasiklinik.model.entity.User;
import com.mycompany.aplikasiklinik.view.ReceptionistPanel;
import java.awt.Component;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutionException;
import javax.swing.DefaultComboBoxModel;
import javax.swing.DefaultListCellRenderer;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.SwingWorker;
import javax.swing.Timer;

/**
 * Controller untuk menangani fitur Resepsionis.
 */
public class ReceptionistController {
    private final ReceptionistPanel receptionistPanel;
    private final UserDAO userDAO;
    private final PatientDAO patientDAO;
    private final AppointmentDAO appointmentDAO;
    private final MedicalSpecialtyDAO specialtyDAO;

    private Timer refreshTimer;
    private final int REFRESH_INTERVAL_MS = 6000;
    private boolean queueLoading;

    public ReceptionistController(ReceptionistPanel receptionistPanel) {
        this.receptionistPanel = receptionistPanel;
        this.userDAO = new UserDAO();
        this.patientDAO = new PatientDAO();
        this.appointmentDAO = new AppointmentDAO();
        this.specialtyDAO = new MedicalSpecialtyDAO();

        setupDoctorComboBoxRenderer();
        loadSpecialtiesList();
        loadQueueList();

        receptionistPanel.getBtnAddToQueue().addActionListener(e -> handleAddToQueue());
        receptionistPanel.getComboSpecialty().addActionListener(e -> loadActiveDoctorsForSelectedSpecialty());
        receptionistPanel.getBtnRefreshDoctorList().addActionListener(e -> loadActiveDoctorsForSelectedSpecialty());
        receptionistPanel.getBtnSearchNik().addActionListener(e -> handleSearchByNik());

        startAutoRefresh();
    }

    private void startAutoRefresh() {
        refreshTimer = new Timer(REFRESH_INTERVAL_MS, e -> loadQueueList());
        refreshTimer.start();
    }

    public void stopAutoRefresh() {
        if (refreshTimer != null) {
            refreshTimer.stop();
        }
    }

    private void setupDoctorComboBoxRenderer() {
        receptionistPanel.getComboActiveDoctor().setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                    boolean isSelected, boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                if (value instanceof User) {
                    setText(((User) value).getFullName());
                }
                return this;
            }
        });
    }

    private void loadSpecialtiesList() {
        try {
            List<MedicalSpecialty> specialties = specialtyDAO.getAllSpecialties();
            DefaultComboBoxModel<MedicalSpecialty> model = new DefaultComboBoxModel<>();
            for (MedicalSpecialty specialty : specialties) {
                model.addElement(specialty);
            }
            receptionistPanel.getComboSpecialty().setModel(model);
            receptionistPanel.getComboActiveDoctor().setModel(new DefaultComboBoxModel<>());
        } catch (DataAccessException ex) {
            showError("Gagal memuat daftar poli:\n" + ex.getMessage());
        }
    }

    private void loadActiveDoctorsForSelectedSpecialty() {
        MedicalSpecialty selectedSpecialty =
                (MedicalSpecialty) receptionistPanel.getComboSpecialty().getSelectedItem();
        if (selectedSpecialty == null) {
            receptionistPanel.getComboActiveDoctor().setModel(new DefaultComboBoxModel<>());
            return;
        }

        try {
            List<User> activeDoctors = userDAO.getActiveDoctorsBySpecialtyId(selectedSpecialty.getId());
            DefaultComboBoxModel<User> model = new DefaultComboBoxModel<>();
            for (User doctor : activeDoctors) {
                model.addElement(doctor);
            }
            receptionistPanel.getComboActiveDoctor().setModel(model);
        } catch (DataAccessException ex) {
            showError("Gagal memuat dokter aktif:\n" + ex.getMessage());
        }
    }

    private void loadQueueList() {
        if (queueLoading) {
            return;
        }
        queueLoading = true;

        new SwingWorker<List<Object[]>, Void>() {
            @Override
            protected List<Object[]> doInBackground() {
                List<Appointment> waitingList = appointmentDAO.getAppointmentsByDate(LocalDate.now());
                List<Object[]> rows = new ArrayList<>();
                for (Appointment app : waitingList) {
                    Patient patient = patientDAO.getPatientById(app.getPatientId());
                    User doctor = userDAO.getUserById(app.getDoctorId());

                    String patientName = (patient != null) ? patient.getName() : "Pasien Error";
                    String doctorName = (doctor != null) ? doctor.getFullName() : "Dokter Error";
                    rows.add(new Object[]{app.getQueueNumber(), patientName, doctorName, app.getStatus()});
                }
                return rows;
            }

            @Override
            protected void done() {
                try {
                    List<Object[]> rows = get();
                    receptionistPanel.getQueueModel().setRowCount(0);
                    for (Object[] row : rows) {
                        receptionistPanel.getQueueModel().addRow(row);
                    }
                } catch (ExecutionException ex) {
                    // Jangan spam dialog saat auto-refresh; cukup hentikan refresh.
                    stopAutoRefresh();
                    showError("Gagal memuat antrean:\n" + rootMessage(ex));
                } catch (InterruptedException ex) {
                    Thread.currentThread().interrupt();
                } finally {
                    queueLoading = false;
                }
            }
        }.execute();
    }

    private void handleSearchByNik() {
        String nik = receptionistPanel.getNik().trim();
        if (nik.isEmpty()) {
            JOptionPane.showMessageDialog(receptionistPanel, "Masukkan NIK terlebih dahulu!",
                    "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            Patient existingPatient = patientDAO.getPatientByNik(nik);

            if (existingPatient != null) {
                receptionistPanel.getTxtName().setText(existingPatient.getName());
                receptionistPanel.getTxtAddress().setText(existingPatient.getAddress());
                receptionistPanel.getTxtPhone().setText(existingPatient.getPhoneNumber());
                receptionistPanel.setGender(existingPatient.getGender());
                if (existingPatient.getBirthDate() != null) {
                    receptionistPanel.getDateChooserDob().setDate(java.sql.Date.valueOf(existingPatient.getBirthDate()));
                }
                receptionistPanel.setExistingPatientId(existingPatient.getId());

                JOptionPane.showMessageDialog(receptionistPanel, "Data Pasien Lama Ditemukan!",
                        "Sukses", JOptionPane.INFORMATION_MESSAGE);
            } else {
                receptionistPanel.setExistingPatientId(0);
                JOptionPane.showMessageDialog(receptionistPanel,
                        "Data Pasien tidak ditemukan. Silakan isi form manual.",
                        "Info", JOptionPane.INFORMATION_MESSAGE);
            }
        } catch (DataAccessException ex) {
            showError("Gagal mencari pasien:\n" + ex.getMessage());
        }
    }

    /**
     * Menambahkan pasien ke antrean. Validasi dilakukan di EDT, penyimpanan
     * database dilakukan di background (SwingWorker) agar UI tidak freeze.
     */
    private void handleAddToQueue() {
        String doctorIdStr = receptionistPanel.getSelectedDoctorId();
        if (doctorIdStr == null) {
            JOptionPane.showMessageDialog(receptionistPanel, "Pilih dokter aktif dari daftar!",
                    "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String name = receptionistPanel.getPatientName().trim();
        String nik = receptionistPanel.getNik().trim();
        LocalDate birthDate = receptionistPanel.getDob();
        String phone = receptionistPanel.getPhone().trim();
        String address = receptionistPanel.getAddress().trim();
        String weightStr = receptionistPanel.getWeight().trim();
        String heightStr = receptionistPanel.getPatientHeight().trim();
        String bloodPressure = receptionistPanel.getBloodPressure().trim();
        String gender = receptionistPanel.getSelectedGender();

        if (name.isEmpty() || nik.isEmpty() || phone.isEmpty() || address.isEmpty()
                || weightStr.isEmpty() || heightStr.isEmpty() || birthDate == null) {
            JOptionPane.showMessageDialog(receptionistPanel, "Semua kolom wajib diisi!",
                    "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (gender == null) {
            JOptionPane.showMessageDialog(receptionistPanel, "Pilih jenis kelamin pasien!",
                    "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (birthDate.isAfter(LocalDate.now())) {
            JOptionPane.showMessageDialog(receptionistPanel, "Tanggal lahir tidak boleh di masa depan!",
                    "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }

        final double weight;
        final double height;
        try {
            weight = Double.parseDouble(weightStr);
            height = Double.parseDouble(heightStr);
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(receptionistPanel, "Berat dan Tinggi harus berupa angka!",
                    "Error Input", JOptionPane.ERROR_MESSAGE);
            return;
        }
        if (weight <= 0 || height <= 0) {
            JOptionPane.showMessageDialog(receptionistPanel, "Berat dan Tinggi harus lebih dari 0!",
                    "Error Input", JOptionPane.ERROR_MESSAGE);
            return;
        }

        final int doctorId = Integer.parseInt(doctorIdStr);
        final int existingPatientId = receptionistPanel.getExistingPatientId();
        final LocalDate today = LocalDate.now();

        receptionistPanel.getBtnAddToQueue().setEnabled(false);
        new SwingWorker<RegistrationResult, Void>() {
            @Override
            protected RegistrationResult doInBackground() throws Exception {
                return registerPatientAndAppointment(
                        existingPatientId, name, nik, birthDate, gender, address, phone,
                        weight, height, bloodPressure, doctorId, today);
            }

            @Override
            protected void done() {
                try {
                    RegistrationResult result = get();
                    String info = result.existingPatient
                            ? "Pasien lama terdaftar."
                            : "Pasien baru terdaftar.";
                    JOptionPane.showMessageDialog(receptionistPanel,
                            info + "\nNama: " + name + "\nNo. Antrian: " + result.queueNumber,
                            "Sukses", JOptionPane.INFORMATION_MESSAGE);
                    receptionistPanel.clearForm();
                    loadQueueList();
                } catch (ExecutionException ex) {
                    Throwable cause = ex.getCause();
                    String message = cause != null ? cause.getMessage() : ex.getMessage();
                    showError("Gagal menambahkan pasien/antrean:\n" + message);
                } catch (InterruptedException ex) {
                    Thread.currentThread().interrupt();
                    showError("Proses pendaftaran dibatalkan.");
                } finally {
                    receptionistPanel.getBtnAddToQueue().setEnabled(true);
                }
            }
        }.execute();
    }

    private RegistrationResult registerPatientAndAppointment(
            int existingPatientId, String name, String nik, LocalDate birthDate, String gender,
            String address, String phone, double weight, double height, String bloodPressure,
            int doctorId, LocalDate date) throws SQLException {

        Connection conn = null;
        try {
            int patientId = existingPatientId;

            // Jika belum dipilih lewat pencarian, cek NIK agar pasien lama tidak diduplikasi.
            if (patientId <= 0) {
                Patient byNik = patientDAO.getPatientByNik(nik);
                if (byNik != null) {
                    patientId = byNik.getId();
                }
            }

            boolean existing = patientId > 0;
            conn = DatabaseConnection.beginTransaction();

            if (!existing) {
                Patient newPatient = new Patient(0, name, nik, birthDate, gender, address, phone);
                patientId = patientDAO.addPatient(conn, newPatient);
                if (patientId <= 0) {
                    throw new SQLException("Gagal menyimpan data pasien ke database.");
                }
            }

            int queueNumber = appointmentDAO.getNextQueueNumber(conn, doctorId, date);
            Appointment appointment = new Appointment();
            appointment.setPatientId(patientId);
            appointment.setDoctorId(doctorId);
            appointment.setDate(date);
            appointment.setWeight(weight);
            appointment.setHeight(height);
            appointment.setBloodPressure(bloodPressure);
            appointment.setStatus("WAITING");
            appointment.setQueueNumber(queueNumber);

            if (!appointmentDAO.addAppointment(conn, appointment)) {
                throw new SQLException("Gagal menyimpan antrean ke database.");
            }

            conn.commit();
            return new RegistrationResult(patientId, queueNumber, existing);
        } catch (SQLException | DataAccessException e) {
            if (conn != null) {
                try {
                    conn.rollback();
                } catch (SQLException ignored) {
                    // abaikan, error asli lebih penting
                }
            }
            throw e;
        } finally {
            if (conn != null) {
                try {
                    conn.close();
                } catch (SQLException ignored) {
                    // abaikan
                }
            }
        }
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(receptionistPanel, message, "Error", JOptionPane.ERROR_MESSAGE);
    }

    private String rootMessage(Throwable ex) {
        Throwable cause = ex.getCause();
        return cause != null ? cause.getMessage() : ex.getMessage();
    }

    private static final class RegistrationResult {
        private final int patientId;
        private final int queueNumber;
        private final boolean existingPatient;

        private RegistrationResult(int patientId, int queueNumber, boolean existingPatient) {
            this.patientId = patientId;
            this.queueNumber = queueNumber;
            this.existingPatient = existingPatient;
        }
    }
}
