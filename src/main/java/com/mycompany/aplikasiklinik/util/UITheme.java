package com.mycompany.aplikasiklinik.util;

import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.text.NumberFormat;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Date;
import java.util.Locale;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.UIManager;
import javax.swing.border.Border;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableCellRenderer;

/**
 * Tema visual terpusat untuk AplikasiKlinik.
 * Menjaga warna, font, jarak, dan renderer tabel tetap konsisten tanpa
 * menambah dependency eksternal.
 */
public final class UITheme {

    public static final Color PRIMARY = new Color(0x0066CC);
    public static final Color PRIMARY_DARK = new Color(0x004A99);
    public static final Color PRIMARY_LIGHT = new Color(0xE8F1FB);
    public static final Color BACKGROUND = new Color(0xF4F6F9);
    public static final Color SURFACE = Color.WHITE;
    public static final Color SURFACE_ALT = new Color(0xF8FAFC);
    public static final Color TEXT = new Color(0x1F2933);
    public static final Color MUTED = new Color(0x6B7280);
    public static final Color BORDER = new Color(0xD9DEE5);
    public static final Color SUCCESS = new Color(0x2E7D32);
    public static final Color WARNING = new Color(0xEF6C00);
    public static final Color ERROR = new Color(0xC62828);

    public static final String FONT_FAMILY = "Segoe UI";

    public static final Font FONT_TITLE = new Font(FONT_FAMILY, Font.BOLD, 22);
    public static final Font FONT_HEADING = new Font(FONT_FAMILY, Font.BOLD, 16);
    public static final Font FONT_SUBHEADING = new Font(FONT_FAMILY, Font.BOLD, 13);
    public static final Font FONT_BODY = new Font(FONT_FAMILY, Font.PLAIN, 13);
    public static final Font FONT_SMALL = new Font(FONT_FAMILY, Font.PLAIN, 11);
    public static final Font FONT_TABLE = new Font(FONT_FAMILY, Font.PLAIN, 12);
    public static final Font FONT_TABLE_HEADER = new Font(FONT_FAMILY, Font.BOLD, 12);
    public static final Font FONT_BUTTON = new Font(FONT_FAMILY, Font.BOLD, 12);

    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private UITheme() {
    }

    /**
     * Memasang default Look & Feel yang konsisten. Panggil sebelum membuat komponen UI.
     */
    public static void installDefaults() {
        UIManager.put("Label.font", FONT_BODY);
        UIManager.put("Button.font", FONT_BUTTON);
        UIManager.put("TextField.font", FONT_BODY);
        UIManager.put("PasswordField.font", FONT_BODY);
        UIManager.put("TextArea.font", FONT_BODY);
        UIManager.put("ComboBox.font", FONT_BODY);
        UIManager.put("Spinner.font", FONT_BODY);
        UIManager.put("CheckBox.font", FONT_BODY);
        UIManager.put("RadioButton.font", FONT_BODY);
        UIManager.put("Table.font", FONT_TABLE);
        UIManager.put("TableHeader.font", FONT_TABLE_HEADER);
        UIManager.put("TabbedPane.font", FONT_SUBHEADING);
        UIManager.put("TitledBorder.font", FONT_SUBHEADING);
        UIManager.put("TitledBorder.titleColor", PRIMARY_DARK);
        UIManager.put("OptionPane.messageFont", FONT_BODY);
        UIManager.put("OptionPane.buttonFont", FONT_BODY);
        UIManager.put("Panel.background", BACKGROUND);
        UIManager.put("OptionPane.background", SURFACE);
        UIManager.put("Table.selectionBackground", PRIMARY_LIGHT);
        UIManager.put("Table.selectionForeground", TEXT);
        UIManager.put("Table.gridColor", BORDER);
        UIManager.put("TableHeader.background", PRIMARY_LIGHT);
        UIManager.put("TableHeader.foreground", PRIMARY_DARK);
        UIManager.put("ScrollPane.border", BorderFactory.createLineBorder(BORDER));
        UIManager.put("SplitPane.dividerSize", 8);
        UIManager.put("Button.focusPainted", false);
    }

