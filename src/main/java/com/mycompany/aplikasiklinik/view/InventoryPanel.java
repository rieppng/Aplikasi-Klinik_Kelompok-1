package com.mycompany.aplikasiklinik.view;

import com.mycompany.aplikasiklinik.util.UITheme;
import java.awt.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableColumnModel;

/**
 * Panel Farmasi/Gudang: CRUD obat dan pemrosesan resep masuk.
 */
public class InventoryPanel extends JPanel {

    private final JTextField txtMedName = new JTextField();
    private final JComboBox<String> comboCategory = new JComboBox<>(new String[]{"Tablet", "Sirup", "Kapsul", "Salep", "Injeksi"});
    private final JSpinner spinStock = new JSpinner(new SpinnerNumberModel(0, 0, 10000, 1));
    private final JTextField txtPrice = new JTextField();

    private final JButton btnAddMed = new JButton("Tambah Obat");
    private final JButton btnUpdateMed = new JButton("Update Obat");
    private final JButton btnDeleteMed = new JButton("Hapus Obat");
    private final JButton btnProcessPrescription = new JButton("Proses Resep Masuk");

    private final JTable tableInventory = new JTable();
    private DefaultTableModel inventoryModel;

    private final JTable tableIncomingPrescription = new JTable();
    private DefaultTableModel incomingPrescriptionModel;

    public InventoryPanel() {
        setLayout(new BorderLayout(10, 10));
        setBackground(UITheme.BACKGROUND);
        setBorder(new EmptyBorder(10, 10, 10, 10));

        add(buildHeader(), BorderLayout.NORTH);
        add(buildSplitPane(), BorderLayout.CENTER);

        btnUpdateMed.setEnabled(false);
        btnDeleteMed.setEnabled(false);
    }

