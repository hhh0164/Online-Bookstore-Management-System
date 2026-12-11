package com.example.staff.ui;

import com.example.staff.api.ApiClient;

import javax.swing.BorderFactory;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;
import javax.swing.WindowConstants;
import java.awt.BorderLayout;

public class MainFrame extends JFrame {

    public MainFrame(ApiClient api, ApiClient.StaffUser user) {
        super("网上书店 · 店员工作台");
        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        setSize(1120, 720);
        setMinimumSize(new java.awt.Dimension(960, 600));
        setLocationRelativeTo(null);
        getContentPane().setBackground(StaffUi.PAPER);

        JLabel title = new JLabel("网上书店");
        StaffUi.title(title);
        JLabel who = new JLabel(user.name() + "  ·  " + user.role());
        who.setForeground(StaffUi.MUTED);
        JPanel header = new JPanel(new BorderLayout(12, 0));
        header.setBackground(StaffUi.CARD);
        header.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, StaffUi.LINE),
                BorderFactory.createEmptyBorder(14, 18, 14, 18)));
        header.add(title, BorderLayout.WEST);
        header.add(who, BorderLayout.EAST);

        var tabs = new JTabbedPane();
        tabs.setBackground(StaffUi.PAPER);
        tabs.addTab("图书", new BookPanel(api));
        tabs.addTab("库存", new InventoryPanel(api));
        tabs.addTab("缺书", new ShortagePanel(api));
        tabs.addTab("采购到货", new PurchasePanel(api));
        tabs.addTab("供应商", new SupplierPanel(api));
        tabs.addTab("客户", new CustomerPanel(api));
        tabs.addTab("发货", new OrderPanel(api));

        getContentPane().add(header, BorderLayout.NORTH);
        getContentPane().add(tabs, BorderLayout.CENTER);
    }
}