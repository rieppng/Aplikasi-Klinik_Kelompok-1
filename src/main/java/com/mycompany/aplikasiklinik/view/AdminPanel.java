package com.mycompany.aplikasiklinik.view;

import com.mycompany.aplikasiklinik.model.entity.MedicalSpecialty;
import com.mycompany.aplikasiklinik.util.UITheme;
import java.awt.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

/**
 * Panel Administrator: manajemen staff, poli, layanan, dokter, dan arsip rekam medis.
 */
public class AdminPanel extends JPanel {

    private final JTextField txtNewUsername = new JTextField(20);
    private final JPasswordField txtNewPassword = new JPasswordField(20);
    private final JTextField txtFullname = new JTextField(20);
    private final JComboBox<String> comboRole = new JComboBox<>(new String[]{"RECEPTIONIST", "DOCTOR", "PHARMACIST", "CASHIER", "SUPERADMIN"});
    private final JButton btnAddUser = new JButton("Tambah User");
    private final JTable tableUsers = new JTable();
    private DefaultTableModel userTableModel;

    private final JTextField txtSpecialtyName = new JTextField(20);
    private final JTable tableSpecialties = new JTable();
    private DefaultTableModel specialtyTableModel;
    private final JButton btnAddSpecialty = new JButton("Tambah Poli");
    private final JButton btnUpdateSpecialty = new JButton("Update Poli");
    private final JButton btnDeleteSpecialty = new JButton("Hapus Poli");

    private final JTextField txtFeeName = new JTextField(20);
    private final JTextField txtFeePrice = new JTextField(20);
    private final JTable tableServiceFees = new JTable();
    private DefaultTableModel feeTableModel;
    private final JButton btnAddFee = new JButton("Tambah Layanan");
    private final JButton btnUpdateFee = new JButton("Update Layanan");
    private final JButton btnDeleteFee = new JButton("Hapus Layanan");

    private final JTextField txtDoctorUsername = new JTextField(20);
    private final JPasswordField txtDoctorPassword = new JPasswordField(20);
    private final JTextField txtDoctorFullname = new JTextField(20);
    private final JComboBox<MedicalSpecialty> comboDoctorSpecialty = new JComboBox<>();
    private final JTextField txtDoctorConsultationFee = new JTextField(20);
    private final JButton btnAddDoctor = new JButton("Simpan Dokter Baru");

    private final JTextField txtSearchDoctorId = new JTextField(15);
    private final JButton btnSearchDoctor = new JButton("Cari Username");
    private final JTextField txtUpdateUsername = new JTextField(20);
    private final JTextField txtUpdateFullname = new JTextField(20);
    private final JComboBox<MedicalSpecialty> comboUpdateSpecialty = new JComboBox<>();
    private final JTextField txtUpdateConsultationFee = new JTextField(20);
    private final JButton btnUpdateDoctor = new JButton("Simpan Perubahan Dokter");

    private final JTable tableMedicalRecords = new JTable();
    private DefaultTableModel medicalRecordTableModel;
    private final JButton btnRefreshMedicalRecords = new JButton("Refresh Data");
    private final JButton btnDetailMedicalRecord = new JButton("Lihat Detail Rekam Medis");

    public AdminPanel() {
        setLayout(new BorderLayout());
        setBackground(UITheme.BACKGROUND);
        initializeTableModels();
        styleComponents();
        setupMainLayout();
    }

