package com.mycompany.aplikasiklinik.controller;

import com.mycompany.aplikasiklinik.model.dao.AppointmentDAO;
import com.mycompany.aplikasiklinik.model.dao.MedicationDAO;
import com.mycompany.aplikasiklinik.model.dao.PatientDAO;
import com.mycompany.aplikasiklinik.model.dao.PrescriptionItemDAO;
import com.mycompany.aplikasiklinik.model.db.DataAccessException;
import com.mycompany.aplikasiklinik.model.db.DatabaseConnection;
import com.mycompany.aplikasiklinik.model.entity.Appointment;
import com.mycompany.aplikasiklinik.model.entity.Medication;
import com.mycompany.aplikasiklinik.model.entity.Patient;
import com.mycompany.aplikasiklinik.model.entity.PrescriptionItem;
import com.mycompany.aplikasiklinik.view.InventoryPanel;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutionException;
import javax.swing.JOptionPane;
import javax.swing.SwingWorker;
import javax.swing.Timer;
import javax.swing.event.ListSelectionEvent;
import javax.swing.table.DefaultTableModel;

/**
 * Controller untuk inventaris Apotek (Obat) dan pemrosesan resep.
 */
public class InventoryController {
    private final InventoryPanel inventoryPanel;
    private final MedicationDAO medicationDAO;
    private final PrescriptionItemDAO prescriptionItemDAO;
    private final AppointmentDAO appointmentDAO;
    private final PatientDAO patientDAO;

    private Medication selectedMedication;
    private Timer refreshTimer;
    private final int REFRESH_INTERVAL_MS = 5000;
    private boolean incomingLoading;
    private boolean busy;

    public InventoryController(InventoryPanel inventoryPanel) {
        this.inventoryPanel = inventoryPanel;
        this.medicationDAO = new MedicationDAO();
        this.prescriptionItemDAO = new PrescriptionItemDAO();
        this.appointmentDAO = new AppointmentDAO();
        this.patientDAO = new PatientDAO();

        loadMedicationTable();
        loadIncomingPrescriptionTable();
        startAutoRefresh();

        this.inventoryPanel.getBtnAddMed().addActionListener(e -> addMedication());
        this.inventoryPanel.getBtnUpdateMed().addActionListener(e -> updateMedication());
        this.inventoryPanel.getBtnDeleteMed().addActionListener(e -> deleteMedication());
        this.inventoryPanel.getBtnProcessPrescription().addActionListener(e -> processIncomingPrescriptions());
        this.inventoryPanel.getTableInventory().getSelectionModel()
                .addListSelectionListener(this::tableSelectionChanged);
    }

