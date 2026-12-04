package com.example.staff.ui;

import javax.swing.BorderFactory;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;
import java.awt.BorderLayout;
import java.awt.Font;

/**
 * 店员主窗口骨架。B 成员后续在这里接入订单/发货、客户/信用面板。
 */
public class MainFrame extends JFrame {

    public MainFrame(String staffName) {
        super("网上书店 · 店员工作台");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1000, 680);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        JLabel header = new JLabel("当前店员：" + staffName);
        header.setBorder(BorderFactory.createEmptyBorder(12, 16, 12, 16));
        header.setFont(header.getFont().deriveFont(Font.BOLD, 15f));
        add(header, BorderLayout.NORTH);

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("订单 / 发货", placeholder("订单与发货面板待接入 /api/orders"));
        tabs.addTab("客户 / 信用", placeholder("客户与信用面板待接入 /api/customers"));
        add(tabs, BorderLayout.CENTER);
    }

    private JPanel placeholder(String text) {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(24, 24, 24, 24));
        panel.add(new JLabel(text), BorderLayout.NORTH);
        return panel;
    }
}