    private void initializeTableModels() {
        userTableModel = new DefaultTableModel(new Object[]{"ID", "Username", "Nama", "Role", "Aktif", "Biaya Jasa"}, 0) {
            @Override public boolean isCellEditable(int row, int column) { return false; }
        };
        tableUsers.setModel(userTableModel);
        UITheme.styleTable(tableUsers);
        UITheme.applyCurrencyRenderer(tableUsers, 5);
        tableUsers.getColumnModel().getColumn(0).setPreferredWidth(40);
        tableUsers.getColumnModel().getColumn(0).setMaxWidth(60);

        specialtyTableModel = new DefaultTableModel(new Object[]{"ID", "Nama Poli"}, 0) {
            @Override public boolean isCellEditable(int row, int column) { return false; }
        };
        tableSpecialties.setModel(specialtyTableModel);
        UITheme.styleTable(tableSpecialties);
        tableSpecialties.getColumnModel().getColumn(0).setPreferredWidth(40);
        tableSpecialties.getColumnModel().getColumn(0).setMaxWidth(60);

        feeTableModel = new DefaultTableModel(new Object[]{"ID", "Nama Layanan", "Harga (Rp)"}, 0) {
            @Override public boolean isCellEditable(int row, int column) { return false; }
        };
        tableServiceFees.setModel(feeTableModel);
        UITheme.styleTable(tableServiceFees);
        UITheme.applyCurrencyRenderer(tableServiceFees, 2);
        tableServiceFees.getColumnModel().getColumn(0).setPreferredWidth(40);
        tableServiceFees.getColumnModel().getColumn(0).setMaxWidth(60);

        medicalRecordTableModel = new DefaultTableModel(new Object[]{"ID RM", "Tanggal", "Nama Pasien", "Dokter", "Poli", "Diagnosa", "Tindakan"}, 0) {
            @Override public boolean isCellEditable(int row, int column) { return false; }
        };
        tableMedicalRecords.setModel(medicalRecordTableModel);
        UITheme.styleTable(tableMedicalRecords);
        UITheme.applyDateRenderer(tableMedicalRecords, 1);
        tableMedicalRecords.getColumnModel().getColumn(0).setPreferredWidth(50);
        tableMedicalRecords.getColumnModel().getColumn(0).setMaxWidth(70);
        tableMedicalRecords.getColumnModel().getColumn(1).setPreferredWidth(90);

        btnDetailMedicalRecord.setEnabled(false);
        btnUpdateSpecialty.setEnabled(false);
        btnDeleteSpecialty.setEnabled(false);
        btnUpdateFee.setEnabled(false);
        btnDeleteFee.setEnabled(false);
    }

    private void styleComponents() {
        JTextField[] fields = {txtNewUsername, txtFullname, txtSpecialtyName, txtFeeName, txtFeePrice,
                txtDoctorUsername, txtDoctorFullname, txtDoctorConsultationFee, txtSearchDoctorId,
                txtUpdateUsername, txtUpdateFullname, txtUpdateConsultationFee};
        for (JTextField f : fields) UITheme.styleTextField(f);
        UITheme.styleTextField(txtNewPassword);
        UITheme.styleTextField(txtDoctorPassword);

        UITheme.styleComboBox(comboRole);
        UITheme.styleComboBox(comboDoctorSpecialty);
        UITheme.styleComboBox(comboUpdateSpecialty);

        UITheme.stylePrimaryButton(btnAddUser);
        UITheme.stylePrimaryButton(btnAddSpecialty);
        UITheme.styleSecondaryButton(btnUpdateSpecialty);
        UITheme.styleDangerButton(btnDeleteSpecialty);
        UITheme.stylePrimaryButton(btnAddFee);
        UITheme.styleSecondaryButton(btnUpdateFee);
        UITheme.styleDangerButton(btnDeleteFee);
        UITheme.stylePrimaryButton(btnAddDoctor);
        UITheme.styleSecondaryButton(btnSearchDoctor);
        UITheme.stylePrimaryButton(btnUpdateDoctor);
        UITheme.styleSecondaryButton(btnRefreshMedicalRecords);
        UITheme.stylePrimaryButton(btnDetailMedicalRecord);
    }