    private void startAutoRefresh() {
        refreshTimer = new Timer(REFRESH_INTERVAL_MS, e -> {
            if (!busy) {
                loadIncomingPrescriptionTable();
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
     * Memuat daftar resep PENDING ke tabel.
     */
    public void loadIncomingPrescriptionTable() {
        if (incomingLoading || busy) {
            return;
        }
        incomingLoading = true;

        new SwingWorker<List<Object[]>, Void>() {
            @Override
            protected List<Object[]> doInBackground() {
                List<Object[]> rows = new ArrayList<>();
                List<PrescriptionItem> pendingItems = prescriptionItemDAO.getPendingPrescriptions();

                for (PrescriptionItem item : pendingItems) {
                    Medication med = medicationDAO.getMedicationById(item.getMedicationId());
                    String medicationName = (med != null) ? med.getName() : "Obat Tidak Ditemukan";

                    String patientName = "Pasien Tidak Dikenal";
                    int appointmentId = prescriptionItemDAO.getAppointmentIdByMedicalRecordId(item.getMedicalRecordId());
                    if (appointmentId != -1) {
                        Appointment app = appointmentDAO.getAppointmentById(appointmentId);
                        if (app != null) {
                            Patient patient = patientDAO.getPatientById(app.getPatientId());
                            if (patient != null) {
                                patientName = patient.getName();
                            }
                        }
                    }

                    rows.add(new Object[]{
                        item.getId(),
                        medicationName,
                        item.getQuantity(),
                        item.getInstructions(),
                        patientName,
                        item.getMedicalRecordId()
                    });
                }
                return rows;
            }

            @Override
            protected void done() {
                try {
                    List<Object[]> rows = get();
                    DefaultTableModel model = inventoryPanel.getIncomingPrescriptionModel();
                    model.setRowCount(0);
                    for (Object[] row : rows) {
                        model.addRow(row);
                    }
                } catch (ExecutionException ex) {
                    stopAutoRefresh();
                    showError("Gagal memuat resep masuk:\n" + rootMessage(ex));
                } catch (InterruptedException ex) {
                    Thread.currentThread().interrupt();
                } finally {
                    incomingLoading = false;
                }
            }
        }.execute();
    }

    /**
     * Memproses resep yang dipilih secara transaksional.
     * Stok, status resep, dan status appointment berubah bersama atau tidak sama sekali.
     */
    private void processIncomingPrescriptions() {
        DefaultTableModel incomingModel = inventoryPanel.getIncomingPrescriptionModel();
        int selectedRow = inventoryPanel.getTableIncomingPrescription().getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(inventoryPanel,
                    "Pilih baris resep yang akan diproses.", "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }

        final int medicalRecordId = (int) incomingModel.getValueAt(selectedRow, 5);
        final String patientName = String.valueOf(incomingModel.getValueAt(selectedRow, 4));

        final List<PrescriptionItem> itemsToProcess;
        try {
            itemsToProcess = prescriptionItemDAO.getPrescriptionItemsByMedicalRecordId(medicalRecordId);
        } catch (DataAccessException ex) {
            showError("Gagal mengambil item resep:\n" + ex.getMessage());
            return;
        }

        if (itemsToProcess == null || itemsToProcess.isEmpty()) {
            JOptionPane.showMessageDialog(inventoryPanel, "Tidak ditemukan item resep.",
                    "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(inventoryPanel,
                "Proses " + itemsToProcess.size() + " item resep untuk Pasien: " + patientName + "?",
                "Konfirmasi Apoteker", JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        setBusy(true);
        new SwingWorker<Integer, Void>() {
            @Override
            protected Integer doInBackground() throws Exception {
                Connection conn = null;
                try {
                    conn = DatabaseConnection.beginTransaction();
                    int processed = 0;

                    for (PrescriptionItem item : itemsToProcess) {
                        if (!"PENDING".equals(item.getStatus())) {
                            continue;
                        }
                        if (!medicationDAO.updateStock(conn, item.getMedicationId(), item.getQuantity())) {
                            throw new SQLException("Stok obat ID " + item.getMedicationId()
                                    + " tidak mencukupi atau obat tidak ditemukan.");
                        }
                        if (!prescriptionItemDAO.updateStatus(conn, item.getId(), "PROCESSED")) {
                            throw new SQLException("Gagal memperbarui status item resep ID " + item.getId() + ".");
                        }
                        processed++;
                    }

                    if (processed == 0) {
                        throw new SQLException("Tidak ada item resep berstatus PENDING untuk diproses.");
                    }

                    int appointmentId = prescriptionItemDAO.getAppointmentIdByMedicalRecordId(conn, medicalRecordId);
                    if (appointmentId != -1
                            && !appointmentDAO.updateStatus(conn, appointmentId, "IN_CASHIER")) {
                        throw new SQLException("Gagal memperbarui status pasien ke kasir.");
                    }

                    conn.commit();
                    return processed;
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
                    int processed = get();
                    JOptionPane.showMessageDialog(inventoryPanel,
                            processed + " item resep untuk " + patientName + " selesai diproses.",
                            "Sukses", JOptionPane.INFORMATION_MESSAGE);
                } catch (ExecutionException ex) {
                    showError("Gagal memproses resep:\n" + rootMessage(ex));
                } catch (InterruptedException ex) {
                    Thread.currentThread().interrupt();
                    showError("Pemrosesan resep dibatalkan.");
                } finally {
                    setBusy(false);
                    loadMedicationTable();
                    loadIncomingPrescriptionTable();
                }
            }
        }.execute();
    }

    private void loadMedicationTable() {
        try {
            DefaultTableModel model = inventoryPanel.getInventoryModel();
            model.setRowCount(0);
            List<Medication> meds = medicationDAO.getAllMedications();
            for (Medication med : meds) {
                model.addRow(new Object[]{med.getId(), med.getName(), med.getCategory(),
                    med.getStockQuantity(), med.getPrice()});
            }
        } catch (DataAccessException ex) {
            showError("Gagal memuat daftar obat:\n" + ex.getMessage());
        }
    }

    private void tableSelectionChanged(ListSelectionEvent e) {
        if (e.getValueIsAdjusting()) {
            return;
        }
        int row = inventoryPanel.getTableInventory().getSelectedRow();
        if (row != -1) {
            DefaultTableModel model = inventoryPanel.getInventoryModel();
            selectedMedication = new Medication(
                    (int) model.getValueAt(row, 0),
                    (String) model.getValueAt(row, 1),
                    (String) model.getValueAt(row, 2),
                    (int) model.getValueAt(row, 3),
                    (double) model.getValueAt(row, 4)
            );

            inventoryPanel.getTxtMedName().setText(selectedMedication.getName());
            inventoryPanel.getComboCategory().setSelectedItem(selectedMedication.getCategory());
            inventoryPanel.getSpinStock().setValue(selectedMedication.getStockQuantity());
            inventoryPanel.getTxtPrice().setText(String.valueOf(selectedMedication.getPrice()));

            inventoryPanel.getBtnUpdateMed().setEnabled(true);
            inventoryPanel.getBtnDeleteMed().setEnabled(true);
        } else {
            selectedMedication = null;
            inventoryPanel.getBtnUpdateMed().setEnabled(false);
            inventoryPanel.getBtnDeleteMed().setEnabled(false);
        }
    }

    private void addMedication() {
        try {
            String medName = inventoryPanel.getMedName().trim();
            String category = inventoryPanel.getCategory();
            int stock = inventoryPanel.getStock();
            double price = Double.parseDouble(inventoryPanel.getPrice().trim());

            if (medName.isEmpty() || price <= 0 || stock < 0) {
                JOptionPane.showMessageDialog(inventoryPanel, "Nama, stok, dan harga harus valid!",
                        "Validasi", JOptionPane.WARNING_MESSAGE);
                return;
            }

            Medication newMed = new Medication(0, medName, category, stock, price);
            if (medicationDAO.addMedication(newMed)) {
                JOptionPane.showMessageDialog(inventoryPanel, "Obat berhasil ditambahkan!");
                inventoryPanel.clearForm();
                loadMedicationTable();
            } else {
                showError("Gagal menambahkan obat.");
            }
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(inventoryPanel, "Harga harus angka!",
                    "Validasi", JOptionPane.WARNING_MESSAGE);
        } catch (DataAccessException ex) {
            showError("Gagal menambahkan obat:\n" + ex.getMessage());
        }
    }

    private void updateMedication() {
        if (selectedMedication == null) {
            JOptionPane.showMessageDialog(inventoryPanel, "Pilih obat yang akan diubah.");
            return;
        }
        try {
            String medName = inventoryPanel.getMedName().trim();
            double price = Double.parseDouble(inventoryPanel.getPrice().trim());
            int stock = inventoryPanel.getStock();

            if (medName.isEmpty() || price <= 0 || stock < 0) {
                JOptionPane.showMessageDialog(inventoryPanel, "Nama, stok, dan harga harus valid!",
                        "Validasi", JOptionPane.WARNING_MESSAGE);
                return;
            }

            Medication updatedMed = new Medication(
                    selectedMedication.getId(), medName, inventoryPanel.getCategory(), stock, price);

            if (medicationDAO.updateMedication(updatedMed)) {
                JOptionPane.showMessageDialog(inventoryPanel, "Data obat diupdate!");
                inventoryPanel.clearForm();
                loadMedicationTable();
                selectedMedication = null;
            } else {
                showError("Gagal memperbarui obat.");
            }
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(inventoryPanel, "Harga harus angka!",
                    "Validasi", JOptionPane.WARNING_MESSAGE);
        } catch (DataAccessException ex) {
            showError("Gagal memperbarui obat:\n" + ex.getMessage());
        }
    }

    private void deleteMedication() {
        if (selectedMedication == null) {
            JOptionPane.showMessageDialog(inventoryPanel, "Pilih obat yang akan dihapus.");
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(inventoryPanel,
                "Hapus obat " + selectedMedication.getName() + "?", "Konfirmasi", JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            if (medicationDAO.deleteMedication(selectedMedication.getId())) {
                JOptionPane.showMessageDialog(inventoryPanel, "Obat dihapus!");
                inventoryPanel.clearForm();
                loadMedicationTable();
                selectedMedication = null;
            } else {
                showError("Gagal menghapus obat.");
            }
        } catch (DataAccessException ex) {
            showError("Gagal menghapus obat:\n" + ex.getMessage());
        }
    }

    private void setBusy(boolean busy) {
        this.busy = busy;
        inventoryPanel.getBtnAddMed().setEnabled(!busy);
        inventoryPanel.getBtnUpdateMed().setEnabled(!busy && selectedMedication != null);
        inventoryPanel.getBtnDeleteMed().setEnabled(!busy && selectedMedication != null);
        inventoryPanel.getBtnProcessPrescription().setEnabled(!busy);
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(inventoryPanel, message, "Error", JOptionPane.ERROR_MESSAGE);
    }

    private String rootMessage(Throwable ex) {
        Throwable cause = ex.getCause();
        return cause != null ? cause.getMessage() : ex.getMessage();
    }
}
