package com.streetfood.ui;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import java.awt.*;

public class BadgeRenderer extends DefaultTableCellRenderer {

    @Override
    public Component getTableCellRendererComponent(JTable table, Object value,
                                                   boolean isSelected, boolean hasFocus, int row, int column) {
        if (value == null) {
            return super.getTableCellRendererComponent(table, "", isSelected, hasFocus, row, column);
        }

        String str = value.toString().trim();
        String type;
        if (str.equalsIgnoreCase("COMPLETED") || str.equalsIgnoreCase("ACTIVE") || str.equalsIgnoreCase("IN STOCK")) {
            type = "SUCCESS";
        } else if (str.equalsIgnoreCase("PENDING") || str.equalsIgnoreCase("LOW STOCK") || str.equalsIgnoreCase("PREPARING")) {
            type = "WARNING";
        } else if (str.equalsIgnoreCase("CANCELLED") || str.equalsIgnoreCase("INACTIVE") || str.equalsIgnoreCase("OUT OF STOCK")) {
            type = "DANGER";
        } else if (str.equalsIgnoreCase("CONFIRMED")) {
            type = "INFO";
        } else if (str.equalsIgnoreCase("READY FOR PICKUP") || str.equalsIgnoreCase("READY_FOR_PICKUP")) {
            type = "READY_FOR_PICKUP";
        } else {
            type = "DEFAULT";
        }

        JLabel badge = Theme.createBadge(str, type);
        JPanel wrapper = new JPanel(new GridBagLayout());
        wrapper.setOpaque(true);
        wrapper.setBackground(isSelected ? table.getSelectionBackground() : Color.WHITE);
        wrapper.add(badge);
        return wrapper;
    }
}
