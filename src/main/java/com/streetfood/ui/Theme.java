package com.streetfood.ui;

import com.formdev.flatlaf.FlatClientProperties;

import javax.swing.*;
import javax.swing.border.Border;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.table.DefaultTableCellRenderer;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.math.BigDecimal;
import java.text.NumberFormat;
import java.util.Locale;

public final class Theme {

    // Primary Colors
    public static final Color NAVY_900 = new Color(15, 23, 42);      // #0F172A
    public static final Color NAVY_800 = new Color(30, 41, 59);      // #1E293B
    public static final Color NAVY_700 = new Color(51, 65, 85);      // #334155
    public static final Color SLATE_100 = new Color(241, 245, 249);  // #F1F5F9
    public static final Color SLATE_50  = new Color(248, 250, 252);  // #F8FAFC
    public static final Color BORDER    = new Color(226, 232, 240);  // #E2E8F0
    public static final Color BORDER_DARK = new Color(203, 213, 225); // #CBD5E1

    // Brand Accent Colors
    public static final Color ORANGE_PRIMARY = new Color(234, 88, 12);    // #EA580C
    public static final Color ORANGE_HOVER   = new Color(194, 65, 12);    // #C2410C
    public static final Color ORANGE_LIGHT   = new Color(255, 247, 237);  // #FFF7ED
    public static final Color ORANGE_BORDER  = new Color(254, 215, 170);  // #FED7AA

    // Semantic Status Colors
    public static final Color GREEN_BG     = new Color(236, 253, 245);  // #ECFDF5
    public static final Color GREEN_TEXT   = new Color(6, 95, 70);      // #065F46
    public static final Color GREEN_BORDER = new Color(167, 243, 208);  // #A7F3D0

    public static final Color AMBER_BG     = new Color(255, 251, 235);  // #FFFBEB
    public static final Color AMBER_TEXT   = new Color(146, 64, 14);    // #92400E
    public static final Color AMBER_BORDER = new Color(253, 230, 138);  // #FDE68A

    public static final Color RED_BG       = new Color(254, 242, 242);  // #FEF2F2
    public static final Color RED_TEXT     = new Color(153, 27, 27);    // #991B1B
    public static final Color RED_BORDER   = new Color(254, 202, 202);  // #FECACA

    public static final Color BLUE_BG      = new Color(239, 246, 255);  // #EFF6FF
    public static final Color BLUE_TEXT    = new Color(30, 64, 175);    // #1E40AF
    public static final Color BLUE_BORDER  = new Color(191, 219, 254);  // #BFDBFE

    public static final Color PURPLE_BG     = new Color(245, 243, 255); // #F5F3FF
    public static final Color PURPLE_TEXT   = new Color(91, 33, 182);   // #5B21B6
    public static final Color PURPLE_BORDER = new Color(221, 214, 254); // #DDD6FE

    public static final Color TEAL_BG       = new Color(240, 253, 250); // #F0FDFA
    public static final Color TEAL_TEXT     = new Color(17, 94, 89);    // #115E59
    public static final Color TEAL_BORDER   = new Color(153, 246, 228); // #99F6E4

    // Typography Fonts
    public static final Font FONT_HERO      = new Font("Segoe UI", Font.BOLD, 28);
    public static final Font FONT_TITLE     = new Font("Segoe UI", Font.BOLD, 22);
    public static final Font FONT_SUBTITLE  = new Font("Segoe UI", Font.BOLD, 16);
    public static final Font FONT_HEADER    = new Font("Segoe UI", Font.BOLD, 14);
    public static final Font FONT_BODY      = new Font("Segoe UI", Font.PLAIN, 13);
    public static final Font FONT_BODY_BOLD = new Font("Segoe UI", Font.BOLD, 13);
    public static final Font FONT_SMALL     = new Font("Segoe UI", Font.PLAIN, 11);
    public static final Font FONT_SMALL_BOLD= new Font("Segoe UI", Font.BOLD, 11);
    public static final Font FONT_PRICE     = new Font("Segoe UI", Font.BOLD, 18);

    private static final NumberFormat CURRENCY_FORMAT = NumberFormat.getCurrencyInstance(new Locale("en", "PH"));

    private Theme() {}

