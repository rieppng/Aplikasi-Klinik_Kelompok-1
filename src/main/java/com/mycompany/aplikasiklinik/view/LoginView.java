package com.mycompany.aplikasiklinik.view;

import com.mycompany.aplikasiklinik.util.UITheme;
import java.awt.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

/**
 * Tampilan login pengguna.
 */
public class LoginView extends JFrame {

    private JTextField txtUsername;
    private JPasswordField txtPassword;
    private JButton btnLogin;
    private JButton btnCancel;

    public LoginView() {
        setTitle("Login - Sistem Informasi Klinik");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);

        initializeComponents();
        setupLayout();

        pack();
        setMinimumSize(getSize());
        setLocationRelativeTo(null);
        getRootPane().setDefaultButton(btnLogin);
    }

    private void initializeComponents() {
        txtUsername = new JTextField(22);
        txtPassword = new JPasswordField(22);
        btnLogin = new JButton("Masuk");
        btnCancel = new JButton("Keluar");

        UITheme.styleTextField(txtUsername);
        UITheme.styleTextField(txtPassword);
        UITheme.stylePrimaryButton(btnLogin);
        UITheme.styleSecondaryButton(btnCancel);

        txtUsername.putClientProperty("JTextField.placeholderText", "Masukkan username");
        txtPassword.putClientProperty("JTextField.placeholderText", "Masukkan password");

        btnCancel.addActionListener(e -> {
            int confirm = JOptionPane.showConfirmDialog(this,
                    "Keluar dari aplikasi?", "Konfirmasi", JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) {
                dispose();
                System.exit(0);
            }
        });
    }

    private void setupLayout() {
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(UITheme.BACKGROUND);
        root.setBorder(new EmptyBorder(24, 24, 24, 24));

        JPanel card = new JPanel(new GridBagLayout());
        card.setBackground(UITheme.SURFACE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UITheme.BORDER, 1, true),
                new EmptyBorder(28, 32, 24, 32)));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 6, 6, 6);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel lblBrand = new JLabel("Klinik Sehat Sejahtera");
        lblBrand.setFont(UITheme.FONT_TITLE);
        lblBrand.setForeground(UITheme.PRIMARY_DARK);

        JLabel lblSubtitle = new JLabel("Silakan masuk untuk melanjutkan");
        lblSubtitle.setFont(UITheme.FONT_BODY);
        lblSubtitle.setForeground(UITheme.MUTED);

        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        gbc.anchor = GridBagConstraints.CENTER;
        card.add(lblBrand, gbc);

        gbc.gridy = 1;
        gbc.insets = new Insets(2, 6, 18, 6);
        card.add(lblSubtitle, gbc);

        gbc.gridwidth = 1;
        gbc.anchor = GridBagConstraints.WEST;
        gbc.insets = new Insets(6, 6, 4, 6);

        gbc.gridx = 0;
        gbc.gridy = 2;
        JLabel lblUser = new JLabel("Username");
        lblUser.setFont(UITheme.FONT_SUBHEADING);
        lblUser.setForeground(UITheme.TEXT);
        card.add(lblUser, gbc);

        gbc.gridx = 0;
        gbc.gridy = 3;
        gbc.gridwidth = 2;
        card.add(txtUsername, gbc);

        gbc.gridy = 4;
        gbc.gridwidth = 1;
        JLabel lblPass = new JLabel("Password");
        lblPass.setFont(UITheme.FONT_SUBHEADING);
        lblPass.setForeground(UITheme.TEXT);
        card.add(lblPass, gbc);

        gbc.gridx = 0;
        gbc.gridy = 5;
        gbc.gridwidth = 2;
        card.add(txtPassword, gbc);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        buttonPanel.setOpaque(false);
        buttonPanel.add(btnCancel);
        buttonPanel.add(btnLogin);

        gbc.gridy = 6;
        gbc.insets = new Insets(18, 6, 0, 6);
        card.add(buttonPanel, gbc);

        root.add(card, BorderLayout.CENTER);
        add(root);
    }

    public String getUsernameInput() {
        return txtUsername.getText();
    }

    public String getPasswordInput() {
        return new String(txtPassword.getPassword());
    }

    public JButton getBtnLogin() {
        return btnLogin;
    }

    public void showMessage(String message) {
        JOptionPane.showMessageDialog(this, message);
    }
}
