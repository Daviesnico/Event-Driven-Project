package com.hospital;

import com.hospital.util.DatabaseConnection;
import com.hospital.view.MainFrame;
import javax.swing.*;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try { UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName()); }
            catch (Exception ignored) { }
            new MainFrame().setVisible(true);
        });
    }
}
