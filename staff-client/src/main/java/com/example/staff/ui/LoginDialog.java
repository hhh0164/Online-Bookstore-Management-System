package com.example.staff.ui;

import com.example.staff.StaffClientApp;
import com.example.staff.api.ApiClient;
import com.example.staff.api.ApiException;

import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;
import java.awt.BorderLayout;
import java.awt.Frame;
import java.awt.GridLayout;

public class LoginDialog extends JDialog {

    private final ApiClient api;
    private ApiClient.StaffUser user;
    private boolean succeeded;

    public LoginDialog(Frame owner, ApiClient api) {
        super(owner, "店员登录", true);
        this.api = api;
        setSize(360, 200);
        setLocationRelativeTo(owner);

        var userField = new JTextField(16);
        var passField = new JPasswordField(16);
        var form = new JPanel(new GridLayout(2, 2, 8, 8));
        form.setBorder(new EmptyBorder(12, 12, 0, 12));
        form.add(new JLabel("账号"));
        form.add(userField);
        form.add(new JLabel("密码"));
        form.add(passField);

        var loginBtn = new JButton("登录");
        loginBtn.addActionListener(e -> {
            try {
                user = api.login(userField.getText().trim(), new String(passField.getPassword()));
                succeeded = true;
                dispose();
            } catch (ApiException ex) {
                StaffClientApp.showError(ex.getMessage());
            } catch (Exception ex) {
                StaffClientApp.showError("无法连接服务器，请先启动后端：" + ex.getMessage());
            }
        });
        var panel = new JPanel(new BorderLayout());
        panel.add(form, BorderLayout.CENTER);
        panel.add(loginBtn, BorderLayout.SOUTH);
        panel.setBorder(new EmptyBorder(0, 12, 12, 12));
        setContentPane(panel);
        getRootPane().setDefaultButton(loginBtn);
    }

    public boolean isSucceeded() {
        return succeeded;
    }

    public ApiClient.StaffUser getUser() {
        return user;
    }
}