package com.streetfood.ui;

import com.streetfood.dao.AdminDao;

import javax.swing.*;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import java.awt.*;
import java.util.function.Consumer;

public class LoginPanel extends JPanel {

    public LoginPanel(Consumer<String> onLoginSuccess, Runnable onBack) {
        setLayout(new GridBagLayout());
        setBackground(Theme.SLATE_50);

        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(Color.WHITE);
        card.setBorder(new CompoundBorder(
                new LineBorder(Theme.BORDER, 1, true),
                new EmptyBorder(32, 40, 32, 40)
        ));
        card.setPreferredSize(new Dimension(420, 480));

        // Header
        JLabel icon = new JLabel("🛡️", SwingConstants.CENTER);
        icon.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 36));
        icon.setAlignmentX(CENTER_ALIGNMENT);

        JLabel title = new JLabel("Admin Sign In");
        title.setFont(Theme.FONT_TITLE);
        title.setForeground(Theme.NAVY_900);
        title.setAlignmentX(CENTER_ALIGNMENT);

        JLabel subtitle = new JLabel("Enter your credentials to access the management portal");
        subtitle.setFont(Theme.FONT_BODY);
        subtitle.setForeground(Theme.NAVY_700);
        subtitle.setAlignmentX(CENTER_ALIGNMENT);

        card.add(icon);
        card.add(Box.createVerticalStrut(8));
        card.add(title);
        card.add(Box.createVerticalStrut(4));
        card.add(subtitle);
        card.add(Box.createVerticalStrut(24));

        // Username Field
        JLabel userLabel = new JLabel("Username");
        userLabel.setFont(Theme.FONT_BODY_BOLD);
        userLabel.setForeground(Theme.NAVY_800);
        userLabel.setAlignmentX(LEFT_ALIGNMENT);

        JTextField userField = Theme.createTextField("Enter username (e.g. admin)");
        userField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        userField.setAlignmentX(LEFT_ALIGNMENT);

        card.add(userLabel);
        card.add(Box.createVerticalStrut(6));
        card.add(userField);
        card.add(Box.createVerticalStrut(14));

        // Password Field
        JLabel passLabel = new JLabel("Password");
        passLabel.setFont(Theme.FONT_BODY_BOLD);
        passLabel.setForeground(Theme.NAVY_800);
        passLabel.setAlignmentX(LEFT_ALIGNMENT);

        JPasswordField passField = new JPasswordField();
        passField.setFont(Theme.FONT_BODY);
        passField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        passField.setAlignmentX(LEFT_ALIGNMENT);

        JCheckBox showPass = new JCheckBox("Show password");
        showPass.setFont(Theme.FONT_SMALL);
        showPass.setOpaque(false);
        showPass.setAlignmentX(LEFT_ALIGNMENT);
        showPass.addActionListener(e -> passField.setEchoChar(showPass.isSelected() ? (char) 0 : '•'));

        card.add(passLabel);
        card.add(Box.createVerticalStrut(6));
        card.add(passField);
        card.add(Box.createVerticalStrut(6));
        card.add(showPass);
        card.add(Box.createVerticalStrut(20));

        // Login Button
        JButton loginBtn = Theme.createPrimaryButton("Sign In to Admin Portal");
        loginBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        loginBtn.setAlignmentX(LEFT_ALIGNMENT);

        loginBtn.addActionListener(e -> {
            String username = userField.getText().trim();
            String password = new String(passField.getPassword());
            if (username.isEmpty() || password.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please enter both username and password.", "Input Required", JOptionPane.WARNING_MESSAGE);
                return;
            }

            try {
                AdminDao dao = new AdminDao();
                if (dao.authenticate(username, password)) {
                    onLoginSuccess.accept(username);
                } else {
                    JOptionPane.showMessageDialog(this, "Invalid username or password.", "Authentication Failed", JOptionPane.ERROR_MESSAGE);
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Connection error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        // Allow pressing Enter to submit
        passField.addActionListener(e -> loginBtn.doClick());
        userField.addActionListener(e -> passField.requestFocusInWindow());

        card.add(loginBtn);
        card.add(Box.createVerticalStrut(10));

        // Back Button
        JButton backBtn = Theme.createOutlineButton("Back to Home");
        backBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        backBtn.setAlignmentX(LEFT_ALIGNMENT);
        backBtn.addActionListener(e -> onBack.run());
        card.add(backBtn);

        // Helper Note
        card.add(Box.createVerticalStrut(18));
        JPanel note = new JPanel(new FlowLayout(FlowLayout.CENTER));
        note.setOpaque(false);
        JLabel noteLbl = new JLabel("Default Admin: admin / Admin@123");
        noteLbl.setFont(Theme.FONT_SMALL);
        noteLbl.setForeground(Theme.NAVY_700);
        note.add(noteLbl);
        card.add(note);

        add(card);
    }
}
