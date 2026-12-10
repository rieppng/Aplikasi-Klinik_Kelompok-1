package com.mycompany.aplikasiklinik.view;

import com.mycompany.aplikasiklinik.model.entity.MedicalSpecialty;
import com.mycompany.aplikasiklinik.model.entity.User;
import com.mycompany.aplikasiklinik.util.UITheme;
import com.toedter.calendar.JDateChooser;
import java.awt.*;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Date;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableColumnModel;

/**
 * Panel untuk Resepsionis: pendaftaran pasien, pemilihan dokter, dan antrian.
 */
public class ReceptionistPanel extends JPanel {

    private final JComboBox<MedicalSpecialty> comboSpecialty = new JComboBox<>();
    private final JComboBox<User> comboActiveDoctor = new JComboBox<>();
    private final JButton btnRefreshDoctorList = new JButton("Refresh Dokter");

    private final JTextField txtName = new JTextField(15);
    private final JTextField txtNik = new JTextField(15);
    private final JButton btnSearchNik = new JButton("Cari NIK");
    private final JDateChooser dateChooserDob = new JDateChooser();
    private final JRadioButton rbMale = new JRadioButton("Laki-laki");
    private final JRadioButton rbFemale = new JRadioButton("Perempuan");
    private final ButtonGroup genderGroup = new ButtonGroup();
    private final JTextArea txtAddress = new JTextArea(3, 20);
    private final JTextField txtPhone = new JTextField(15);
    private final JTextField txtWeight = new JTextField(5);
    private final JTextField txtHeight = new JTextField(5);
    private final JTextField txtBloodPressure = new JTextField(10);
    private final JButton btnAddToQueue = new JButton("Daftarkan & Masuk Antrian");
    private final JLabel lblExistingPatientId = new JLabel("0");

    private final JTable tableQueue = new JTable();
    private DefaultTableModel queueTableModel;

    public ReceptionistPanel() {
        setLayout(new BorderLayout(10, 10));
        setBackground(UITheme.BACKGROUND);
        setBorder(new EmptyBorder(10, 10, 10, 10));

        add(buildTopPanel(), BorderLayout.NORTH);
        add(buildCenterPane(), BorderLayout.CENTER);
    }