    public static void applyGlobalDefaults() {
        UIManager.put("Button.arc", 10);
        UIManager.put("Component.arc", 10);
        UIManager.put("ProgressBar.arc", 10);
        UIManager.put("TextComponent.arc", 10);
        UIManager.put("ScrollBar.thumbArc", 10);
        UIManager.put("ScrollBar.width", 10);
        UIManager.put("Table.selectionBackground", new Color(254, 237, 232));
        UIManager.put("Table.selectionForeground", NAVY_900);
        UIManager.put("Table.showHorizontalLines", true);
        UIManager.put("Table.showVerticalLines", false);
        UIManager.put("Table.gridColor", new Color(241, 245, 249));
    }

    public static String formatCurrency(BigDecimal amount) {
        if (amount == null) return "₱0.00";
        return "₱" + String.format("%,.2f", amount);
    }

    public static JButton createPrimaryButton(String text) {
        JButton b = new JButton(text);
        b.setFont(FONT_BODY_BOLD);
        b.setForeground(Color.WHITE);
        b.setBackground(ORANGE_PRIMARY);
        b.setFocusPainted(false);
        b.setCursor(new Cursor(Cursor.HAND_CURSOR));
        b.setBorder(new EmptyBorder(9, 18, 9, 18));
        b.putClientProperty(FlatClientProperties.BUTTON_TYPE, FlatClientProperties.BUTTON_TYPE_ROUND_RECT);
        b.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                if (b.isEnabled()) b.setBackground(ORANGE_HOVER);
            }
            @Override
            public void mouseExited(MouseEvent e) {
                if (b.isEnabled()) b.setBackground(ORANGE_PRIMARY);
            }
        });
        return b;
    }

    public static JButton createSecondaryButton(String text) {
        JButton b = new JButton(text);
        b.setFont(FONT_BODY_BOLD);
        b.setForeground(Color.WHITE);
        b.setBackground(NAVY_800);
        b.setFocusPainted(false);
        b.setCursor(new Cursor(Cursor.HAND_CURSOR));
        b.setBorder(new EmptyBorder(9, 16, 9, 16));
        b.putClientProperty(FlatClientProperties.BUTTON_TYPE, FlatClientProperties.BUTTON_TYPE_ROUND_RECT);
        b.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                if (b.isEnabled()) b.setBackground(NAVY_700);
            }
            @Override
            public void mouseExited(MouseEvent e) {
                if (b.isEnabled()) b.setBackground(NAVY_800);
            }
        });
        return b;
    }

    public static JButton createOutlineButton(String text) {
        JButton b = new JButton(text);
        b.setFont(FONT_BODY_BOLD);
        b.setForeground(NAVY_800);
        b.setBackground(Color.WHITE);
        b.setFocusPainted(false);
        b.setCursor(new Cursor(Cursor.HAND_CURSOR));
        b.setBorder(new CompoundBorder(new LineBorder(BORDER, 1, true), new EmptyBorder(8, 14, 8, 14)));
        b.putClientProperty(FlatClientProperties.BUTTON_TYPE, FlatClientProperties.BUTTON_TYPE_ROUND_RECT);
        b.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                if (b.isEnabled()) b.setBackground(SLATE_100);
            }
            @Override
            public void mouseExited(MouseEvent e) {
                if (b.isEnabled()) b.setBackground(Color.WHITE);
            }
        });
        return b;
    }

    public static JButton createDangerButton(String text) {
        JButton b = new JButton(text);
        b.setFont(FONT_BODY_BOLD);
        b.setForeground(RED_TEXT);
        b.setBackground(RED_BG);
        b.setFocusPainted(false);
        b.setCursor(new Cursor(Cursor.HAND_CURSOR));
        b.setBorder(new CompoundBorder(new LineBorder(RED_BORDER, 1, true), new EmptyBorder(8, 14, 8, 14)));
        b.putClientProperty(FlatClientProperties.BUTTON_TYPE, FlatClientProperties.BUTTON_TYPE_ROUND_RECT);
        b.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                if (b.isEnabled()) b.setBackground(new Color(254, 226, 226));
            }
            @Override
            public void mouseExited(MouseEvent e) {
                if (b.isEnabled()) b.setBackground(RED_BG);
            }
        });
        return b;
    }

    public static JPanel createCard() {
        JPanel card = new JPanel();
        card.setBackground(Color.WHITE);
        card.setBorder(new CompoundBorder(
                new LineBorder(BORDER, 1, true),
                new EmptyBorder(16, 18, 16, 18)
        ));
        return card;
    }

    public static JTextField createTextField(String placeholder) {
        JTextField tf = new JTextField();
        tf.setFont(FONT_BODY);
        tf.setPreferredSize(new Dimension(tf.getPreferredSize().width, 36));
        tf.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, placeholder);
        tf.putClientProperty(FlatClientProperties.TEXT_FIELD_SHOW_CLEAR_BUTTON, true);
        return tf;
    }

    public static JPanel createHeader(String titleText, String subtitleText) {
        JPanel p = new JPanel(new GridLayout(2, 1, 0, 4));
        p.setOpaque(false);
        p.setBorder(new EmptyBorder(4, 4, 16, 4));

        JLabel title = new JLabel(titleText);
        title.setFont(FONT_TITLE);
        title.setForeground(NAVY_900);

        JLabel sub = new JLabel(subtitleText);
        sub.setFont(FONT_BODY);
        sub.setForeground(NAVY_700);

        p.add(title);
        p.add(sub);
        return p;
    }

    public static JPanel createStatCard(String title, JLabel valueLabel, String subtitle, Color valueColor) {
        JPanel card = createCard();
        card.setLayout(new BorderLayout(0, 4));

        JLabel titleLbl = new JLabel(title);
        titleLbl.setFont(FONT_BODY_BOLD);
        titleLbl.setForeground(NAVY_700);

        valueLabel.setFont(FONT_PRICE);
        valueLabel.setForeground(valueColor != null ? valueColor : NAVY_900);

        JLabel subLbl = new JLabel(subtitle);
        subLbl.setFont(FONT_SMALL);
        subLbl.setForeground(new Color(100, 116, 139));

        JPanel textStack = new JPanel(new GridLayout(3, 1, 0, 2));
        textStack.setOpaque(false);
        textStack.add(titleLbl);
        textStack.add(valueLabel);
        textStack.add(subLbl);

        card.add(textStack, BorderLayout.CENTER);
        return card;
    }

    public static void styleTable(JTable table) {
        table.setRowHeight(40);
        table.setFont(FONT_BODY);
        table.setGridColor(SLATE_100);
        table.setShowHorizontalLines(true);
        table.setShowVerticalLines(false);
        table.setSelectionBackground(new Color(255, 237, 213));
        table.setSelectionForeground(NAVY_900);
        table.getTableHeader().setFont(FONT_BODY_BOLD);
        table.getTableHeader().setBackground(SLATE_100);
        table.getTableHeader().setForeground(NAVY_800);
        table.getTableHeader().setPreferredSize(new Dimension(0, 36));
        table.getTableHeader().setBorder(new LineBorder(BORDER, 1));
        table.setFillsViewportHeight(true);
    }

    public static JLabel createBadge(String text, String type) {
        JLabel badge = new JLabel(text, SwingConstants.CENTER) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(getBackground());
                g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 14, 14);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        badge.setFont(FONT_SMALL_BOLD);
        badge.setOpaque(false);
        badge.setBorder(new EmptyBorder(3, 10, 3, 10));

        switch (type.toUpperCase()) {
            case "SUCCESS", "AVAILABLE", "IN STOCK", "COMPLETED" -> {
                badge.setBackground(GREEN_BG);
                badge.setForeground(GREEN_TEXT);
            }
            case "WARNING", "LOW STOCK", "PENDING", "PREPARING" -> {
                badge.setBackground(AMBER_BG);
                badge.setForeground(AMBER_TEXT);
            }
            case "DANGER", "OUT OF STOCK", "UNAVAILABLE", "CANCELLED", "INACTIVE" -> {
                badge.setBackground(RED_BG);
                badge.setForeground(RED_TEXT);
            }
            case "INFO", "CONFIRMED" -> {
                badge.setBackground(BLUE_BG);
                badge.setForeground(BLUE_TEXT);
            }
            case "READY_FOR_PICKUP", "PURPLE" -> {
                badge.setBackground(PURPLE_BG);
                badge.setForeground(PURPLE_TEXT);
            }
            default -> {
                badge.setBackground(SLATE_100);
                badge.setForeground(NAVY_800);
            }
        }
        return badge;
    }
}
