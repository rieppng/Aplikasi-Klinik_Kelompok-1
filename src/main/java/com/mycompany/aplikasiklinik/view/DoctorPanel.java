package com.mycompany.aplikasiklinik.view;

import com.mycompany.aplikasiklinik.model.entity.ServiceFee;
import com.mycompany.aplikasiklinik.util.UITheme;
import java.awt.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableColumnModel;

/**
 * Panel utama untuk Dokter.
 */
public class DoctorPanel extends JPanel {

    private final CardLayout leftCardLayout = new CardLayout();
    private final JPanel leftMainPanel = new JPanel(leftCardLayout);

    private final JPanel pnlQueue = new JPanel(new BorderLayout(8, 8));
    private final JTable tableWaitingList = new JTable();
    private DefaultTableModel waitingListModel;
    private final JButton btnStartConsult = new JButton("Mulai Periksa");

    private final JPanel pnlPatientInfo = new JPanel(new GridBagLayout());
    private final JLabel lblInfoName = new JLabel("-");
    private final JLabel lblInfoNik = new JLabel("-");
    private final JLabel lblInfoGender = new JLabel("-");
    private final JLabel lblInfoDob = new JLabel("-");
    private final JLabel lblInfoPhone = new JLabel("-");
    private final JTextArea txtInfoAddress = new JTextArea(3, 20);
    private final JLabel lblInfoWeight = new JLabel("-");
    private final JLabel lblInfoHeight = new JLabel("-");
    private final JLabel lblInfoBloodPressure = new JLabel("-");

    private final JTextArea txtSymptoms = new JTextArea(3, 20);
    private final JTextArea txtDiagnosis = new JTextArea(3, 20);
    private final JTextArea txtTreatment = new JTextArea(3, 20);
    private final JComboBox<ServiceFee> comboTreatmentService = new JComboBox<>();
    private final JTable tablePrescription = new JTable();
    private DefaultTableModel prescriptionModel;

    private final JButton btnRemoveSelectedPrescription = new JButton("Hapus Item Dipilih");
    private final JButton btnSaveRecord = new JButton("Simpan Rekam Medis");
    private final JButton btnAddMedication = new JButton("Tambah Obat");

    public DoctorPanel() {
        setLayout(new BorderLayout());
        setBackground(UITheme.BACKGROUND);
        setBorder(new EmptyBorder(10, 10, 10, 10));

        setupLeftPanel();
        setupRightPanel();

        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, leftMainPanel, buildRightPanel());
        splitPane.setResizeWeight(0.42);
        splitPane.setBorder(null);
        splitPane.setContinuousLayout(true);
        add(splitPane, BorderLayout.CENTER);
        SwingUtilities.invokeLater(() -> splitPane.setDividerLocation(0.42));

