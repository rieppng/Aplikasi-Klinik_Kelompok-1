package com.mycompany.aplikasiklinik.controller;

import com.mycompany.aplikasiklinik.model.dao.AppointmentDAO;
import com.mycompany.aplikasiklinik.model.dao.AppointmentServiceDAO;
import com.mycompany.aplikasiklinik.model.dao.BillDAO;
import com.mycompany.aplikasiklinik.model.dao.MedicalRecordDAO;
import com.mycompany.aplikasiklinik.model.dao.MedicationDAO;
import com.mycompany.aplikasiklinik.model.dao.PatientDAO;
import com.mycompany.aplikasiklinik.model.dao.PrescriptionItemDAO;
import com.mycompany.aplikasiklinik.model.dao.ServiceFeeDAO;
import com.mycompany.aplikasiklinik.model.dao.UserDAO;
import com.mycompany.aplikasiklinik.model.db.DataAccessException;
import com.mycompany.aplikasiklinik.model.db.DatabaseConnection;
import com.mycompany.aplikasiklinik.model.entity.Appointment;
import com.mycompany.aplikasiklinik.model.entity.AppointmentService;
import com.mycompany.aplikasiklinik.model.entity.Bill;
import com.mycompany.aplikasiklinik.model.entity.MedicalRecord;
import com.mycompany.aplikasiklinik.model.entity.Medication;
import com.mycompany.aplikasiklinik.model.entity.Patient;
import com.mycompany.aplikasiklinik.model.entity.PrescriptionItem;
import com.mycompany.aplikasiklinik.model.entity.ServiceFee;
import com.mycompany.aplikasiklinik.model.entity.User;
import com.mycompany.aplikasiklinik.util.SessionManager;
import com.mycompany.aplikasiklinik.view.DoctorPanel;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutionException;
import javax.swing.DefaultComboBoxModel;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.SwingWorker;
import javax.swing.Timer;
import javax.swing.event.ListSelectionEvent;
import javax.swing.table.DefaultTableModel;

/**
 * Controller untuk menangani aktivitas Dokter.
 */
public class DoctorController {

    private final DoctorPanel doctorPanel;

    private final AppointmentDAO appointmentDAO;
    private final MedicalRecordDAO medicalRecordDAO;
    private final BillDAO billDAO;
    private final PrescriptionItemDAO prescriptionItemDAO;
    private final AppointmentServiceDAO appointmentServiceDAO;
    private final PatientDAO patientDAO;
    private final MedicationDAO medicationDAO;
    private final ServiceFeeDAO serviceFeeDAO;
    private final UserDAO userDAO;

    private final int doctorId;
    private Appointment selectedAppointment;

    private final List<Appointment> waitingListCache;
    private final List<PrescriptionItem> tempPrescriptionList;
    private final List<AppointmentService> tempServiceList;
    private final List<Object> tempRows;

    private Timer refreshTimer;
    private static final int REFRESH_INTERVAL_MS = 5000;
    private boolean refreshInProgress;

    public DoctorController(DoctorPanel doctorPanel, UserDAO userDAO, int doctorId) {
        this.doctorPanel = doctorPanel;
        this.userDAO = userDAO;
        this.doctorId = doctorId;

        this.appointmentDAO = new AppointmentDAO();
        this.medicalRecordDAO = new MedicalRecordDAO();
        this.billDAO = new BillDAO();
        this.prescriptionItemDAO = new PrescriptionItemDAO();
        this.appointmentServiceDAO = new AppointmentServiceDAO();
        this.patientDAO = new PatientDAO();
        this.medicationDAO = new MedicationDAO();
        this.serviceFeeDAO = new ServiceFeeDAO();

        this.waitingListCache = new ArrayList<>();
        this.tempPrescriptionList = new ArrayList<>();
        this.tempServiceList = new ArrayList<>();
        this.tempRows = new ArrayList<>();

        loadTreatmentServiceList();
        loadWaitingList();
        setupActionListeners();
        startAutoRefresh();
        updateBtnStartConsultState();
        setupWindowClosingListener();
    }

