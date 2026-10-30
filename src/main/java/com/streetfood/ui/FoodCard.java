package com.streetfood.ui;

import com.streetfood.model.Product;

import javax.swing.*;
import javax.swing.border.Border;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.function.Consumer;

public class FoodCard extends JPanel {

    private final Product product;
    private final Consumer<Product> onAddToCart;

    public FoodCard(Product product, Consumer<Product> onAddToCart) {
        this.product = product;
        this.onAddToCart = onAddToCart;

        setLayout(new BorderLayout(8, 10));
        setBackground(Color.WHITE);
        setPreferredSize(new Dimension(280, 210));
        setMaximumSize(new Dimension(320, 220));

        Border defaultBorder = new CompoundBorder(
                new LineBorder(Theme.BORDER, 1, true),
                new EmptyBorder(14, 16, 14, 16)
        );
        Border hoverBorder = new CompoundBorder(
                new LineBorder(Theme.ORANGE_BORDER, 2, true),
                new EmptyBorder(13, 15, 13, 15)
        );
        setBorder(defaultBorder);

        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                setBorder(hoverBorder);
            }
            @Override
            public void mouseExited(MouseEvent e) {
                setBorder(defaultBorder);
            }
        });

        // Top Row: Category pill + Stock Badge
        JPanel topRow = new JPanel(new BorderLayout());
        topRow.setOpaque(false);

        JLabel catBadge = new JLabel(getCategoryEmoji(product.categoryName()) + " " + product.categoryName());
        catBadge.setFont(Theme.FONT_SMALL_BOLD);
        catBadge.setForeground(Theme.NAVY_700);

        String stockType;
        String stockText;
        if (product.stockQuantity() == 0) {
            stockType = "DANGER";
            stockText = "Out of Stock";
        } else if (product.stockQuantity() <= product.lowStockThreshold()) {
            stockType = "WARNING";
            stockText = "Low: " + product.stockQuantity() + " left";
        } else {
            stockType = "SUCCESS";
            stockText = product.stockQuantity() + " in stock";
        }
        JLabel stockBadge = Theme.createBadge(stockText, stockType);

        topRow.add(catBadge, BorderLayout.WEST);
        topRow.add(stockBadge, BorderLayout.EAST);
        add(topRow, BorderLayout.NORTH);

        // Center: Name & Description
        JPanel centerPanel = new JPanel();
        centerPanel.setOpaque(false);
        centerPanel.setLayout(new BoxLayout(centerPanel, BoxLayout.Y_AXIS));

        JLabel nameLabel = new JLabel(product.name());
        nameLabel.setFont(Theme.FONT_SUBTITLE);
        nameLabel.setForeground(Theme.NAVY_900);
        nameLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JTextArea descArea = new JTextArea(product.description());
        descArea.setFont(Theme.FONT_BODY);
        descArea.setForeground(Theme.NAVY_700);
        descArea.setLineWrap(true);
        descArea.setWrapStyleWord(true);
        descArea.setEditable(false);
        descArea.setOpaque(false);
        descArea.setFocusable(false);
        descArea.setAlignmentX(Component.LEFT_ALIGNMENT);
        descArea.setBorder(new EmptyBorder(4, 0, 0, 0));

        centerPanel.add(nameLabel);
        centerPanel.add(Box.createVerticalStrut(4));
        centerPanel.add(descArea);
        add(centerPanel, BorderLayout.CENTER);

        // Bottom Row: Price + Add Button
        JPanel bottomRow = new JPanel(new BorderLayout(8, 0));
        bottomRow.setOpaque(false);

        JLabel priceLabel = new JLabel(Theme.formatCurrency(product.price()));
        priceLabel.setFont(Theme.FONT_PRICE);
        priceLabel.setForeground(Theme.ORANGE_PRIMARY);

        JButton addButton;
        if (product.available()) {
            addButton = Theme.createPrimaryButton("+ Add");
            addButton.addActionListener(e -> onAddToCart.accept(product));
        } else {
            addButton = Theme.createOutlineButton("Unavailable");
            addButton.setEnabled(false);
        }

        bottomRow.add(priceLabel, BorderLayout.WEST);
        bottomRow.add(addButton, BorderLayout.EAST);
        add(bottomRow, BorderLayout.SOUTH);
    }

    private String getCategoryEmoji(String category) {
        if (category == null) return "🍴";
        return switch (category.toLowerCase()) {
            case "grilled" -> "🍢";
            case "snacks" -> "🍟";
            case "meals" -> "🍛";
            case "drinks" -> "🧋";
            case "desserts" -> "🍧";
            default -> "🍴";
        };
    }
}