    private void setupMainLayout() {
        JTabbedPane tabbedPane = new JTabbedPane();
        tabbedPane.setBackground(UITheme.BACKGROUND);
        tabbedPane.addTab("Manajemen Staff", createStaffPanel());
        tabbedPane.addTab("Manajemen Poli", createPoliPanel());
        tabbedPane.addTab("Kelola Biaya Layanan", createServiceFeePanel());
        tabbedPane.addTab("Tambah Dokter", createAddDoctorPanel());
        tabbedPane.addTab("Update Dokter", createUpdateDoctorPanel());
        tabbedPane.addTab("Arsip Rekam Medis", createMedicalRecordPanel());

        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(UITheme.SURFACE);
        headerPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, UITheme.BORDER),
                new EmptyBorder(10, 14, 10, 14)));
        JLabel title = new JLabel("Halaman Administrator Klinik");
        title.setFont(UITheme.FONT_HEADING);
        title.setForeground(UITheme.PRIMARY_DARK);
        JLabel hint = new JLabel("Kelola staff, poli, layanan, dokter, dan arsip rekam medis.");
        hint.setFont(UITheme.FONT_SMALL);
        hint.setForeground(UITheme.MUTED);
        JPanel text = new JPanel();
        text.setOpaque(false);
        text.setLayout(new BoxLayout(text, BoxLayout.Y_AXIS));
        text.add(title);
        text.add(hint);
        headerPanel.add(text, BorderLayout.WEST);

        add(headerPanel, BorderLayout.NORTH);
        add(tabbedPane, BorderLayout.CENTER);
    }

    private JPanel createStaffPanel() {
        JPanel panel = baseTabPanel();
        JPanel formPanel = createFormPanel("Tambah Staff Baru (Non-Dokter)");
        GridBagConstraints gbc = createGbc();
        addFormRow(formPanel, "Username:", txtNewUsername, 0, gbc);
        addFormRow(formPanel, "Password:", txtNewPassword, 1, gbc);
        addFormRow(formPanel, "Nama Lengkap:", txtFullname, 2, gbc);
        addFormRow(formPanel, "Role:", comboRole, 3, gbc);
        gbc.gridx = 0; gbc.gridy = 4; gbc.gridwidth = 2; gbc.anchor = GridBagConstraints.EAST; gbc.fill = GridBagConstraints.NONE;
        formPanel.add(btnAddUser, gbc);

        panel.add(wrapForm(formPanel), BorderLayout.WEST);
        panel.add(wrapTable(tableUsers, "Daftar Pengguna"), BorderLayout.CENTER);
        return panel;
    }

    private JPanel createPoliPanel() {
        JPanel panel = baseTabPanel();
        JPanel formPanel = createFormPanel("Form Poli");
        GridBagConstraints gbc = createGbc();
        addFormRow(formPanel, "Nama Poli:", txtSpecialtyName, 0, gbc);
        JPanel btnPanel = buttonGrid(btnAddSpecialty, btnUpdateSpecialty, btnDeleteSpecialty);
        gbc.gridx = 0; gbc.gridy = 1; gbc.gridwidth = 2; gbc.fill = GridBagConstraints.HORIZONTAL;
        formPanel.add(btnPanel, gbc);

        panel.add(wrapForm(formPanel), BorderLayout.WEST);
        panel.add(wrapTable(tableSpecialties, "Daftar Poli"), BorderLayout.CENTER);
        return panel;
    }

    private JPanel createServiceFeePanel() {
        JPanel panel = baseTabPanel();
        JPanel formPanel = createFormPanel("Form Biaya Layanan");
        GridBagConstraints gbc = createGbc();
        addFormRow(formPanel, "Nama Layanan:", txtFeeName, 0, gbc);
        addFormRow(formPanel, "Harga (Rp):", txtFeePrice, 1, gbc);
        JPanel btnPanel = buttonGrid(btnAddFee, btnUpdateFee, btnDeleteFee);
        gbc.gridx = 0; gbc.gridy = 2; gbc.gridwidth = 2; gbc.fill = GridBagConstraints.HORIZONTAL;
        formPanel.add(btnPanel, gbc);

        panel.add(wrapForm(formPanel), BorderLayout.WEST);
        panel.add(wrapTable(tableServiceFees, "Daftar Layanan"), BorderLayout.CENTER);
        return panel;
    }

    private JPanel createAddDoctorPanel() {
        JPanel panel = baseTabPanel();
        JPanel formPanel = createFormPanel("Form Registrasi Dokter");
        GridBagConstraints gbc = createGbc();
        addFormRow(formPanel, "Username:", txtDoctorUsername, 0, gbc);
        addFormRow(formPanel, "Password:", txtDoctorPassword, 1, gbc);
        addFormRow(formPanel, "Nama Lengkap:", txtDoctorFullname, 2, gbc);
        addFormRow(formPanel, "Spesialisasi / Poli:", comboDoctorSpecialty, 3, gbc);
        addFormRow(formPanel, "Biaya Jasa (Rp):", txtDoctorConsultationFee, 4, gbc);
        gbc.gridx = 0; gbc.gridy = 5; gbc.gridwidth = 2; gbc.fill = GridBagConstraints.NONE; gbc.anchor = GridBagConstraints.CENTER;
        gbc.insets = new Insets(16, 6, 6, 6);
        formPanel.add(btnAddDoctor, gbc);

        JPanel center = new JPanel(new GridBagLayout());
        center.setOpaque(false);
        center.add(formPanel);
        panel.add(center, BorderLayout.CENTER);
        return panel;
    }

    private JPanel createUpdateDoctorPanel() {
        JPanel panel = baseTabPanel();

        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 6));
        searchPanel.setBackground(UITheme.SURFACE);
        searchPanel.setBorder(UITheme.section("Langkah 1: Cari Dokter"));
        JLabel lblSearch = new JLabel("Masukkan Username Dokter:");
        lblSearch.setFont(UITheme.FONT_BODY);
        searchPanel.add(lblSearch);
        searchPanel.add(txtSearchDoctorId);
        searchPanel.add(btnSearchDoctor);

        JPanel editPanel = createFormPanel("Langkah 2: Edit Data Dokter");
        GridBagConstraints gbc = createGbc();
        addFormRow(editPanel, "Username:", txtUpdateUsername, 0, gbc);
        addFormRow(editPanel, "Nama Lengkap:", txtUpdateFullname, 1, gbc);
        addFormRow(editPanel, "Spesialisasi / Poli:", comboUpdateSpecialty, 2, gbc);
        addFormRow(editPanel, "Biaya Jasa (Rp):", txtUpdateConsultationFee, 3, gbc);
        gbc.gridx = 0; gbc.gridy = 4; gbc.gridwidth = 2; gbc.fill = GridBagConstraints.NONE; gbc.anchor = GridBagConstraints.CENTER;
        gbc.insets = new Insets(16, 6, 6, 6);
        editPanel.add(btnUpdateDoctor, gbc);

        JPanel center = new JPanel(new GridBagLayout());
        center.setOpaque(false);
        center.add(editPanel);

        panel.add(searchPanel, BorderLayout.NORTH);
        panel.add(center, BorderLayout.CENTER);
        return panel;
    }

    private JPanel createMedicalRecordPanel() {
        JPanel panel = baseTabPanel();
        tableMedicalRecords.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                btnDetailMedicalRecord.setEnabled(tableMedicalRecords.getSelectedRow() != -1);
            }
        });

        panel.add(wrapTable(tableMedicalRecords, "Arsip Rekam Medis"), BorderLayout.CENTER);
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        btnPanel.setOpaque(false);
        btnPanel.setBorder(new EmptyBorder(8, 0, 0, 0));
        btnPanel.add(btnDetailMedicalRecord);
        btnPanel.add(btnRefreshMedicalRecords);
        panel.add(btnPanel, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel baseTabPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(UITheme.BACKGROUND);
        panel.setBorder(new EmptyBorder(10, 10, 10, 10));
        return panel;
    }

    private JPanel createFormPanel(String title) {
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBackground(UITheme.SURFACE);
        formPanel.setBorder(UITheme.section(title));
        return formPanel;
    }

    private JPanel wrapForm(JPanel formPanel) {
        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setOpaque(false);
        wrapper.add(formPanel, BorderLayout.NORTH);
        wrapper.setPreferredSize(new Dimension(360, 0));
        return wrapper;
    }

    private JPanel wrapTable(JTable table, String title) {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(UITheme.SURFACE);
        panel.setBorder(UITheme.section(title));
        JScrollPane scrollPane = new JScrollPane(table);
        UITheme.styleScrollPane(scrollPane);
        panel.add(scrollPane, BorderLayout.CENTER);
        return panel;
    }

    private JPanel buttonGrid(JButton... buttons) {
        JPanel btnPanel = new JPanel(new GridLayout(buttons.length, 1, 0, 8));
        btnPanel.setOpaque(false);
        for (JButton b : buttons) btnPanel.add(b);
        return btnPanel;
    }

    private GridBagConstraints createGbc() {
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 6, 6, 6);
        gbc.anchor = GridBagConstraints.WEST;
        return gbc;
    }

    private void addFormRow(JPanel panel, String labelText, JComponent field, int row, GridBagConstraints gbc) {
        gbc.gridx = 0; gbc.gridy = row; gbc.gridwidth = 1; gbc.weightx = 0.0; gbc.fill = GridBagConstraints.NONE;
        JLabel label = new JLabel(labelText);
        label.setFont(UITheme.FONT_BODY);
        panel.add(label, gbc);
        gbc.gridx = 1; gbc.weightx = 1.0; gbc.fill = GridBagConstraints.HORIZONTAL;
        panel.add(field, gbc);
    }

    public String getUsername() { return txtNewUsername.getText(); }
    public String getPassword() { return new String(txtNewPassword.getPassword()); }
    public String getFullname() { return txtFullname.getText(); }
    public String getSelectedRole() { return (String) comboRole.getSelectedItem(); }
    public JButton getBtnAddUser() { return btnAddUser; }
    public DefaultTableModel getUserTableModel() { return userTableModel; }

    public String getSpecialtyNameInput() { return txtSpecialtyName.getText(); }
    public JTable getTableSpecialties() { return tableSpecialties; }
    public DefaultTableModel getSpecialtyTableModel() { return specialtyTableModel; }
    public JButton getBtnAddSpecialty() { return btnAddSpecialty; }
    public JButton getBtnUpdateSpecialty() { return btnUpdateSpecialty; }
    public JButton getBtnDeleteSpecialty() { return btnDeleteSpecialty; }
    public JTextField getTxtSpecialtyName() { return txtSpecialtyName; }

    public String getFeeNameInput() { return txtFeeName.getText(); }
    public String getFeePriceInput() { return txtFeePrice.getText(); }
    public JTextField getTxtFeeName() { return txtFeeName; }
    public JTextField getTxtFeePrice() { return txtFeePrice; }
    public JTable getTableServiceFees() { return tableServiceFees; }
    public DefaultTableModel getFeeTableModel() { return feeTableModel; }
    public JButton getBtnAddFee() { return btnAddFee; }
    public JButton getBtnUpdateFee() { return btnUpdateFee; }
    public JButton getBtnDeleteFee() { return btnDeleteFee; }

    public String getDoctorUsername() { return txtDoctorUsername.getText(); }
    public String getDoctorPassword() { return new String(txtDoctorPassword.getPassword()); }
    public String getDoctorFullname() { return txtDoctorFullname.getText(); }
    public MedicalSpecialty getSelectedDoctorSpecialty() { return (MedicalSpecialty) comboDoctorSpecialty.getSelectedItem(); }
    public String getDoctorConsultationFee() { return txtDoctorConsultationFee.getText(); }
    public JButton getBtnAddDoctor() { return btnAddDoctor; }
    public JComboBox<MedicalSpecialty> getComboDoctorSpecialty() { return comboDoctorSpecialty; }

    public String getSearchDoctorId() { return txtSearchDoctorId.getText(); }
    public JButton getBtnSearchDoctor() { return btnSearchDoctor; }
    public JTextField getTxtUpdateUsername() { return txtUpdateUsername; }
    public JTextField getTxtUpdateFullname() { return txtUpdateFullname; }
    public JComboBox<MedicalSpecialty> getComboUpdateSpecialty() { return comboUpdateSpecialty; }
    public JTextField getTxtUpdateConsultationFee() { return txtUpdateConsultationFee; }
    public JButton getBtnUpdateDoctor() { return btnUpdateDoctor; }

    public JButton getBtnRefreshMedicalRecords() { return btnRefreshMedicalRecords; }
    public JButton getBtnDetailMedicalRecord() { return btnDetailMedicalRecord; }
    public DefaultTableModel getMedicalRecordTableModel() { return medicalRecordTableModel; }
    public JTable getTableMedicalRecords() { return tableMedicalRecords; }

    public void clearForm() { txtNewUsername.setText(""); txtNewPassword.setText(""); txtFullname.setText(""); }
    public void clearSpecialtyForm() { txtSpecialtyName.setText(""); tableSpecialties.clearSelection(); btnUpdateSpecialty.setEnabled(false); btnDeleteSpecialty.setEnabled(false); }
    public void clearFeeForm() { txtFeeName.setText(""); txtFeePrice.setText(""); tableServiceFees.clearSelection(); btnUpdateFee.setEnabled(false); btnDeleteFee.setEnabled(false); }
    public void clearAddDoctorForm() { txtDoctorUsername.setText(""); txtDoctorPassword.setText(""); txtDoctorFullname.setText(""); comboDoctorSpecialty.setSelectedIndex(-1); txtDoctorConsultationFee.setText(""); }
    public void clearUpdateDoctorForm() { txtSearchDoctorId.setText(""); txtUpdateUsername.setText(""); txtUpdateFullname.setText(""); comboUpdateSpecialty.setSelectedIndex(-1); txtUpdateConsultationFee.setText(""); }
}