    private void setupActionListeners() {
        doctorPanel.getBtnStartConsult().addActionListener(e -> startConsultation());
        doctorPanel.getBtnSaveRecord().addActionListener(e -> saveMedicalRecord());
        doctorPanel.getBtnAddMedication().addActionListener(e -> showAddMedicationDialog());
        doctorPanel.getComboTreatmentService().addActionListener(e -> handleServiceSelection());
        doctorPanel.getBtnRemoveSelectedPrescription().addActionListener(e -> removeSelectedPrescriptionItem());
        doctorPanel.getTableWaitingList().getSelectionModel().addListSelectionListener(this::tableSelectionChanged);
    }

    private void setupWindowClosingListener() {
        java.awt.Window window = SwingUtilities.getWindowAncestor(doctorPanel);
        if (window == null) {
            return;
        }
        window.addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowClosing(java.awt.event.WindowEvent windowEvent) {
                stopAutoRefresh();
                try {
                    userDAO.updateUserActiveStatus(doctorId, false);
                } catch (DataAccessException ignored) {
                    // Jangan menghalangi penutupan aplikasi.
                }
            }
        });
    }

    private void startAutoRefresh() {
        refreshTimer = new Timer(REFRESH_INTERVAL_MS, e -> {
            if (selectedAppointment == null) {
                loadWaitingList();
            }
        });
        refreshTimer.start();
    }

    public void stopAutoRefresh() {
        if (refreshTimer != null) {
            refreshTimer.stop();
        }
    }

    /**
     * Memuat antrean dokter secara asinkron agar EDT tidak diblokir query database.
     */
    private void loadWaitingList() {
        if (refreshInProgress) {
            return;
        }
        refreshInProgress = true;

        new SwingWorker<WaitingListResult, Void>() {
            @Override
            protected WaitingListResult doInBackground() {
                User currentDoctor = SessionManager.getInstance().getCurrentUser();
                if (currentDoctor == null) {
                    return new WaitingListResult(new ArrayList<>(), new ArrayList<>());
                }

                List<Appointment> appointments =
                        appointmentDAO.getWaitingListByDoctor(currentDoctor.getId(), LocalDate.now());
                List<Object[]> rows = new ArrayList<>();
                for (Appointment app : appointments) {
                    Patient patient = patientDAO.getPatientById(app.getPatientId());
                    String patientName = (patient != null)
                            ? patient.getName()
                            : "Pasien Tidak Ditemukan (ID: " + app.getPatientId() + ")";
                    rows.add(new Object[]{app.getQueueNumber(), patientName, app.getStatus()});
                }
                return new WaitingListResult(appointments, rows);
            }

            @Override
            protected void done() {
                try {
                    WaitingListResult result = get();
                    DefaultTableModel model = doctorPanel.getWaitingListModel();
                    model.setRowCount(0);
                    waitingListCache.clear();
                    waitingListCache.addAll(result.appointments);
                    for (Object[] row : result.rows) {
                        model.addRow(row);
                    }
                    updateBtnStartConsultState();
                } catch (ExecutionException ex) {
                    stopAutoRefresh();
                    showError("Gagal memuat antrean:\n" + rootMessage(ex));
                } catch (InterruptedException ex) {
                    Thread.currentThread().interrupt();
                } finally {
                    refreshInProgress = false;
                }
            }
        }.execute();
    }

    private void loadTreatmentServiceList() {
        try {
            List<ServiceFee> services = serviceFeeDAO.getAllServiceFees();
            DefaultComboBoxModel<ServiceFee> model = new DefaultComboBoxModel<>();
            for (ServiceFee service : services) {
                model.addElement(service);
            }
            doctorPanel.getComboTreatmentService().setModel(model);
            doctorPanel.getComboTreatmentService().setSelectedIndex(-1);
        } catch (DataAccessException ex) {
            showError("Gagal memuat daftar layanan:\n" + ex.getMessage());
        }
    }

    private void tableSelectionChanged(ListSelectionEvent e) {
        if (e.getValueIsAdjusting() || selectedAppointment != null) {
            if (doctorPanel.getTableWaitingList().getSelectedRow() != -1 && selectedAppointment != null) {
                doctorPanel.getTableWaitingList().clearSelection();
                JOptionPane.showMessageDialog(doctorPanel,
                        "Anda sedang memeriksa pasien. Simpan rekam medis terlebih dahulu.");
            }
            return;
        }

        int row = doctorPanel.getTableWaitingList().getSelectedRow();
        if (row >= 0 && row < waitingListCache.size()) {
            Appointment selected = waitingListCache.get(row);
            if (!"IN_CONSULTATION".equals(selected.getStatus())) {
                doctorPanel.getBtnStartConsult().setEnabled(true);
            } else {
                doctorPanel.getTableWaitingList().clearSelection();
                doctorPanel.getBtnStartConsult().setEnabled(false);
            }
        } else {
            doctorPanel.getBtnStartConsult().setEnabled(false);
        }
    }

    private void startConsultation() {
        int selectedRow = doctorPanel.getTableWaitingList().getSelectedRow();
        if (selectedRow == -1 || selectedAppointment != null) {
            JOptionPane.showMessageDialog(doctorPanel, "Pilih pasien yang belum diperiksa.");
            return;
        }

        Appointment appToConsult = waitingListCache.get(selectedRow);
        if ("IN_CONSULTATION".equals(appToConsult.getStatus())) {
            JOptionPane.showMessageDialog(doctorPanel, "Pasien ini sedang diperiksa.");
            return;
        }

        try {
            if (!appointmentDAO.updateStatus(appToConsult.getId(), "IN_CONSULTATION")) {
                JOptionPane.showMessageDialog(doctorPanel, "Gagal memperbarui status pasien.",
                        "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            appToConsult.setStatus("IN_CONSULTATION");
            selectedAppointment = appToConsult;
            doctorPanel.getBtnStartConsult().setEnabled(false);
            doctorPanel.getTableWaitingList().clearSelection();

            Patient patient = patientDAO.getPatientById(appToConsult.getPatientId());
            if (patient != null) {
                doctorPanel.setPatientInfo(
                        patient.getName(),
                        patient.getNik(),
                        patient.getGender(),
                        patient.getBirthDate() == null ? "-" : patient.getBirthDate().toString(),
                        patient.getPhoneNumber(),
                        patient.getAddress(),
                        String.valueOf(appToConsult.getWeight()),
                        String.valueOf(appToConsult.getHeight()),
                        appToConsult.getBloodPressure()
                );
                doctorPanel.showPatientInfoView();
            }

            JOptionPane.showMessageDialog(doctorPanel,
                    "Mulai pemeriksaan untuk Antrian No: " + appToConsult.getQueueNumber());
        } catch (DataAccessException ex) {
            showError("Gagal memulai konsultasi:\n" + ex.getMessage());
        }
    }

    /**
     * Menyimpan rekam medis, resep, layanan, tagihan, dan status dalam satu transaksi.
     * Proses database dijalankan di background agar UI tidak freeze.
     */
    private void saveMedicalRecord() {
        if (selectedAppointment == null) {
            JOptionPane.showMessageDialog(doctorPanel, "Mulai konsultasi terlebih dahulu.");
            return;
        }

        final String symptoms = doctorPanel.getSymptoms().trim();
        final String diagnosis = doctorPanel.getDiagnosis().trim();
        final String treatment = doctorPanel.getTreatment().trim();

        final User currentDoctor = SessionManager.getInstance().getCurrentUser();
        if (currentDoctor == null || currentDoctor.getRole() == null
                || !"DOCTOR".equals(currentDoctor.getRole().name())) {
            JOptionPane.showMessageDialog(doctorPanel, "Sesi dokter tidak valid.",
                    "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        if (symptoms.isEmpty() || diagnosis.isEmpty() || treatment.isEmpty()) {
            JOptionPane.showMessageDialog(doctorPanel,
                    "Semua field gejala, diagnosa, dan tindakan harus diisi.");
            return;
        }

        final int appointmentId = selectedAppointment.getId();
        final double consultationFee = currentDoctor.getConsultationFee();
        final List<PrescriptionItem> prescriptionSnapshot = new ArrayList<>(tempPrescriptionList);
        final List<AppointmentService> serviceSnapshot = new ArrayList<>(tempServiceList);

        setBusy(true);
        new SwingWorker<String, Void>() {
            @Override
            protected String doInBackground() throws Exception {
                Connection conn = null;
                try {
                    conn = DatabaseConnection.beginTransaction();

                    MedicalRecord mr = new MedicalRecord(0, appointmentId, symptoms, diagnosis, treatment, consultationFee);
                    int medicalRecordId = medicalRecordDAO.addMedicalRecord(conn, mr);
                    if (medicalRecordId <= 0) {
                        throw new SQLException("Gagal menyimpan rekam medis.");
                    }

                    double totalMedicationCost = 0;
                    for (PrescriptionItem item : prescriptionSnapshot) {
                        item.setMedicalRecordId(medicalRecordId);
                        item.setStatus("PENDING");
                        if (!prescriptionItemDAO.addPrescriptionItem(conn, item)) {
                            throw new SQLException("Gagal menyimpan item resep.");
                        }
                        totalMedicationCost += item.getSubTotal();
                    }

                    double totalServiceCost = 0;
                    for (AppointmentService service : serviceSnapshot) {
                        service.setAppointmentId(appointmentId);
                        if (!appointmentServiceDAO.addAppointmentService(conn, service)) {
                            throw new SQLException("Gagal menyimpan layanan tindakan.");
                        }
                        totalServiceCost += service.getSubTotal();
                    }

                    Bill newBill = new Bill(0, appointmentId, totalMedicationCost,
                            totalServiceCost, consultationFee, false);
                    if (!billDAO.createBill(conn, newBill)) {
                        throw new SQLException("Gagal menyimpan tagihan.");
                    }

                    String nextStatus = prescriptionSnapshot.isEmpty() ? "IN_CASHIER" : "IN_PHARMACY";
                    if (!appointmentDAO.updateStatus(conn, appointmentId, nextStatus)) {
                        throw new SQLException("Gagal memperbarui status pasien.");
                    }

                    conn.commit();
                    return nextStatus;
                } catch (Exception e) {
                    if (conn != null) {
                        try {
                            conn.rollback();
                        } catch (SQLException ignored) {
                            // error asli lebih penting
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

            @Override
            protected void done() {
                try {
                    String nextStatus = get();
                    selectedAppointment = null;
                    tempPrescriptionList.clear();
                    tempServiceList.clear();
                    tempRows.clear();
                    doctorPanel.clearForm();
                    doctorPanel.getComboTreatmentService().setSelectedIndex(-1);
                    doctorPanel.showQueueView();

                    JOptionPane.showMessageDialog(doctorPanel,
                            "Rekam medis dan tagihan disimpan. Pasien diarahkan ke: " + nextStatus,
                            "Sukses", JOptionPane.INFORMATION_MESSAGE);

                    loadWaitingList();
                } catch (ExecutionException ex) {
                    showError("Gagal menyimpan rekam medis:\n" + rootMessage(ex));
                } catch (InterruptedException ex) {
                    Thread.currentThread().interrupt();
                    showError("Penyimpanan dibatalkan.");
                } finally {
                    setBusy(false);
                    updateBtnStartConsultState();
                }
            }
        }.execute();
    }

    private void showAddMedicationDialog() {
        if (selectedAppointment == null) {
            JOptionPane.showMessageDialog(doctorPanel, "Mulai konsultasi terlebih dahulu.");
            return;
        }

        List<Medication> meds;
        try {
            meds = medicationDAO.getAllMedications();
        } catch (DataAccessException ex) {
            showError("Gagal memuat daftar obat:\n" + ex.getMessage());
            return;
        }

        if (meds == null || meds.isEmpty()) {
            JOptionPane.showMessageDialog(doctorPanel,
                    "Belum ada data obat. Tambahkan obat terlebih dahulu di menu inventori.",
                    "Info", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        JComboBox<Medication> comboMeds = new JComboBox<>(meds.toArray(new Medication[0]));
        JTextField txtQty = new JTextField("1");
        JTextField txtInstructions = new JTextField();

        final JComponent[] inputs = new JComponent[]{
            new JLabel("Pilih Obat:"), comboMeds,
            new JLabel("Jumlah:"), txtQty,
            new JLabel("Aturan Pakai:"), txtInstructions
        };

        int result = JOptionPane.showConfirmDialog(doctorPanel, inputs, "Tambah Obat", JOptionPane.PLAIN_MESSAGE);

        if (result == JOptionPane.OK_OPTION) {
            try {
                Medication med = (Medication) comboMeds.getSelectedItem();
                if (med == null) {
                    JOptionPane.showMessageDialog(doctorPanel, "Pilih obat terlebih dahulu.");
                    return;
                }
                int qty = Integer.parseInt(txtQty.getText().trim());
                String instructions = txtInstructions.getText().trim();

                if (qty <= 0 || qty > med.getStockQuantity()) {
                    JOptionPane.showMessageDialog(doctorPanel,
                            "Jumlah tidak valid atau stok tidak mencukupi.");
                    return;
                }

                PrescriptionItem item = new PrescriptionItem();
                item.setMedicationId(med.getId());
                item.setQuantity(qty);
                item.setInstructions(instructions);
                item.setPriceAtTime(med.getPrice());
                item.setStatus("PENDING");

                tempPrescriptionList.add(item);
                tempRows.add(item);
                doctorPanel.getPrescriptionModel().addRow(
                        new Object[]{"Obat", med.getName(), qty, med.getPrice(), item.getSubTotal(), instructions});
            } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(doctorPanel, "Jumlah harus angka.");
            }
        }
    }

    private void handleServiceSelection() {
        ServiceFee selectedService = (ServiceFee) doctorPanel.getComboTreatmentService().getSelectedItem();
        if (selectedService == null) {
            return;
        }

        if (selectedAppointment == null) {
            JOptionPane.showMessageDialog(doctorPanel, "Mulai konsultasi terlebih dahulu.");
            doctorPanel.getComboTreatmentService().setSelectedIndex(-1);
            return;
        }

        int qty = 1;
        AppointmentService service = new AppointmentService(
                selectedAppointment.getId(), selectedService.getId(), qty, selectedService.getPrice());
        tempServiceList.add(service);
        tempRows.add(service);

        doctorPanel.getPrescriptionModel().addRow(
                new Object[]{"Tind. Layanan", selectedService.getName(), qty,
                    selectedService.getPrice(), service.getSubTotal(), ""});

        SwingUtilities.invokeLater(() -> doctorPanel.getComboTreatmentService().setSelectedIndex(-1));
    }

    /**
     * Menghapus item berdasarkan pemetaan baris tabel ke objek asli,
     * sehingga baris obat dan layanan tidak tertukar.
     */
    private void removeSelectedPrescriptionItem() {
        int selectedRow = doctorPanel.getTablePrescription().getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(doctorPanel, "Pilih item yang akan dihapus dari tabel.");
            return;
        }
        if (selectedRow >= tempRows.size()) {
            JOptionPane.showMessageDialog(doctorPanel, "Data item tidak sinkron. Muat ulang form.");
            return;
        }

        Object removed = tempRows.remove(selectedRow);
        if (removed instanceof PrescriptionItem) {
            tempPrescriptionList.remove(removed);
        } else if (removed instanceof AppointmentService) {
            tempServiceList.remove(removed);
        }

        doctorPanel.getPrescriptionModel().removeRow(selectedRow);
    }

    private void updateBtnStartConsultState() {
        boolean hasSelection = doctorPanel.getTableWaitingList().getSelectedRow() != -1;
        doctorPanel.getBtnStartConsult().setEnabled(selectedAppointment == null && hasSelection);
    }

    private void setBusy(boolean busy) {
        doctorPanel.getBtnSaveRecord().setEnabled(!busy);
        doctorPanel.getBtnAddMedication().setEnabled(!busy);
        doctorPanel.getBtnRemoveSelectedPrescription().setEnabled(!busy);
        doctorPanel.getComboTreatmentService().setEnabled(!busy);
        if (busy) {
            doctorPanel.getBtnStartConsult().setEnabled(false);
        }
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(doctorPanel, message, "Error", JOptionPane.ERROR_MESSAGE);
    }

    private String rootMessage(Throwable ex) {
        Throwable cause = ex.getCause();
        return cause != null ? cause.getMessage() : ex.getMessage();
    }

    public Appointment getSelectedAppointment() {
        return selectedAppointment;
    }

    private static final class WaitingListResult {
        private final List<Appointment> appointments;
        private final List<Object[]> rows;

        private WaitingListResult(List<Appointment> appointments, List<Object[]> rows) {
            this.appointments = appointments;
            this.rows = rows;
        }
    }
}
