package com.streetfood;

import com.formdev.flatlaf.FlatLightLaf;
import com.streetfood.ui.AppFrame;
import com.streetfood.ui.Theme;

import javax.swing.*;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                // Setup FlatLaf modern Light Look and Feel
                FlatLightLaf.setup();
                Theme.applyGlobalDefaults();
            } catch (Throwable t) {
                try {
                    UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
                } catch (Exception ignored) {}
            }
            new AppFrame().setVisible(true);
        });
    }
}
