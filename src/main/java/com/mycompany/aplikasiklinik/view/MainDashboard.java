package com.mycompany.aplikasiklinik.view;

import com.mycompany.aplikasiklinik.util.UITheme;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

/**
 * Frame utama aplikasi yang menampung panel fitur berdasarkan role pengguna.
 */
public class MainDashboard extends JFrame {

    private final CardLayout cardLayout = new CardLayout();
    private final JPanel mainPanel = new JPanel(cardLayout);

    private final AdminPanel adminPanel = new AdminPanel();
    private final ReceptionistPanel receptionistPanel = new ReceptionistPanel();
    private final DoctorPanel doctorPanel = new DoctorPanel();
    private final InventoryPanel inventoryPanel = new InventoryPanel();
    private final CashierPanel cashierPanel = new CashierPanel();

    private final JButton btnLogout = new JButton("Logout");
    private final JLabel lblSubtitle = new JLabel("Silakan pilih menu");

    public MainDashboard() {
        setTitle("Sistem Informasi Klinik - Dashboard");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(1100, 700));
        setSize(1200, 760);
        setLocationRelativeTo(null);

        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(UITheme.PRIMARY_DARK);
        headerPanel.setBorder(new EmptyBorder(12, 18, 12, 18));

        JPanel titlePanel = new JPanel();
        titlePanel.setOpaque(false);
        titlePanel.setLayout(new BoxLayout(titlePanel, BoxLayout.Y_AXIS));

        JLabel title = new JLabel("Klinik Sehat Sejahtera");
        title.setForeground(Color.WHITE);
        title.setFont(UITheme.FONT_TITLE);

        lblSubtitle.setForeground(new Color(0xD8E8F8));
        lblSubtitle.setFont(UITheme.FONT_SMALL);

        titlePanel.add(title);
        titlePanel.add(Box.createVerticalStrut(2));
        titlePanel.add(lblSubtitle);

        UITheme.styleHeaderButton(btnLogout);

        headerPanel.add(titlePanel, BorderLayout.WEST);
        headerPanel.add(btnLogout, BorderLayout.EAST);

        mainPanel.setBackground(UITheme.BACKGROUND);
        mainPanel.setBorder(new EmptyBorder(8, 8, 8, 8));

        mainPanel.add(adminPanel, "ADMIN");
        mainPanel.add(receptionistPanel, "RECEPTIONIST");
        mainPanel.add(doctorPanel, "DOCTOR");
        mainPanel.add(inventoryPanel, "PHARMACIST");
        mainPanel.add(cashierPanel, "CASHIER");

        add(headerPanel, BorderLayout.NORTH);
        add(mainPanel, BorderLayout.CENTER);
    }

    /**
     * Mengganti tampilan panel aktif berdasarkan role pengguna.
     */
    public void showPanel(String roleName) {
        switch (roleName) {
            case "SUPERADMIN":
                lblSubtitle.setText("Mode: Super Admin");
                cardLayout.show(mainPanel, "ADMIN");
                break;
            case "RECEPTIONIST":
                lblSubtitle.setText("Mode: Resepsionis");
                cardLayout.show(mainPanel, "RECEPTIONIST");
                break;
            case "DOCTOR":
                lblSubtitle.setText("Mode: Dokter");
                cardLayout.show(mainPanel, "DOCTOR");
                break;
            case "PHARMACIST":
                lblSubtitle.setText("Mode: Apoteker");
                cardLayout.show(mainPanel, "PHARMACIST");
                break;
            case "CASHIER":
                lblSubtitle.setText("Mode: Kasir");
                cardLayout.show(mainPanel, "CASHIER");
                break;
            default:
                JOptionPane.showMessageDialog(this, "Role tidak dikenali!", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    public JButton getBtnLogout() {
        return btnLogout;
    }

    public AdminPanel getAdminPanel() {
        return adminPanel;
    }

    public ReceptionistPanel getReceptionistPanel() {
        return receptionistPanel;
    }

    public DoctorPanel getDoctorPanel() {
        return doctorPanel;
    }

    public InventoryPanel getInventoryPanel() {
        return inventoryPanel;
    }

    public CashierPanel getCashierPanel() {
        return cashierPanel;
    }

    public CardLayout getCardLayout() {
        return cardLayout;
    }

    public JPanel getMainPanel() {
        return mainPanel;
    }
}