        showQueueView();
    }

    private void setupLeftPanel() {
        pnlQueue.setBackground(UITheme.SURFACE);
        pnlQueue.setBorder(UITheme.section("Daftar Tunggu Pasien"));

        waitingListModel = new DefaultTableModel(new Object[]{"No", "Nama Pasien", "Status"}, 0) {
            @Override public boolean isCellEditable(int row, int column) { return false; }
        };
        tableWaitingList.setModel(waitingListModel);
        UITheme.styleTable(tableWaitingList);
        UITheme.applyStatusRenderer(tableWaitingList, 2);

        TableColumnModel cmWait = tableWaitingList.getColumnModel();
        cmWait.getColumn(0).setPreferredWidth(40);
        cmWait.getColumn(0).setMaxWidth(60);
        cmWait.getColumn(1).setPreferredWidth(180);
        cmWait.getColumn(2).setPreferredWidth(110);

        JScrollPane queueScroll = new JScrollPane(tableWaitingList);
        UITheme.styleScrollPane(queueScroll);
        pnlQueue.add(queueScroll, BorderLayout.CENTER);

        JPanel queueAction = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        queueAction.setOpaque(false);
        queueAction.setBorder(new EmptyBorder(8, 0, 0, 0));
        UITheme.stylePrimaryButton(btnStartConsult);
        queueAction.add(btnStartConsult);
        pnlQueue.add(queueAction, BorderLayout.SOUTH);

        pnlPatientInfo.setBackground(UITheme.SURFACE);
        pnlPatientInfo.setBorder(UITheme.section("Informasi Pasien"));
        setupPatientInfoLayout();

        leftMainPanel.setOpaque(false);
        leftMainPanel.add(pnlQueue, "QUEUE");
        leftMainPanel.add(pnlPatientInfo, "INFO");
    }

    private JPanel buildRightPanel() {
        JPanel rightPanel = new JPanel(new BorderLayout(8, 8));
        rightPanel.setBackground(UITheme.BACKGROUND);

        JPanel inputPanel = new JPanel(new GridBagLayout());
        inputPanel.setBackground(UITheme.SURFACE);
        inputPanel.setBorder(UITheme.section("Data Pemeriksaan"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 6, 6, 6);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;

        configureTextArea(txtSymptoms);
        configureTextArea(txtDiagnosis);
        configureTextArea(txtTreatment);
        UITheme.styleComboBox(comboTreatmentService);

        addFormRow(inputPanel, gbc, 0, "Keluhan/Gejala:", new JScrollPane(txtSymptoms));
        addFormRow(inputPanel, gbc, 1, "Diagnosa:", new JScrollPane(txtDiagnosis));
        addFormRow(inputPanel, gbc, 2, "Tindakan (Catatan):", new JScrollPane(txtTreatment));
        addFormRow(inputPanel, gbc, 3, "Pilih Layanan:", comboTreatmentService);

        JPanel prescriptionPanel = new JPanel(new BorderLayout(8, 8));
        prescriptionPanel.setBackground(UITheme.SURFACE);
        prescriptionPanel.setBorder(UITheme.section("Resep & Tindakan"));

        prescriptionModel = new DefaultTableModel(new Object[]{"Jenis", "Nama", "Qty", "Harga", "Subtotal", "Aturan Pakai"}, 0) {
            @Override public boolean isCellEditable(int row, int column) { return false; }
        };
        tablePrescription.setModel(prescriptionModel);
        UITheme.styleTable(tablePrescription);
        UITheme.applyCurrencyRenderer(tablePrescription, 3);
        UITheme.applyCurrencyRenderer(tablePrescription, 4);

        TableColumnModel cmPres = tablePrescription.getColumnModel();
        cmPres.getColumn(0).setPreferredWidth(90);
        cmPres.getColumn(1).setPreferredWidth(160);
        cmPres.getColumn(2).setPreferredWidth(40);
        cmPres.getColumn(2).setMaxWidth(60);
        cmPres.getColumn(3).setPreferredWidth(90);
        cmPres.getColumn(4).setPreferredWidth(90);
        cmPres.getColumn(5).setPreferredWidth(160);

        JScrollPane rxScroll = new JScrollPane(tablePrescription);
        UITheme.styleScrollPane(rxScroll);
        prescriptionPanel.add(rxScroll, BorderLayout.CENTER);

        JPanel prescriptionButtonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        prescriptionButtonPanel.setOpaque(false);
        UITheme.styleDangerButton(btnRemoveSelectedPrescription);
        prescriptionButtonPanel.add(btnRemoveSelectedPrescription);
        prescriptionPanel.add(prescriptionButtonPanel, BorderLayout.SOUTH);

        JPanel mainActionPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        mainActionPanel.setOpaque(false);
        UITheme.styleSecondaryButton(btnAddMedication);
        UITheme.stylePrimaryButton(btnSaveRecord);
        mainActionPanel.add(btnAddMedication);
        mainActionPanel.add(btnSaveRecord);

        JPanel south = new JPanel(new BorderLayout());
        south.setOpaque(false);
        south.add(prescriptionPanel, BorderLayout.CENTER);
        south.add(mainActionPanel, BorderLayout.SOUTH);

        rightPanel.add(inputPanel, BorderLayout.NORTH);
        rightPanel.add(south, BorderLayout.CENTER);
        return rightPanel;
    }

    private void setupRightPanel() {
        // layout dibangun di buildRightPanel()
    }

    private void configureTextArea(JTextArea area) {
        UITheme.styleTextArea(area);
        area.setRows(3);
    }

    private void addFormRow(JPanel panel, GridBagConstraints gbc, int row, String label, Component field) {
        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.weightx = 0;
        gbc.gridwidth = 1;
        JLabel lbl = new JLabel(label);
        lbl.setFont(UITheme.FONT_BODY);
        panel.add(lbl, gbc);

        gbc.gridx = 1;
        gbc.weightx = 1;
        panel.add(field, gbc);
    }

    private void setupPatientInfoLayout() {
        txtInfoAddress.setEditable(false);
        txtInfoAddress.setBackground(UITheme.SURFACE_ALT);
        txtInfoAddress.setLineWrap(true);
        txtInfoAddress.setWrapStyleWord(true);
        txtInfoAddress.setFont(UITheme.FONT_BODY);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 6, 6, 6);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;

        addInfoRow(gbc, 0, "Nama:", lblInfoName, true);
        addInfoRow(gbc, 1, "NIK:", lblInfoNik, false);
        addInfoRow(gbc, 2, "Jenis Kelamin:", lblInfoGender, false);
        addInfoRow(gbc, 3, "Tanggal Lahir:", lblInfoDob, false);
        addInfoRow(gbc, 4, "No. HP:", lblInfoPhone, false);

        gbc.gridx = 0; gbc.gridy = 5; gbc.weightx = 0;
        pnlPatientInfo.add(new JLabel("Alamat:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1;
        JScrollPane addressScroll = new JScrollPane(txtInfoAddress);
        UITheme.styleScrollPane(addressScroll);
        pnlPatientInfo.add(addressScroll, gbc);

        gbc.gridx = 0; gbc.gridy = 6; gbc.gridwidth = 2;
        pnlPatientInfo.add(new JSeparator(), gbc);
        gbc.gridwidth = 1;

        JLabel lblVital = new JLabel("Tanda Vital (Saat Pendaftaran)");
        lblVital.setFont(UITheme.FONT_SUBHEADING);
        lblVital.setForeground(UITheme.PRIMARY_DARK);
        gbc.gridx = 0; gbc.gridy = 7; gbc.gridwidth = 2;
        pnlPatientInfo.add(lblVital, gbc);
        gbc.gridwidth = 1;

        addInfoRow(gbc, 8, "Berat (kg):", lblInfoWeight, false);
        addInfoRow(gbc, 9, "Tinggi (cm):", lblInfoHeight, false);
        addInfoRow(gbc, 10, "Tekanan Darah:", lblInfoBloodPressure, false);

        gbc.gridy = 11; gbc.weighty = 1.0;
        pnlPatientInfo.add(new JLabel(), gbc);
    }

    private void addInfoRow(GridBagConstraints gbc, int row, String label, JLabel value, boolean bold) {
        gbc.gridx = 0; gbc.gridy = row; gbc.weightx = 0;
        JLabel lbl = new JLabel(label);
        lbl.setFont(UITheme.FONT_BODY);
        pnlPatientInfo.add(lbl, gbc);
        gbc.gridx = 1; gbc.weightx = 1;
        value.setFont(bold ? UITheme.FONT_HEADING : UITheme.FONT_BODY);
        value.setForeground(UITheme.TEXT);
        pnlPatientInfo.add(value, gbc);
    }

    public void showQueueView() { leftCardLayout.show(leftMainPanel, "QUEUE"); }
    public void showPatientInfoView() { leftCardLayout.show(leftMainPanel, "INFO"); }

    public void setPatientInfo(String name, String nik, String gender, String dob, String phone, String address, String weight, String height, String bp) {
        lblInfoName.setText(name);
        lblInfoNik.setText(nik);
        lblInfoGender.setText("L".equals(gender) ? "Laki-laki" : "Perempuan");
        lblInfoDob.setText(dob);
        lblInfoPhone.setText(phone);
        txtInfoAddress.setText(address);
        lblInfoWeight.setText(weight);
        lblInfoHeight.setText(height);
        lblInfoBloodPressure.setText(bp == null ? "-" : bp);
    }

    public void clearForm() {
        txtSymptoms.setText("");
        txtDiagnosis.setText("");
        txtTreatment.setText("");
        prescriptionModel.setRowCount(0);
        comboTreatmentService.setSelectedIndex(-1);
    }

    public JTable getTableWaitingList() { return tableWaitingList; }
    public DefaultTableModel getWaitingListModel() { return waitingListModel; }
    public JButton getBtnStartConsult() { return btnStartConsult; }
    public String getSymptoms() { return txtSymptoms.getText(); }
    public String getDiagnosis() { return txtDiagnosis.getText(); }
    public String getTreatment() { return txtTreatment.getText(); }
    public JComboBox<ServiceFee> getComboTreatmentService() { return comboTreatmentService; }
    public JButton getBtnRemoveSelectedPrescription() { return btnRemoveSelectedPrescription; }
    public JButton getBtnAddMedication() { return btnAddMedication; }
    public DefaultTableModel getPrescriptionModel() { return prescriptionModel; }
    public JButton getBtnSaveRecord() { return btnSaveRecord; }
    public JTextArea getTxtSymptoms() { return txtSymptoms; }
    public JTextArea getTxtDiagnosis() { return txtDiagnosis; }
    public JTextArea getTxtTreatment() { return txtTreatment; }
    public JTable getTablePrescription() { return tablePrescription; }
}
