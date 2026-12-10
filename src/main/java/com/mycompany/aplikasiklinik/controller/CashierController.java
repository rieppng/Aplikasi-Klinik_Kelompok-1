package com.mycompany.aplikasiklinik.controller;

import com.itextpdf.kernel.pdf.PdfDocument;
import com.itextpdf.kernel.pdf.PdfWriter;
import com.itextpdf.layout.Document;
import com.itextpdf.layout.element.Paragraph;
import com.itextpdf.layout.properties.TextAlignment;
import com.mycompany.aplikasiklinik.model.dao.AppointmentDAO;
import com.mycompany.aplikasiklinik.model.dao.BillDAO;
import com.mycompany.aplikasiklinik.model.dao.PatientDAO;
import com.mycompany.aplikasiklinik.model.dao.UserDAO;
import com.mycompany.aplikasiklinik.model.db.DataAccessException;
import com.mycompany.aplikasiklinik.model.db.DatabaseConnection;
import com.mycompany.aplikasiklinik.model.entity.Appointment;
import com.mycompany.aplikasiklinik.model.entity.Bill;
import com.mycompany.aplikasiklinik.model.entity.Patient;
import com.mycompany.aplikasiklinik.model.entity.User;
import com.mycompany.aplikasiklinik.view.CashierPanel;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutionException;
import javax.swing.JOptionPane;
import javax.swing.SwingWorker;
import javax.swing.Timer;
import javax.swing.event.ListSelectionEvent;
import javax.swing.table.DefaultTableModel;

/**
 * Controller untuk fitur Kasir: daftar tagihan, pembayaran, dan kwitansi PDF.
 */
public class CashierController {

    private final CashierPanel cashierPanel;
    private final BillDAO billDAO;
    private final PatientDAO patientDAO;
    private final UserDAO userDAO;
    private final AppointmentDAO appointmentDAO;

    private Bill selectedBill;
    private Timer refreshTimer;
    private final int REFRESH_INTERVAL_MS = 8000;
    private boolean refreshInProgress;

    public CashierController(CashierPanel cashierPanel) {
        this.cashierPanel = cashierPanel;
        this.billDAO = new BillDAO();
        this.patientDAO = new PatientDAO();
        this.userDAO = new UserDAO();
        this.appointmentDAO = new AppointmentDAO();

        loadAllBills();

        this.cashierPanel.getBtnRefresh().addActionListener(e -> loadAllBills());
        this.cashierPanel.getBtnPay().addActionListener(e -> processPayment());
        this.cashierPanel.getBtnPrintReceipt().addActionListener(e -> printReceiptAsPdf());
        this.cashierPanel.getTableAllBills().getSelectionModel()
                .addListSelectionListener(this::tableSelectionChanged);

        startAutoRefresh();
    }

    private void startAutoRefresh() {
        refreshTimer = new Timer(REFRESH_INTERVAL_MS, e -> loadAllBills());
        refreshTimer.start();
    }

    public void stopAutoRefresh() {
        if (refreshTimer != null) {
            refreshTimer.stop();
        }
    }

    /**
     * Memuat ulang semua tagihan secara asinkron dan mempertahankan seleksi baris.
     */
    public void loadAllBills() {
        if (refreshInProgress) {
            return;
        }
        refreshInProgress = true;

        final int selectedBillId = getSelectedBillId();

        new SwingWorker<List<Object[]>, Void>() {
            @Override
            protected List<Object[]> doInBackground() {
                List<Object[]> rows = new ArrayList<>();
                List<Bill> allBills = billDAO.getAllBills();

                for (Bill bill : allBills) {
                    Appointment app = appointmentDAO.getAppointmentById(bill.getAppointmentId());
                    String patientName = "Unknown";
                    String doctorName = "Unknown";

                    if (app != null) {
                        Patient patient = patientDAO.getPatientById(app.getPatientId());
                        User doctor = userDAO.getUserById(app.getDoctorId());
                        patientName = (patient != null) ? patient.getName() : "Error (ID: " + app.getPatientId() + ")";
                        doctorName = (doctor != null) ? doctor.getFullName() : "Error (ID: " + app.getDoctorId() + ")";
                    }

                    String statusStr = bill.isPaid() ? "LUNAS" : "BELUM DIBAYAR";
                    rows.add(new Object[]{bill.getId(), patientName, doctorName, bill.getTotalAmount(), statusStr});
                }
                return rows;
            }

            @Override
            protected void done() {
                try {
                    List<Object[]> rows = get();
                    DefaultTableModel model = cashierPanel.getAllBillsModel();
                    model.setRowCount(0);
                    for (Object[] row : rows) {
                        model.addRow(row);
                    }
                    restoreSelection(model, selectedBillId);
                } catch (ExecutionException ex) {
                    stopAutoRefresh();
                    showError("Gagal memuat tagihan:\n" + rootMessage(ex));
                } catch (InterruptedException ex) {
                    Thread.currentThread().interrupt();
                } finally {
                    refreshInProgress = false;
                }
            }
        }.execute();
    }

