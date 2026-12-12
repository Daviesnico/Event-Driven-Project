package com.hospital;

import com.hospital.util.AppPrefs;
import com.hospital.view.LoginFrame;
import com.hospital.view.ui.Theme;

import javax.swing.*;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            Theme.install(AppPrefs.darkTheme());
            new LoginFrame().setVisible(true);
        });
    }
}