    public static Border section(String title) {
        TitledBorder titled = BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(BORDER, 1, true),
                " " + title + " ",
                TitledBorder.LEFT,
                TitledBorder.TOP,
                FONT_SUBHEADING,
                PRIMARY_DARK);
        return BorderFactory.createCompoundBorder(titled,
                BorderFactory.createEmptyBorder(8, 10, 10, 10));
    }

    public static Border padded(int top, int left, int bottom, int right) {
        return BorderFactory.createEmptyBorder(top, left, bottom, right);
    }

    public static void stylePrimaryButton(JButton button) {
        baseButton(button, PRIMARY, Color.WHITE, PRIMARY_DARK);
    }

    public static void styleSecondaryButton(JButton button) {
        baseButton(button, SURFACE_ALT, PRIMARY_DARK, BORDER);
    }

    public static void styleDangerButton(JButton button) {
        baseButton(button, new Color(0xFDECEA), ERROR, new Color(0xF5C2BD));
    }

    public static void styleHeaderButton(JButton button) {
        button.setBackground(new Color(0x2A7FE0));
        button.setForeground(Color.WHITE);
        button.setFont(FONT_BUTTON);
        button.setFocusPainted(false);
        button.setOpaque(true);
        button.setContentAreaFilled(true);
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        button.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(0x5AA0EA), 1, true),
                BorderFactory.createEmptyBorder(7, 16, 7, 16)));
    }

    private static void baseButton(JButton button, Color background, Color foreground, Color borderColor) {
        button.setBackground(background);
        button.setForeground(foreground);
        button.setFont(FONT_BUTTON);
        button.setFocusPainted(false);
        button.setOpaque(true);
        button.setContentAreaFilled(true);
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        button.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(borderColor, 1, true),
                BorderFactory.createEmptyBorder(7, 14, 7, 14)));
    }

    public static void styleTextField(JTextField field) {
        field.setFont(FONT_BODY);
        field.setForeground(TEXT);
    }

    public static void styleTextArea(JTextArea area) {
        area.setFont(FONT_BODY);
        area.setForeground(TEXT);
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
    }

    public static void styleComboBox(JComboBox<?> combo) {
        combo.setFont(FONT_BODY);
    }

    public static void styleSpinner(JSpinner spinner) {
        spinner.setFont(FONT_BODY);
    }

    public static void styleScrollPane(JScrollPane scrollPane) {
        scrollPane.setBorder(BorderFactory.createLineBorder(BORDER));
        scrollPane.getViewport().setBackground(SURFACE);
    }

    public static void styleTable(JTable table) {
        table.setFont(FONT_TABLE);
        table.setRowHeight(26);
        table.setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS);
        table.setFillsViewportHeight(true);
        table.setSelectionBackground(PRIMARY_LIGHT);
        table.setSelectionForeground(TEXT);
        table.setGridColor(BORDER);
        table.setShowVerticalLines(false);
        table.setIntercellSpacing(new Dimension(0, 1));
        table.getTableHeader().setReorderingAllowed(false);
        table.getTableHeader().setFont(FONT_TABLE_HEADER);
        table.getTableHeader().setBackground(PRIMARY_LIGHT);
        table.getTableHeader().setForeground(PRIMARY_DARK);
        table.getTableHeader().setPreferredSize(new Dimension(0, 32));
    }

    public static void applyCurrencyRenderer(JTable table, int columnIndex) {
        if (columnIndex < 0 || columnIndex >= table.getColumnModel().getColumnCount()) {
            return;
        }
        table.getColumnModel().getColumn(columnIndex).setCellRenderer(new CurrencyRenderer());
    }

    public static void applyStatusRenderer(JTable table, int columnIndex) {
        if (columnIndex < 0 || columnIndex >= table.getColumnModel().getColumnCount()) {
            return;
        }
        table.getColumnModel().getColumn(columnIndex).setCellRenderer(new StatusRenderer());
    }

    public static void applyDateRenderer(JTable table, int columnIndex) {
        if (columnIndex < 0 || columnIndex >= table.getColumnModel().getColumnCount()) {
            return;
        }
        table.getColumnModel().getColumn(columnIndex).setCellRenderer(new DateRenderer());
    }

    public static String formatRupiah(double amount) {
        NumberFormat format = NumberFormat.getNumberInstance(new Locale("id", "ID"));
        format.setMaximumFractionDigits(0);
        format.setMinimumFractionDigits(0);
        return "Rp " + format.format(amount);
    }

    private static final class CurrencyRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                boolean hasFocus, int row, int column) {
            super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
            setHorizontalAlignment(SwingConstants.RIGHT);
            setFont(FONT_TABLE);
            if (value instanceof Number) {
                setText(formatRupiah(((Number) value).doubleValue()));
            }
            return this;
        }
    }

    private static final class DateRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                boolean hasFocus, int row, int column) {
            super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
            setHorizontalAlignment(SwingConstants.CENTER);
            setFont(FONT_TABLE);
            if (value instanceof LocalDate) {
                setText(((LocalDate) value).format(DATE_FORMAT));
            } else if (value instanceof Date) {
                setText(new SimpleDateFormat("dd/MM/yyyy").format((Date) value));
            }
            return this;
        }
    }

    private static final class StatusRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                boolean hasFocus, int row, int column) {
            super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);

            String raw = value == null ? "" : value.toString();
            setText(translateStatus(raw));
            setHorizontalAlignment(SwingConstants.CENTER);
            setFont(FONT_BUTTON);
            setOpaque(true);

            if (isSelected) {
                setBackground(table.getSelectionBackground());
                setForeground(table.getSelectionForeground());
                return this;
            }

            Color background;
            Color foreground;
            switch (raw) {
                case "WAITING":
                case "PENDING":
                    background = new Color(0xFFF4E5);
                    foreground = WARNING;
                    break;
                case "IN_CONSULTATION":
                    background = PRIMARY_LIGHT;
                    foreground = PRIMARY_DARK;
                    break;
                case "IN_PHARMACY":
                    background = new Color(0xE8F5E9);
                    foreground = SUCCESS;
                    break;
                case "IN_CASHIER":
                    background = new Color(0xE3F2FD);
                    foreground = PRIMARY;
                    break;
                case "COMPLETED":
                case "PROCESSED":
                case "LUNAS":
                    background = new Color(0xE8F5E9);
                    foreground = SUCCESS;
                    break;
                case "BELUM DIBAYAR":
                    background = new Color(0xFFEBEE);
                    foreground = new Color(0xC62828);
                    break;
                case "CANCELLED":
                    background = new Color(0xF3F4F6);
                    foreground = MUTED;
                    break;
                default:
                    background = SURFACE;
                    foreground = TEXT;
            }
            setBackground(background);
            setForeground(foreground);
            return this;
        }

        private String translateStatus(String status) {
            switch (status) {
                case "WAITING":
                    return "Menunggu";
                case "IN_CONSULTATION":
                    return "Diperiksa";
                case "IN_PHARMACY":
                    return "Farmasi";
                case "IN_CASHIER":
                    return "Kasir";
                case "COMPLETED":
                    return "Selesai";
                case "CANCELLED":
                    return "Batal";
                case "PENDING":
                    return "Menunggu";
                case "PROCESSED":
                    return "Diproses";
                case "LUNAS":
                    return "Lunas";
                case "BELUM DIBAYAR":
                    return "Belum Dibayar";
                default:
                    return status;
            }
        }
    }
}