    private int getSelectedBillId() {
        int selectedRow = cashierPanel.getTableAllBills().getSelectedRow();
        if (selectedRow == -1) {
            return -1;
        }
        try {
            return (int) cashierPanel.getAllBillsModel().getValueAt(selectedRow, 0);
        } catch (RuntimeException e) {
            return -1;
        }
    }

    private void restoreSelection(DefaultTableModel model, int selectedBillId) {
        if (selectedBillId == -1) {
            return;
        }
        for (int i = 0; i < model.getRowCount(); i++) {
            if ((int) model.getValueAt(i, 0) == selectedBillId) {
                cashierPanel.getTableAllBills().setRowSelectionInterval(i, i);
                cashierPanel.getTableAllBills().scrollRectToVisible(
                        cashierPanel.getTableAllBills().getCellRect(i, 0, true));
                return;
            }
        }
    }

    private void tableSelectionChanged(ListSelectionEvent e) {
        if (e.getValueIsAdjusting()) {
            return;
        }
        int row = cashierPanel.getTableAllBills().getSelectedRow();
        if (row == -1) {
            return;
        }

        try {
            int billId = (int) cashierPanel.getAllBillsModel().getValueAt(row, 0);
            selectedBill = billDAO.getBillById(billId);

            if (selectedBill == null) {
                return;
            }

            Appointment app = appointmentDAO.getAppointmentById(selectedBill.getAppointmentId());
            Patient patient = null;
            User doctor = null;
            if (app != null) {
                patient = patientDAO.getPatientById(app.getPatientId());
                doctor = userDAO.getUserById(app.getDoctorId());
            }

            cashierPanel.getTxtBillDetails().setText(buildBillDetailsString(selectedBill, patient, doctor));
            cashierPanel.setTotalLabel(selectedBill.getTotalAmount());
            cashierPanel.updateActionButtons(selectedBill.isPaid());
        } catch (DataAccessException ex) {
            showError("Gagal memuat detail tagihan:\n" + ex.getMessage());
        }
    }

