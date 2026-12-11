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
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;

public class LoginDialog extends JDialog {

    private final ApiClient api;
    private ApiClient.StaffUser user;
    private boolean succeeded;

    public LoginDialog(Frame owner, ApiClient api) {
        super(owner, "店员登录", true);
        this.api = api;
        setSize(420, 280);
        setResizable(false);
        setLocationRelativeTo(owner);

        JLabel title = new JLabel("店员工作台");
        StaffUi.title(title);
        JLabel sub = StaffUi.hint("使用店员账号登录后管理书目、库存与发货");

        var userField = new JTextField(16);
        var passField = new JPasswordField(16);
        var form = new JPanel(new GridBagLayout());
        form.setOpaque(false);
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(6, 0, 6, 10);
        c.anchor = GridBagConstraints.WEST;
        c.gridx = 0;
        c.gridy = 0;
        form.add(new JLabel("账号"), c);
        c.gridy = 1;
        form.add(new JLabel("密码"), c);
        c.gridx = 1;
        c.gridy = 0;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.weightx = 1;
        form.add(userField, c);
        c.gridy = 1;
        form.add(passField, c);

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

        JPanel head = new JPanel(new BorderLayout(0, 4));
        head.setOpaque(false);
        head.add(title, BorderLayout.NORTH);
        head.add(sub, BorderLayout.SOUTH);

        JPanel panel = new JPanel(new BorderLayout(0, 16));
        panel.setBackground(StaffUi.CARD);
        panel.setBorder(new EmptyBorder(22, 24, 20, 24));
        panel.add(head, BorderLayout.NORTH);
        panel.add(form, BorderLayout.CENTER);
        panel.add(loginBtn, BorderLayout.SOUTH);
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