    private JPanel buildTopPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 6));
        panel.setBackground(UITheme.SURFACE);
        panel.setBorder(UITheme.section("Pilih Poli & Dokter"));

        UITheme.styleComboBox(comboSpecialty);
        UITheme.styleComboBox(comboActiveDoctor);
        UITheme.styleSecondaryButton(btnRefreshDoctorList);

        comboSpecialty.setPreferredSize(new Dimension(220, 30));
        comboActiveDoctor.setPreferredSize(new Dimension(260, 30));

        JLabel lblPoli = new JLabel("Poli:");
        lblPoli.setFont(UITheme.FONT_BODY);
        JLabel lblDokter = new JLabel("Dokter Aktif:");
        lblDokter.setFont(UITheme.FONT_BODY);

        panel.add(lblPoli);
        panel.add(comboSpecialty);
        panel.add(Box.createHorizontalStrut(10));
        panel.add(lblDokter);
        panel.add(comboActiveDoctor);
        panel.add(btnRefreshDoctorList);
        return panel;
    }

    private JSplitPane buildCenterPane() {
        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT);
        splitPane.setResizeWeight(0.45);
        splitPane.setBorder(null);
        splitPane.setContinuousLayout(true);
        splitPane.setLeftComponent(buildFormPanel());
        splitPane.setRightComponent(buildTablePanel());
        SwingUtilities.invokeLater(() -> splitPane.setDividerLocation(0.45));
        return splitPane;
    }

    private JPanel buildFormPanel() {
        JPanel formPanel = new JPanel(new BorderLayout());
        formPanel.setBackground(UITheme.SURFACE);
        formPanel.setBorder(UITheme.section("Form Pendaftaran Pasien"));

        JPanel fields = new JPanel(new GridBagLayout());
        fields.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 6, 6, 6);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;

        UITheme.styleTextField(txtName);
        UITheme.styleTextField(txtNik);
        UITheme.styleTextField(txtPhone);
        UITheme.styleTextField(txtWeight);
        UITheme.styleTextField(txtHeight);
        UITheme.styleTextField(txtBloodPressure);
        UITheme.styleTextArea(txtAddress);
        UITheme.stylePrimaryButton(btnAddToQueue);
        UITheme.styleSecondaryButton(btnSearchNik);

        txtAddress.setLineWrap(true);
        txtAddress.setWrapStyleWord(true);
        dateChooserDob.setFont(UITheme.FONT_BODY);
        dateChooserDob.setPreferredSize(new Dimension(180, 30));

        JPanel nikPanel = new JPanel(new BorderLayout(6, 0));
        nikPanel.setOpaque(false);
        nikPanel.add(txtNik, BorderLayout.CENTER);
        nikPanel.add(btnSearchNik, BorderLayout.EAST);

        genderGroup.add(rbMale);
        genderGroup.add(rbFemale);
        rbMale.setOpaque(false);
        rbFemale.setOpaque(false);
        rbMale.setFont(UITheme.FONT_BODY);
        rbFemale.setFont(UITheme.FONT_BODY);
        JPanel genderPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        genderPanel.setOpaque(false);
        genderPanel.add(rbMale);
        genderPanel.add(rbFemale);

        int row = 0;
        addRow(fields, gbc, row++, "NIK:", nikPanel);
        addRow(fields, gbc, row++, "Nama Pasien:", txtName);
        addRow(fields, gbc, row++, "Jenis Kelamin:", genderPanel);
        addRow(fields, gbc, row++, "Tanggal Lahir:", dateChooserDob);
        addRow(fields, gbc, row++, "Alamat:", new JScrollPane(txtAddress));
        addRow(fields, gbc, row++, "No. HP:", txtPhone);
        addRow(fields, gbc, row++, "Berat (kg):", txtWeight);
        addRow(fields, gbc, row++, "Tinggi (cm):", txtHeight);
        addRow(fields, gbc, row++, "Tekanan Darah:", txtBloodPressure);

        lblExistingPatientId.setVisible(false);
        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.gridwidth = 2;
        fields.add(lblExistingPatientId, gbc);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        buttonPanel.setOpaque(false);
        buttonPanel.setBorder(new EmptyBorder(10, 0, 0, 0));
        buttonPanel.add(btnAddToQueue);

        formPanel.add(new JScrollPane(fields), BorderLayout.CENTER);
        formPanel.add(buttonPanel, BorderLayout.SOUTH);
        return formPanel;
    }

    private JPanel buildTablePanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(UITheme.SURFACE);
        panel.setBorder(UITheme.section("Daftar Antrian Hari Ini"));

        queueTableModel = new DefaultTableModel(new Object[]{"No", "Nama Pasien", "Dokter", "Status"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tableQueue.setModel(queueTableModel);
        UITheme.styleTable(tableQueue);
        UITheme.applyStatusRenderer(tableQueue, 3);

        TableColumnModel cm = tableQueue.getColumnModel();
        cm.getColumn(0).setPreferredWidth(45);
        cm.getColumn(0).setMaxWidth(60);
        cm.getColumn(1).setPreferredWidth(180);
        cm.getColumn(2).setPreferredWidth(160);
        cm.getColumn(3).setPreferredWidth(110);

        JScrollPane scrollPane = new JScrollPane(tableQueue);
        UITheme.styleScrollPane(scrollPane);
        panel.add(scrollPane, BorderLayout.CENTER);
        return panel;
    }

    private void addRow(JPanel panel, GridBagConstraints gbc, int row, String label, Component field) {
        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.gridwidth = 1;
        gbc.weightx = 0;
        JLabel lbl = new JLabel(label);
        lbl.setFont(UITheme.FONT_BODY);
        panel.add(lbl, gbc);

        gbc.gridx = 1;
        gbc.weightx = 1;
        panel.add(field, gbc);
    }

    public void clearForm() {
        txtName.setText("");
        txtNik.setText("");
        genderGroup.clearSelection();
        dateChooserDob.setDate(null);
        txtAddress.setText("");
        txtPhone.setText("");
        txtWeight.setText("");
        txtHeight.setText("");
        txtBloodPressure.setText("");
        lblExistingPatientId.setText("0");
        comboActiveDoctor.setSelectedIndex(-1);
    }

    public JComboBox<MedicalSpecialty> getComboSpecialty() { return comboSpecialty; }
    public JComboBox<User> getComboActiveDoctor() { return comboActiveDoctor; }
    public JButton getBtnRefreshDoctorList() { return btnRefreshDoctorList; }
    public JButton getBtnSearchNik() { return btnSearchNik; }
    public JButton getBtnAddToQueue() { return btnAddToQueue; }
    public DefaultTableModel getQueueModel() { return queueTableModel; }

    public JTextField getTxtName() { return txtName; }
    public JTextField getTxtNik() { return txtNik; }
    public JDateChooser getDateChooserDob() { return dateChooserDob; }
    public JTextArea getTxtAddress() { return txtAddress; }
    public JTextField getTxtPhone() { return txtPhone; }
    public JTextField getTxtWeight() { return txtWeight; }
    public JTextField getTxtHeight() { return txtHeight; }
    public JTextField getTxtBloodPressure() { return txtBloodPressure; }

    public String getPatientName() { return txtName.getText(); }
    public String getNik() { return txtNik.getText(); }
    public String getAddress() { return txtAddress.getText(); }
    public String getPhone() { return txtPhone.getText(); }
    public String getWeight() { return txtWeight.getText(); }
    public String getPatientHeight() { return txtHeight.getText(); }
    public String getBloodPressure() { return txtBloodPressure.getText(); }

    public LocalDate getDob() {
        Date selectedDate = dateChooserDob.getDate();
        if (selectedDate == null) {
            return null;
        }
        return selectedDate.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
    }

    public String getSelectedGender() {
        if (rbMale.isSelected()) return "L";
        if (rbFemale.isSelected()) return "P";
        return null;
    }

    public void setGender(String gender) {
        if ("L".equalsIgnoreCase(gender)) {
            rbMale.setSelected(true);
        } else if ("P".equalsIgnoreCase(gender)) {
            rbFemale.setSelected(true);
        } else {
            genderGroup.clearSelection();
        }
    }

    public String getSelectedDoctorId() {
        User selectedDoctor = (User) comboActiveDoctor.getSelectedItem();
        if (selectedDoctor != null) {
            return String.valueOf(selectedDoctor.getId());
        }
        return null;
    }

    public int getExistingPatientId() {
        try {
            return Integer.parseInt(lblExistingPatientId.getText());
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    public void setExistingPatientId(int id) {
        lblExistingPatientId.setText(String.valueOf(id));
    }
}
