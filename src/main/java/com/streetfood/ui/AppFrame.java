package com.streetfood.ui;

import javax.swing.*;
import java.awt.*;

public class AppFrame extends JFrame {

    private final CardLayout cards = new CardLayout();
    private final JPanel rootPanel = new JPanel(cards);

    public AppFrame() {
        super("StreetFood Ordering & Inventory Management System");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1240, 780);
        setMinimumSize(new Dimension(1080, 680));
        setLocationRelativeTo(null);

        // Initialize Views
        showLanding();

        add(rootPanel);
    }

    public void showLanding() {
        LandingPanel landing = new LandingPanel(this::showStudent, this::showLogin);
        rootPanel.add(landing, "LANDING");
        cards.show(rootPanel, "LANDING");
    }

    public void showLogin() {
        LoginPanel login = new LoginPanel(this::showAdmin, this::showLanding);
        rootPanel.add(login, "LOGIN");
        cards.show(rootPanel, "LOGIN");
    }

    public void showStudent() {
        StudentPanel student = new StudentPanel(this::showLanding);
        rootPanel.add(student, "STUDENT");
        cards.show(rootPanel, "STUDENT");
    }

    public void showAdmin(String username) {
        AdminPanel admin = new AdminPanel(username, this::showLanding);
        rootPanel.add(admin, "ADMIN");
        cards.show(rootPanel, "ADMIN");
    }
}
