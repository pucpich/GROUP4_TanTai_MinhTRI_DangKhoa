package com.example.electricitybilling;

import com.example.electricitybilling.ui.MainFrame;
import javax.swing.*;

public class Main {
    public static void main(String[] args) {
        // Cải thiện rendering trên Windows
        System.setProperty("awt.useSystemAAFontSettings", "on");
        System.setProperty("swing.aatext", "true");

        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ignored) {}

            BillingService service = new BillingService();
            MainFrame frame = new MainFrame(service);
            frame.setVisible(true);
        });
    }
}