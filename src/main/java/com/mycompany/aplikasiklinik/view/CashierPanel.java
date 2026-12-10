package com.mycompany.aplikasiklinik.view;

import com.mycompany.aplikasiklinik.model.entity.Bill;
import com.mycompany.aplikasiklinik.util.UITheme;
import java.awt.*;
import java.util.List;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableColumnModel;

/**
 * Panel Kasir: daftar tagihan, rincian biaya, pembayaran, dan kwitansi.
 */
public class CashierPanel extends JPanel {

    private final JTable tableAllBills = new JTable();
    private final DefaultTableModel allBillsModel = new DefaultTableModel(
            new Object[]{"ID Tagihan", "Pasien", "Dokter", "Total Biaya", "Status"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JButton btnRefresh = new JButton("Refresh Data");

    private final JTextArea txtBillDetails = new JTextArea();
    private final JLabel lblTotalAmount = new JLabel("Total: Rp 0", SwingConstants.CENTER);
    private final JButton btnPay = new JButton("Proses Pembayaran");
    private final JButton btnPrintReceipt = new JButton("Cetak Kwitansi");

    public CashierPanel() {
        setLayout(new BorderLayout(10, 10));
        setBackground(UITheme.BACKGROUND);
        setBorder(new EmptyBorder(10, 10, 10, 10));

        add(buildHeader(), BorderLayout.NORTH);
        add(buildCenterPane(), BorderLayout.CENTER);
        updateActionButtons(false);
    }

    private JPanel buildHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(UITheme.SURFACE);
        header.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, UITheme.BORDER),
                new EmptyBorder(10, 14, 10, 14)));
        JLabel title = new JLabel("Kasir & Pembayaran");
        title.setFont(UITheme.FONT_HEADING);
        title.setForeground(UITheme.PRIMARY_DARK);
        JLabel hint = new JLabel("Pilih tagihan untuk melihat rincian, lalu proses pembayaran.");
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

    private JSplitPane buildCenterPane() {
        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT);
        splitPane.setResizeWeight(0.52);
        splitPane.setBorder(null);
        splitPane.setContinuousLayout(true);
        splitPane.setLeftComponent(buildBillsPanel());
        splitPane.setRightComponent(buildDetailPanel());
        SwingUtilities.invokeLater(() -> splitPane.setDividerLocation(0.52));
        return splitPane;
    }

    private JPanel buildBillsPanel() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.setBackground(UITheme.SURFACE);
        panel.setBorder(UITheme.section("Daftar Tagihan"));

        tableAllBills.setModel(allBillsModel);
        UITheme.styleTable(tableAllBills);
        UITheme.applyCurrencyRenderer(tableAllBills, 3);
        UITheme.applyStatusRenderer(tableAllBills, 4);

        TableColumnModel cm = tableAllBills.getColumnModel();
        cm.getColumn(0).setPreferredWidth(80);
        cm.getColumn(0).setMaxWidth(100);
        cm.getColumn(1).setPreferredWidth(170);
        cm.getColumn(2).setPreferredWidth(170);
        cm.getColumn(3).setPreferredWidth(120);
        cm.getColumn(4).setPreferredWidth(120);

        JScrollPane scrollPane = new JScrollPane(tableAllBills);
        UITheme.styleScrollPane(scrollPane);
        panel.add(scrollPane, BorderLayout.CENTER);

        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        footer.setOpaque(false);
        UITheme.styleSecondaryButton(btnRefresh);
        footer.add(btnRefresh);
        panel.add(footer, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel buildDetailPanel() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.setBackground(UITheme.SURFACE);
        panel.setBorder(UITheme.section("Detail Tagihan & Pembayaran"));

        txtBillDetails.setEditable(false);
        txtBillDetails.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        txtBillDetails.setForeground(UITheme.TEXT);
        txtBillDetails.setBackground(UITheme.SURFACE_ALT);
        txtBillDetails.setLineWrap(false);

        lblTotalAmount.setFont(new Font(UITheme.FONT_FAMILY, Font.BOLD, 24));
        lblTotalAmount.setForeground(UITheme.PRIMARY_DARK);
        lblTotalAmount.setOpaque(true);
        lblTotalAmount.setBackground(UITheme.PRIMARY_LIGHT);
        lblTotalAmount.setBorder(new EmptyBorder(12, 12, 12, 12));

        JScrollPane detailScroll = new JScrollPane(txtBillDetails);
        UITheme.styleScrollPane(detailScroll);

        JPanel actionPanel = new JPanel(new GridLayout(2, 1, 0, 8));
        actionPanel.setOpaque(false);
        UITheme.stylePrimaryButton(btnPay);
        UITheme.styleSecondaryButton(btnPrintReceipt);
        actionPanel.add(btnPay);
        actionPanel.add(btnPrintReceipt);

        panel.add(lblTotalAmount, BorderLayout.NORTH);
        panel.add(detailScroll, BorderLayout.CENTER);
        panel.add(actionPanel, BorderLayout.SOUTH);
        return panel;
    }

    public void updateActionButtons(boolean isPaid) {
        btnPay.setEnabled(!isPaid);
        btnPrintReceipt.setEnabled(isPaid);
    }

    public void clearBillDetails() {
        txtBillDetails.setText("");
        lblTotalAmount.setText("Total: " + UITheme.formatRupiah(0));
        updateActionButtons(false);
    }

    public JTable getTableAllBills() { return tableAllBills; }
    public DefaultTableModel getAllBillsModel() { return allBillsModel; }
    public JButton getBtnRefresh() { return btnRefresh; }
    public JTextArea getTxtBillDetails() { return txtBillDetails; }
    public void setTotalLabel(double amount) { lblTotalAmount.setText("Total: " + UITheme.formatRupiah(amount)); }
    public JButton getBtnPay() { return btnPay; }
    public JButton getBtnPrintReceipt() { return btnPrintReceipt; }

    public void populateAllBillsTable(List<Bill> bills) { }
}
