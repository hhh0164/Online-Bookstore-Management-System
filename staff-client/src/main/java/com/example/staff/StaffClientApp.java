package com.example.staff;

import com.example.staff.ui.LoginFrame;
import com.formdev.flatlaf.FlatLightLaf;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;

public class StaffClientApp {

    public static void main(String[] args) {
        FlatLightLaf.setup();
        try {
            UIManager.setLookAndFeel(new FlatLightLaf());
        } catch (Exception ignored) {
            // FlatLaf 失败时使用默认外观。
        }
        SwingUtilities.invokeLater(() -> new LoginFrame().setVisible(true));
    }
}