    /**
     * Memproses pembayaran dan menutup kunjungan (COMPLETED) dalam satu transaksi.
     */
    private void processPayment() {
        if (selectedBill == null) {
            JOptionPane.showMessageDialog(cashierPanel, "Pilih tagihan yang akan dibayar dari tabel!");
            return;
        }
        if (selectedBill.isPaid()) {
            JOptionPane.showMessageDialog(cashierPanel, "Tagihan ini sudah lunas.");
            return;
        }

        final double totalAmount = selectedBill.getTotalAmount();
        String inputStr = JOptionPane.showInputDialog(cashierPanel,
                "Total Tagihan: Rp " + String.format("%,.0f", totalAmount)
                        + "\n\nMasukkan Jumlah Uang Pasien (Rp):",
                "Input Pembayaran", JOptionPane.QUESTION_MESSAGE);

        if (inputStr == null || inputStr.trim().isEmpty()) {
            return;
        }

        final double moneyTendered;
        try {
            moneyTendered = Double.parseDouble(inputStr.trim().replace(",", ""));
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(cashierPanel, "Masukkan nominal angka yang valid!",
                    "Error Input", JOptionPane.ERROR_MESSAGE);
            return;
        }

        if (moneyTendered < totalAmount) {
            JOptionPane.showMessageDialog(cashierPanel,
                    "Uang pembayaran kurang!\nKurang: Rp " + String.format("%,.0f", (totalAmount - moneyTendered)),
                    "Pembayaran Gagal", JOptionPane.WARNING_MESSAGE);
            return;
        }

        final double change = moneyTendered - totalAmount;
        int confirm = JOptionPane.showConfirmDialog(cashierPanel,
                "Total: Rp " + String.format("%,.0f", totalAmount)
                        + "\nBayar: Rp " + String.format("%,.0f", moneyTendered)
                        + "\n\nKEMBALIAN: Rp " + String.format("%,.0f", change)
                        + "\n\nProses transaksi ini?",
                "Konfirmasi Pembayaran", JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        final int billId = selectedBill.getId();
        final int appointmentId = selectedBill.getAppointmentId();

        setBusy(true);
        new SwingWorker<Void, Void>() {
            @Override
            protected Void doInBackground() throws Exception {
                Connection conn = null;
                try {
                    conn = DatabaseConnection.beginTransaction();

                    if (!billDAO.markAsPaid(conn, billId)) {
                        throw new SQLException("Tagihan sudah lunas atau gagal diperbarui.");
                    }
                    if (appointmentId > 0
                            && !appointmentDAO.updateStatus(conn, appointmentId, "COMPLETED")) {
                        throw new SQLException("Gagal menutup kunjungan pasien.");
                    }

                    conn.commit();
                    return null;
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
                    get();
                    JOptionPane.showMessageDialog(cashierPanel,
                            "Transaksi Berhasil!\n\nKembalian: Rp " + String.format("%,.0f", change),
                            "Sukses", JOptionPane.INFORMATION_MESSAGE);
                    selectedBill = null;
                    cashierPanel.clearBillDetails();
                    loadAllBills();
                } catch (ExecutionException ex) {
                    showError("Gagal memproses pembayaran:\n" + rootMessage(ex));
                } catch (InterruptedException ex) {
                    Thread.currentThread().interrupt();
                    showError("Pembayaran dibatalkan.");
                } finally {
                    setBusy(false);
                }
            }
        }.execute();
    }

    /**
     * Mencetak kwitansi PDF. Penulisan file dilakukan di background agar EDT tidak freeze.
     */
    private void printReceiptAsPdf() {
        if (selectedBill == null) {
            JOptionPane.showMessageDialog(cashierPanel, "Pilih tagihan lunas dari tabel untuk dicetak.");
            return;
        }
        if (!selectedBill.isPaid()) {
            JOptionPane.showMessageDialog(cashierPanel, "Tagihan belum dibayar. Tidak bisa dicetak.");
            return;
        }

        final Bill bill = selectedBill;
        Appointment app = appointmentDAO.getAppointmentById(bill.getAppointmentId());
        Patient patient = (app != null) ? patientDAO.getPatientById(app.getPatientId()) : null;
        User doctor = (app != null) ? userDAO.getUserById(app.getDoctorId()) : null;

        String patientName = (patient != null) ? patient.getName() : "Pasien_Tidak_Ditemukan";
        String patientNik = (patient != null) ? patient.getNik() : "NIK_Tidak_Ditemukan";
        String paymentDateStr = bill.getPaymentDate() != null
                ? bill.getPaymentDate().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"))
                : "Tanggal_Error";

        String fileName = patientName.replaceAll("[^a-zA-Z0-9.-]", "_") + "_"
                + patientNik.replaceAll("[^a-zA-Z0-9.-]", "_") + "_"
                + paymentDateStr + ".pdf";

        javax.swing.JFileChooser fileChooser = new javax.swing.JFileChooser();
        fileChooser.setDialogTitle("Simpan Kwitansi sebagai PDF");
        fileChooser.setSelectedFile(new java.io.File(fileName));
        int userSelection = fileChooser.showSaveDialog(cashierPanel);

        if (userSelection != javax.swing.JFileChooser.APPROVE_OPTION) {
            return;
        }

        java.io.File fileToSave = fileChooser.getSelectedFile();
        String filePath = fileToSave.getAbsolutePath();
        if (!filePath.toLowerCase().endsWith(".pdf")) {
            filePath += ".pdf";
        }
        final String finalPath = filePath;
        final Patient finalPatient = patient;
        final User finalDoctor = doctor;

        setBusy(true);
        new SwingWorker<Void, Void>() {
            @Override
            protected Void doInBackground() throws Exception {
                try (PdfWriter writer = new PdfWriter(finalPath);
                     PdfDocument pdfDoc = new PdfDocument(writer);
                     Document document = new Document(pdfDoc)) {

                    document.add(new Paragraph("KWITANSI PEMBAYARAN")
                            .setTextAlignment(TextAlignment.CENTER)
                            .setFontSize(18)
                            .setBold());
                    document.add(new Paragraph("\n"));
                    document.add(new Paragraph(buildBillDetailsString(bill, finalPatient, finalDoctor)));
                }
                return null;
            }

            @Override
            protected void done() {
                try {
                    get();
                    JOptionPane.showMessageDialog(cashierPanel,
                            "Kwitansi berhasil disimpan sebagai PDF di:\n" + finalPath,
                            "Berhasil", JOptionPane.INFORMATION_MESSAGE);
                } catch (ExecutionException ex) {
                    showError("Gagal menyimpan file PDF:\n" + rootMessage(ex));
                } catch (InterruptedException ex) {
                    Thread.currentThread().interrupt();
                    showError("Pencetakan dibatalkan.");
                } finally {
                    setBusy(false);
                }
            }
        }.execute();
    }

    private String buildBillDetailsString(Bill bill, Patient patient, User doctor) {
        StringBuilder sb = new StringBuilder();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

        sb.append("=== KWITANSI PEMBAYARAN ===\n\n");
        sb.append("ID Tagihan: ").append(bill.getId()).append("\n");

        if (bill.isPaid() && bill.getPaymentDate() != null) {
            sb.append("Tanggal Pembayaran: ").append(bill.getPaymentDate().format(formatter)).append("\n\n");
        }

        if (patient != null) {
            sb.append("--- DETAIL PASIEN ---\n");
            sb.append("Nama: ").append(patient.getName()).append("\n");
            sb.append("NIK: ").append(patient.getNik()).append("\n");
            sb.append("Alamat: ").append(patient.getAddress()).append("\n");
            sb.append("No. HP: ").append(patient.getPhoneNumber()).append("\n\n");
        }

        if (doctor != null) {
            sb.append("--- DETAIL DOKTER ---\n");
            sb.append("Nama Dokter: ").append(doctor.getFullName()).append("\n\n");
        }

        sb.append("--- RINCIAN BIAYA ---\n");
        sb.append("Biaya Obat: Rp ").append(String.format("%,.0f", bill.getTotalMedicationCost())).append("\n");
        sb.append("Biaya Tindakan: Rp ").append(String.format("%,.0f", bill.getTotalServiceCost())).append("\n");
        sb.append("Biaya Konsultasi: Rp ").append(String.format("%,.0f", bill.getConsultationFee())).append("\n");
        sb.append("-------------------------\n");
        sb.append("TOTAL: Rp ").append(String.format("%,.0f", bill.getTotalAmount())).append("\n\n");
        sb.append("Status Pembayaran: ").append(bill.isPaid() ? "LUNAS" : "BELUM DIBAYAR");

        return sb.toString();
    }

    private void setBusy(boolean busy) {
        cashierPanel.getBtnPay().setEnabled(!busy && selectedBill != null && !selectedBill.isPaid());
        cashierPanel.getBtnPrintReceipt().setEnabled(!busy && selectedBill != null && selectedBill.isPaid());
        cashierPanel.getBtnRefresh().setEnabled(!busy);
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(cashierPanel, message, "Error", JOptionPane.ERROR_MESSAGE);
    }

    private String rootMessage(Throwable ex) {
        Throwable cause = ex.getCause();
        return cause != null ? cause.getMessage() : ex.getMessage();
    }
}
