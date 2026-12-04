package com.example.staff.ui;

import com.example.staff.api.ApiClient;
import com.example.staff.api.ApiException;
import com.example.staff.api.ClientConfig;
import com.fasterxml.jackson.databind.JsonNode;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingWorker;
import java.awt.BorderLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;

public class LoginFrame extends JFrame {

    private final JTextField serverField = new JTextField(ClientConfig.serverBaseUrl(), 28);
    private final JTextField loginIdField = new JTextField(20);
    private final JPasswordField passwordField = new JPasswordField(20);
    private final JButton loginButton = new JButton("登录");

    public LoginFrame() {
        super("网上书店 · 店员登录");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 6, 6, 6);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;

        addRow(form, gbc, 0, "服务器地址", serverField);
        addRow(form, gbc, 1, "登录 ID", loginIdField);
        addRow(form, gbc, 2, "密码", passwordField);

        gbc.gridx = 0;
        gbc.gridy = 3;
        gbc.gridwidth = 2;
        form.add(loginButton, gbc);

        add(form, BorderLayout.CENTER);
        getRootPane().setDefaultButton(loginButton);
        loginButton.addActionListener(event -> login());
        pack();
        setLocationRelativeTo(null);
    }

    private void addRow(JPanel panel, GridBagConstraints gbc, int row,
                        String label, java.awt.Component field) {
        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.gridwidth = 1;
        gbc.weightx = 0;
        panel.add(new JLabel(label), gbc);

        gbc.gridx = 1;
        gbc.weightx = 1;
        panel.add(field, gbc);
    }

    private void login() {
        String server = serverField.getText().trim();
        String loginId = loginIdField.getText().trim();
        String password = new String(passwordField.getPassword());

        if (server.isEmpty() || loginId.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this, "请填写服务器地址、登录 ID 和密码。",
                    "提示", JOptionPane.WARNING_MESSAGE);
            return;
        }

        loginButton.setEnabled(false);
        new SwingWorker<JsonNode, Void>() {
            @Override
            protected JsonNode doInBackground() throws Exception {
                return new ApiClient(server).login(loginId, password);
            }

            @Override
            protected void done() {
                loginButton.setEnabled(true);
                try {
                    JsonNode response = get();
                    JsonNode data = response.path("data");
                    String name = data.path("name").asText(loginId);
                    new MainFrame(name).setVisible(true);
                    dispose();
                } catch (Exception ex) {
                    Throwable cause = ex.getCause() == null ? ex : ex.getCause();
                    String message = cause instanceof ApiException apiException
                            ? apiException.getMessage()
                            : "无法连接服务器：" + cause.getMessage();
                    JOptionPane.showMessageDialog(LoginFrame.this, message,
                            "登录失败", JOptionPane.ERROR_MESSAGE);
                }
            }
        }.execute();
    }
}
