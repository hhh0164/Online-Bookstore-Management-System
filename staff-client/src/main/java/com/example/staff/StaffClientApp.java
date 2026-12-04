package com.example.staff;

import com.example.staff.api.ApiClient;
import com.example.staff.ui.LoginDialog;
import com.example.staff.ui.MainFrame;
import com.formdev.flatlaf.FlatLightLaf;

import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

public final class StaffClientApp {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                FlatLightLaf.setup();
                UIManager.put("OptionPane.okButtonText", "确定");
                UIManager.put("OptionPane.cancelButtonText", "取消");
            } catch (Exception ignored) {
                // use default L&F
            }
            String baseUrl = System.getenv().getOrDefault("BOOKSTORE_API_URL", "http://localhost:8080");
            ApiClient api = new ApiClient(baseUrl);
            var login = new LoginDialog(null, api);
            login.setVisible(true);
            if (!login.isSucceeded()) {
                System.exit(0);
            }
            MainFrame frame = new MainFrame(api, login.getUser());
            frame.setVisible(true);
        });
    }

    public static void showError(String message) {
        JOptionPane.showMessageDialog(null, message, "错误", JOptionPane.ERROR_MESSAGE);
    }

    public static void showInfo(String message) {
        JOptionPane.showMessageDialog(null, message, "提示", JOptionPane.INFORMATION_MESSAGE);
    }
}