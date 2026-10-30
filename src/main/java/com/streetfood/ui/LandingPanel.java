package com.streetfood.ui;

import javax.swing.*;
import javax.swing.border.Border;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

public class LandingPanel extends JPanel {

    public LandingPanel(Runnable onOpenStudent, Runnable onOpenAdmin) {
        setLayout(new GridBagLayout());
        setBackground(Theme.SLATE_50);

        JPanel container = new JPanel();
        container.setOpaque(false);
        container.setLayout(new BoxLayout(container, BoxLayout.Y_AXIS));
        container.setBorder(new EmptyBorder(30, 40, 30, 40));

        // Brand Banner
        JLabel brandIcon = new JLabel("🍢", SwingConstants.CENTER);
        brandIcon.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 46));
        brandIcon.setAlignmentX(CENTER_ALIGNMENT);

        JLabel brandTitle = new JLabel("STREETFOOD");
        brandTitle.setFont(Theme.FONT_HERO);
        brandTitle.setForeground(Theme.ORANGE_PRIMARY);
        brandTitle.setAlignmentX(CENTER_ALIGNMENT);

        JLabel subtitle = new JLabel("Campus Ordering & Live Inventory System");
        subtitle.setFont(Theme.FONT_SUBTITLE);
        subtitle.setForeground(Theme.NAVY_900);
        subtitle.setAlignmentX(CENTER_ALIGNMENT);

        JLabel desc = new JLabel("Freshly prepared street-style favorites, lightning-fast ordering, and automated inventory control.");
        desc.setFont(Theme.FONT_BODY);
        desc.setForeground(Theme.NAVY_700);
        desc.setAlignmentX(CENTER_ALIGNMENT);

        container.add(brandIcon);
        container.add(Box.createVerticalStrut(8));
        container.add(brandTitle);
        container.add(Box.createVerticalStrut(4));
        container.add(subtitle);
        container.add(Box.createVerticalStrut(6));
        container.add(desc);
        container.add(Box.createVerticalStrut(32));

        // Two Cards Side-by-Side
        JPanel cardsRow = new JPanel(new GridLayout(1, 2, 24, 0));
        cardsRow.setOpaque(false);
        cardsRow.setPreferredSize(new Dimension(740, 240));

        // Student Card
        JPanel studentCard = createPersonaCard(
                "🍔",
                "Student Kiosk",
                "Browse fresh BBQ, snacks, rice meals, coolers, and desserts. Order with real-time stock checks.",
                "Order Food Now →",
                true,
                onOpenStudent
        );

        // Admin Card
        JPanel adminCard = createPersonaCard(
                "📊",
                "Staff & Management",
                "Manage food catalog, categories, track low-stock notifications, update order statuses, and inspect sales.",
                "Admin Sign In →",
                false,
                onOpenAdmin
        );

        cardsRow.add(studentCard);
        cardsRow.add(adminCard);
        container.add(cardsRow);

        // Footer Info Bar
        container.add(Box.createVerticalStrut(28));
        JPanel footerBar = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 0));
        footerBar.setOpaque(false);

        footerBar.add(Theme.createBadge("⚡ Instant Pickup", "SUCCESS"));
        footerBar.add(Theme.createBadge("📦 Real-time Inventory", "INFO"));
        footerBar.add(Theme.createBadge("🔒 Secure BCrypt Auth", "PURPLE"));

        container.add(footerBar);

        add(container);
    }

    private JPanel createPersonaCard(String emoji, String title, String description,
                                     String buttonText, boolean isPrimary, Runnable action) {
        JPanel card = new JPanel(new BorderLayout(0, 12));
        card.setBackground(Color.WHITE);

        Border normalBorder = new CompoundBorder(
                new LineBorder(Theme.BORDER, 1, true),
                new EmptyBorder(24, 24, 24, 24)
        );
        Border highlightBorder = new CompoundBorder(
                new LineBorder(isPrimary ? Theme.ORANGE_PRIMARY : Theme.NAVY_800, 2, true),
                new EmptyBorder(23, 23, 23, 23)
        );
        card.setBorder(normalBorder);

        card.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                card.setBorder(highlightBorder);
            }
            @Override
            public void mouseExited(MouseEvent e) {
                card.setBorder(normalBorder);
            }
        });

        // Top: Icon + Title
        JPanel top = new JPanel(new BorderLayout(10, 0));
        top.setOpaque(false);
        JLabel icon = new JLabel(emoji);
        icon.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 28));

        JLabel titleLbl = new JLabel(title);
        titleLbl.setFont(Theme.FONT_TITLE);
        titleLbl.setForeground(Theme.NAVY_900);

        top.add(icon, BorderLayout.WEST);
        top.add(titleLbl, BorderLayout.CENTER);
        card.add(top, BorderLayout.NORTH);

        // Center: Description
        JTextArea descArea = new JTextArea(description);
        descArea.setFont(Theme.FONT_BODY);
        descArea.setForeground(Theme.NAVY_700);
        descArea.setLineWrap(true);
        descArea.setWrapStyleWord(true);
        descArea.setEditable(false);
        descArea.setOpaque(false);
        descArea.setFocusable(false);
        card.add(descArea, BorderLayout.CENTER);

        // Bottom: Action Button
        JButton actionBtn = isPrimary
                ? Theme.createPrimaryButton(buttonText)
                : Theme.createSecondaryButton(buttonText);
        actionBtn.addActionListener(e -> action.run());
        card.add(actionBtn, BorderLayout.SOUTH);

        return card;
    }
}