    private JPanel buildHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(UITheme.SURFACE);
        header.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, UITheme.BORDER),
                new EmptyBorder(10, 14, 10, 14)));
        JLabel title = new JLabel("Farmasi & Inventori");
        title.setFont(UITheme.FONT_HEADING);
        title.setForeground(UITheme.PRIMARY_DARK);
        JLabel hint = new JLabel("Kelola data obat dan proses resep yang masuk dari dokter.");
        hint.setFont(UITheme.FONT_SMALL);
        hint.setForeground(UITheme.MUTED);
        JPanel text = new JPanel();
        text.setOpaque(false);
        text.setLayout(new BoxLayout(text, BoxLayout.Y_AXIS));
        text.add(title);
        text.add(hint);
        header.add(text, BorderLayout.WEST);
        return header;
    }

    private JSplitPane buildSplitPane() {
        JSplitPane splitPane = new JSplitPane(JSplitPane.VERTICAL_SPLIT);
        splitPane.setResizeWeight(0.55);
        splitPane.setBorder(null);
        splitPane.setContinuousLayout(true);
        splitPane.setTopComponent(buildTopPanel());
        splitPane.setBottomComponent(buildIncomingPanel());
        SwingUtilities.invokeLater(() -> splitPane.setDividerLocation(0.55));
        return splitPane;
    }

    private JPanel buildTopPanel() {
        JPanel top = new JPanel(new BorderLayout(10, 10));
        top.setOpaque(false);
        top.add(buildFormPanel(), BorderLayout.NORTH);
        top.add(buildInventoryTablePanel(), BorderLayout.CENTER);
        return top;
    }

    private JPanel buildFormPanel() {
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBackground(UITheme.SURFACE);
        formPanel.setBorder(UITheme.section("Form Data Obat"));

        UITheme.styleTextField(txtMedName);
        UITheme.styleComboBox(comboCategory);
        UITheme.styleSpinner(spinStock);
        UITheme.styleTextField(txtPrice);
        UITheme.stylePrimaryButton(btnAddMed);
        UITheme.styleSecondaryButton(btnUpdateMed);
        UITheme.styleDangerButton(btnDeleteMed);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 6, 6, 6);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;

        addRow(formPanel, gbc, 0, "Nama Obat:", txtMedName);
        addRow(formPanel, gbc, 1, "Kategori:", comboCategory);
        addRow(formPanel, gbc, 2, "Stok:", spinStock);
        addRow(formPanel, gbc, 3, "Harga (Rp):", txtPrice);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        buttonPanel.setOpaque(false);
        buttonPanel.add(btnAddMed);
        buttonPanel.add(btnUpdateMed);
        buttonPanel.add(btnDeleteMed);

        gbc.gridx = 0; gbc.gridy = 4; gbc.weightx = 0;
        JLabel lblAksi = new JLabel("Aksi:");
        lblAksi.setFont(UITheme.FONT_BODY);
        formPanel.add(lblAksi, gbc);
        gbc.gridx = 1; gbc.weightx = 1;
        formPanel.add(buttonPanel, gbc);
        return formPanel;
    }

    private JPanel buildInventoryTablePanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(UITheme.SURFACE);
        panel.setBorder(UITheme.section("Daftar Inventaris Obat"));

        inventoryModel = new DefaultTableModel(new Object[]{"ID", "Nama", "Kategori", "Stok", "Harga"}, 0) {
            @Override public boolean isCellEditable(int row, int column) { return false; }
        };
        tableInventory.setModel(inventoryModel);
        UITheme.styleTable(tableInventory);
        UITheme.applyCurrencyRenderer(tableInventory, 4);
        setupInventoryTableColumns();

        JScrollPane scrollPane = new JScrollPane(tableInventory);
        UITheme.styleScrollPane(scrollPane);
        panel.add(scrollPane, BorderLayout.CENTER);
        return panel;
    }

    private JPanel buildIncomingPanel() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.setBackground(UITheme.SURFACE);
        panel.setBorder(UITheme.section("Antrian Resep Masuk (Menunggu Proses)"));

        incomingPrescriptionModel = new DefaultTableModel(
                new Object[]{"ID Item", "Nama Obat", "Jumlah", "Aturan Pakai", "Nama Pasien", "ID Rekam Medis"}, 0) {
            @Override public boolean isCellEditable(int row, int column) { return false; }
        };
        tableIncomingPrescription.setModel(incomingPrescriptionModel);
        UITheme.styleTable(tableIncomingPrescription);
        setupIncomingTableColumns();

        JScrollPane scrollPane = new JScrollPane(tableIncomingPrescription);
        UITheme.styleScrollPane(scrollPane);
        panel.add(scrollPane, BorderLayout.CENTER);

        JPanel bottomButtonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        bottomButtonPanel.setOpaque(false);
        UITheme.stylePrimaryButton(btnProcessPrescription);
        bottomButtonPanel.add(btnProcessPrescription);
        panel.add(bottomButtonPanel, BorderLayout.SOUTH);
        return panel;
    }

    private void addRow(JPanel panel, GridBagConstraints gbc, int row, String label, Component field) {
        gbc.gridx = 0; gbc.gridy = row; gbc.weightx = 0;
        JLabel lbl = new JLabel(label);
        lbl.setFont(UITheme.FONT_BODY);
        panel.add(lbl, gbc);
        gbc.gridx = 1; gbc.weightx = 1;
        panel.add(field, gbc);
    }

    private void setupInventoryTableColumns() {
        TableColumnModel cmInv = tableInventory.getColumnModel();
        cmInv.getColumn(0).setPreferredWidth(40);
        cmInv.getColumn(0).setMaxWidth(60);
        cmInv.getColumn(1).setPreferredWidth(240);
        cmInv.getColumn(2).setPreferredWidth(110);
        cmInv.getColumn(3).setPreferredWidth(70);
        cmInv.getColumn(4).setPreferredWidth(110);
    }

    private void setupIncomingTableColumns() {
        TableColumnModel cmInc = tableIncomingPrescription.getColumnModel();
        cmInc.getColumn(0).setPreferredWidth(60);
        cmInc.getColumn(1).setPreferredWidth(180);
        cmInc.getColumn(2).setPreferredWidth(60);
        cmInc.getColumn(3).setPreferredWidth(220);
        cmInc.getColumn(4).setPreferredWidth(170);
        cmInc.getColumn(5).setPreferredWidth(0);
        cmInc.getColumn(5).setMinWidth(0);
        cmInc.getColumn(5).setMaxWidth(0);
    }

    public void clearForm() {
        txtMedName.setText("");
        comboCategory.setSelectedIndex(0);
        spinStock.setValue(0);
        txtPrice.setText("");
        tableInventory.clearSelection();
        btnUpdateMed.setEnabled(false);
        btnDeleteMed.setEnabled(false);
    }

    public String getMedName() { return txtMedName.getText(); }
    public String getCategory() { return (String) comboCategory.getSelectedItem(); }
    public int getStock() { return (int) spinStock.getValue(); }
    public String getPrice() { return txtPrice.getText(); }

    public JTextField getTxtMedName() { return txtMedName; }
    public JComboBox<String> getComboCategory() { return comboCategory; }
    public JSpinner getSpinStock() { return spinStock; }
    public JTextField getTxtPrice() { return txtPrice; }

    public JButton getBtnAddMed() { return btnAddMed; }
    public JButton getBtnUpdateMed() { return btnUpdateMed; }
    public JButton getBtnDeleteMed() { return btnDeleteMed; }
    public JButton getBtnProcessPrescription() { return btnProcessPrescription; }

    public JTable getTableInventory() { return tableInventory; }
    public DefaultTableModel getInventoryModel() { return inventoryModel; }
    public JTable getTableIncomingPrescription() { return tableIncomingPrescription; }
    public DefaultTableModel getIncomingPrescriptionModel() { return incomingPrescriptionModel; }
}
